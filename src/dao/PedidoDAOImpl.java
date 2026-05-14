package dao;

import db.ConexionDB;
import model.LineaPedido;
import model.Pedido;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOImpl {

    
    // INSERT con transacción: pedido + todas sus líneas de forma atómica
    // Crea un pedido completo con todas sus líneas.
    // Si cualquier INSERT falla se hace rollback de todo.
    // Devuelve true si todo fue correcto.

    public boolean insertarPedidoCompleto(Pedido pedido, List<LineaPedido> lineas) {
        String sqlPedido = "INSERT INTO pedidos (id_cliente, fecha_compra, precio_total) " +
                           "VALUES (?, ?, ?)";
        String sqlLinea  = "INSERT INTO lineas_pedido (id_pedido, tipo_producto, id_producto, cantidad, precio_unidad) " +
                           "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false); // Inicio de transacción

            try (PreparedStatement psPedido = con.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psLinea  = con.prepareStatement(sqlLinea)) {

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

    public List<String[]> listarConDetalle() {
        String sql =
            "SELECT p.id AS id_pedido, " +
            "       CONCAT(u.nombre, ' ', u.apellidos) AS cliente, " +
            "       p.fecha_compra, " +
            "       lp.tipo_producto, " +
            "       CONCAT(c.equipo, ' ', c.temporada, ' T:', c.talla) AS descripcion, " +
            "       lp.cantidad, " +
            "       lp.precio_unidad, " +
            "       lp.subtotal, " +
            "       p.precio_total " +
            "FROM pedidos p " +
            "JOIN clientes cl ON p.id_cliente = cl.id " +
            "JOIN usuarios u  ON cl.id = u.id " +
            "JOIN lineas_pedido lp ON lp.id_pedido = p.id " +
            "JOIN camisetas c ON lp.tipo_producto = 'CAMISETA' AND lp.id_producto = c.id " +
            "UNION ALL " +
            "SELECT p.id, " +
            "       CONCAT(u.nombre, ' ', u.apellidos), " +
            "       p.fecha_compra, " +
            "       lp.tipo_producto, " +
            "       CONCAT(ch.equipo, ' ', ch.temporada, ' T:', ch.talla, ' (', ch.tipo, ')'), " +
            "       lp.cantidad, " +
            "       lp.precio_unidad, " +
            "       lp.subtotal, " +
            "       p.precio_total " +
            "FROM pedidos p " +
            "JOIN clientes cl ON p.id_cliente = cl.id " +
            "JOIN usuarios u  ON cl.id = u.id " +
            "JOIN lineas_pedido lp ON lp.id_pedido = p.id " +
            "JOIN chandales ch ON lp.tipo_producto = 'CHANDAL' AND lp.id_producto = ch.id " +
            "ORDER BY id_pedido, tipo_producto";

        List<String[]> resultado = new ArrayList<>();

        try (Connection con = ConexionDB.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Cada String[] representa una fila para mostrar en JTable
                String[] fila = {
                    String.valueOf(rs.getInt("id_pedido")),
                    rs.getString("cliente"),
                    rs.getString("fecha_compra"),
                    rs.getString("tipo_producto"),
                    rs.getString("descripcion"),
                    String.valueOf(rs.getInt("cantidad")),
                    String.valueOf(rs.getDouble("precio_unidad")),
                    String.valueOf(rs.getDouble("subtotal")),
                    String.valueOf(rs.getDouble("precio_total"))
                };
                resultado.add(fila);
            }

        } catch (SQLException e) {
            System.err.println("Error en listarConDetalle: " + e.getMessage());
        }
        return resultado;
    }

    
    // SELECT: pedidos de un cliente concreto
    // Devuelve todos los pedidos (cabecera) de un cliente por su id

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

    
    // DELETE
    // Elimina un pedido por su id.
    // El CASCADE en BD elimina también todas sus lineas_pedido.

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
            rs.getDouble("precio_total")
        );
    }

    private LineaPedido mapearLinea(ResultSet rs) throws SQLException {
        return new LineaPedido(
            rs.getInt("id"),
            rs.getInt("id_pedido"),
            rs.getString("tipo_producto"),
            rs.getInt("id_producto"),
            rs.getInt("cantidad"),
            rs.getDouble("precio_unidad"),
            rs.getDouble("subtotal")
        );
    }
}