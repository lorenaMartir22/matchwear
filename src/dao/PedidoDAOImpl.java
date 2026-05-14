package dao;

import db.ConexionDB;
import dto.ClienteResumenDTO;
import dto.LineaPedidoDetalleDTO;
import dto.PedidoDetalleDTO;
import model.LineaPedido;
import model.Pedido;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl implements PedidoDAO {

    // INSERT con transacción: pedido + todas sus líneas de forma atómica
    // Crea un pedido completo con todas sus líneas.
    // Si cualquier INSERT falla se hace rollback de todo.
    // Devuelve true si todo fue correcto.

    @Override
    public boolean insertarPedidoCompleto(Pedido pedido, List<LineaPedido> lineas) {
        String sqlPedido = "INSERT INTO pedidos (id_cliente, fecha_compra, precio_total) " +
                "VALUES (?, ?, ?)";
        String sqlLinea = "INSERT INTO lineas_pedido (id_pedido, tipo_producto, id_producto, cantidad, precio_unidad) "
                +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false); // Inicio de transacción

            try (PreparedStatement psPedido = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement psLinea = con.prepareStatement(sqlLinea)) {

                // Calcular precio total sumando subtotales de las líneas
                double precioTotal = lineas.stream()
                        .mapToDouble(l -> l.getCantidad() * l.getPrecioUnidad())
                        .sum();
                pedido.setPrecioTotal(precioTotal);

                // Insertar cabecera del pedido
                psPedido.setInt(1, pedido.getIdCliente());
                psPedido.setTimestamp(2, Timestamp.valueOf(
                        pedido.getFechaCompra() != null ? pedido.getFechaCompra() : LocalDateTime.now()));
                psPedido.setDouble(3, precioTotal);
                psPedido.executeUpdate();

                // Recuperar id generado para el pedido
                int idPedido;
                try (ResultSet rs = psPedido.getGeneratedKeys()) {
                    if (rs.next()) {
                        idPedido = rs.getInt(1);
                        pedido.setId(idPedido);
                    } else {
                        con.rollback();
                        return false;
                    }
                }

                // Insertar cada línea con el id del pedido recién creado
                for (LineaPedido linea : lineas) {
                    psLinea.setInt(1, idPedido);
                    psLinea.setString(2, linea.getTipoProducto());
                    psLinea.setInt(3, linea.getIdProducto());
                    psLinea.setInt(4, linea.getCantidad());
                    psLinea.setDouble(5, linea.getPrecioUnidad());
                    psLinea.addBatch(); // Agrupamos en batch para mayor eficiencia
                }
                psLinea.executeBatch();

                con.commit(); // CONFIRMAR TRANSACCIÓN
                return true;

            } catch (SQLException e) {
                con.rollback(); // DESHACER TRANSACCIÓN
                System.err.println("Error en insertarPedidoCompleto, rollback ejecutado: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener conexión en insertarPedidoCompleto: " + e.getMessage());
            return false;
        }
    }

    // SELECT: listar pedidos con JOIN (nombre cliente + detalle de producto.
    // Devuelve todos los pedidos con nombre completo del cliente,
    // tipo de producto y descripción del artículo en cada línea.
    // Usa UNION para unir camisetas y chándales en un solo resultado.

    @Override
    public List<PedidoDetalleDTO> listarConDetalle() {
        String sql = "SELECT p.id AS id_pedido, " +
                "       CONCAT(u.nombre, ' ', u.apellidos) AS nombre_cliente, " +
                "       u.dni, " +
                "       p.fecha_compra, " +
                "       p.precio_total " +
                "FROM pedidos p " +
                "JOIN clientes cl ON p.id_cliente = cl.id " +
                "JOIN usuarios u  ON cl.id = u.id " +
                "ORDER BY p.fecha_compra DESC";

        List<PedidoDetalleDTO> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new PedidoDetalleDTO(
                        rs.getInt("id_pedido"),
                        rs.getString("nombre_cliente"),
                        rs.getString("dni"),
                        rs.getTimestamp("fecha_compra").toLocalDateTime(),
                        rs.getDouble("precio_total")));
            }

        } catch (SQLException e) {
            System.err.println("Error en listarConDetalle: " + e.getMessage());
        }
        return lista;
    }

    // SELECT: pedidos de un cliente concreto
    // Devuelve todos los pedidos (cabecera) de un cliente por su id

    @Override
    public List<Pedido> listarPorCliente(int idCliente) {
        String sql = "SELECT id, id_cliente, fecha_compra, precio_total " +
                "FROM pedidos WHERE id_cliente = ? ORDER BY fecha_compra DESC";
        List<Pedido> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPedido(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en listarPorCliente: " + e.getMessage());
        }
        return lista;
    }

    // SELECT: líneas de un pedido concreto
    // Devuelve todas las líneas de detalle de un pedido por su id.

    @Override
    public List<LineaPedidoDetalleDTO> listarLineasConDetalle(int idPedido) {
    String sql =
        "SELECT lp.id, lp.id_pedido, lp.tipo_producto, lp.id_producto, " +
        "       c.equipo, c.temporada, c.talla, " +
        "       c.dorsal_nombre AS descripcion_extra, " +
        "       lp.cantidad, lp.precio_unidad, lp.subtotal " +
        "FROM lineas_pedido lp " +
        "JOIN camisetas c ON lp.tipo_producto = 'CAMISETA' AND lp.id_producto = c.id " +
        "WHERE lp.id_pedido = ? " +
        "UNION ALL " +
        "SELECT lp.id, lp.id_pedido, lp.tipo_producto, lp.id_producto, " +
        "       ch.equipo, ch.temporada, ch.talla, " +
        "       ch.tipo AS descripcion_extra, " +
        "       lp.cantidad, lp.precio_unidad, lp.subtotal " +
        "FROM lineas_pedido lp " +
        "JOIN chandales ch ON lp.tipo_producto = 'CHANDAL' AND lp.id_producto = ch.id " +
        "WHERE lp.id_pedido = ?";

    List<LineaPedidoDetalleDTO> lista = new ArrayList<>();

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idPedido);
        ps.setInt(2, idPedido);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new LineaPedidoDetalleDTO(
                    rs.getInt("id"),
                    rs.getInt("id_pedido"),
                    rs.getString("tipo_producto"),
                    rs.getInt("id_producto"),
                    rs.getString("equipo"),
                    rs.getString("temporada"),
                    rs.getString("talla"),
                    rs.getString("descripcion_extra"),
                    rs.getInt("cantidad"),
                    rs.getDouble("precio_unidad"),
                    rs.getDouble("subtotal")
                ));
            }
        }

    } catch (SQLException e) {
        System.err.println("Error en listarLineasConDetalle: " + e.getMessage());
    }
    return lista;
}

    @Override
    public List<ClienteResumenDTO> listarClientesResumen() {
    String sql =
        "SELECT u.id, CONCAT(u.nombre, ' ', u.apellidos) AS nombre_completo, " +
        "       u.dni, u.email, " +
        "       cl.telefono_contacto, cl.direccion_envio " +
        "FROM usuarios u " +
        "JOIN clientes cl ON u.id = cl.id " +
        "ORDER BY u.apellidos";

    List<ClienteResumenDTO> lista = new ArrayList<>();

    try (Connection con = ConexionDB.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            lista.add(new ClienteResumenDTO(
                rs.getInt("id"),
                rs.getString("nombre_completo"),
                rs.getString("dni"),
                rs.getString("email"),
                rs.getString("telefono_contacto"),
                rs.getString("direccion_envio")
            ));
        }

    } catch (SQLException e) {
        System.err.println("Error en listarClientesResumen: " + e.getMessage());
    }
    return lista;
}

    @Override
    public List<LineaPedido> listarLineasDePedido(int idPedido) {
        String sql = "SELECT id, id_pedido, tipo_producto, id_producto, cantidad, precio_unidad, subtotal " +
                "FROM lineas_pedido WHERE id_pedido = ?";
        List<LineaPedido> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPedido);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearLinea(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en listarLineasDePedido: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM pedidos WHERE id = ?";

        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en eliminar pedido: " + e.getMessage());
            return false;
        }
    }

    // MÉTODOS AUXILIARES

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        return new Pedido(
                rs.getInt("id"),
                rs.getInt("id_cliente"),
                // Timestamp → LocalDateTime
                rs.getTimestamp("fecha_compra").toLocalDateTime(),
                rs.getDouble("precio_total"));
    }

    private LineaPedido mapearLinea(ResultSet rs) throws SQLException {
        return new LineaPedido(
                rs.getInt("id"),
                rs.getInt("id_pedido"),
                rs.getString("tipo_producto"),
                rs.getInt("id_producto"),
                rs.getInt("cantidad"),
                rs.getDouble("precio_unidad"),
                rs.getDouble("subtotal"));
    }
}