package dao;

import db.ConexionDB;
import model.Cliente;
import model.Empleado;
import model.Usuario;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// DAO para la entidad Usuario y sus subtipos Cliente y Empleado. 
// El registro de un Cliente o Empleado usa transacción manual
// para insertar en 'usuarios' y en la tabla hija de forma atómica.

public class UsuarioDAOImpl implements UsuarioDAO {

    // INSERT con transacción manual (usuarios + clientes/empleados a la vez)
    // Registra un Cliente en dos tablas de forma atómica.
    // Si falla cualquier INSERT se hace rollback completo.

    @Override
    public boolean insertarCliente(Cliente cliente) {
        String sqlUsuario = "INSERT INTO usuarios (username, password, email, nombre, apellidos, dni, rol) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlCliente = "INSERT INTO clientes (id, direccion_envio, telefono_contacto) " + "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false); // Inicio de transacción

            try (PreparedStatement psUsuario = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement psCliente = con.prepareStatement(sqlCliente)) {

                // INSERTAR EN USUARIOS

                psUsuario.setString(1, cliente.getUsername());
                psUsuario.setString(2, cliente.getPassword());
                psUsuario.setString(3, cliente.getEmail());
                psUsuario.setString(4, cliente.getNombre());
                psUsuario.setString(5, cliente.getApellidos());
                psUsuario.setString(6, cliente.getDni());
                psUsuario.setString(7, cliente.getRol());
                psUsuario.executeUpdate();

                // RECUPERAR EL ID GENERADO

                int idGenerado;

                try (ResultSet rs = psUsuario.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                    } else {
                        con.rollback();
                        return false;
                    }
                }

                // INSERTAR EN CLIENTES USANDO EL ID OBTENIDO

                psCliente.setInt(1, idGenerado);
                psCliente.setString(2, cliente.getDireccionEnvio());
                psCliente.setString(3, cliente.getTelefonoContacto());
                psCliente.executeUpdate();

                con.commit(); // CONFIRMAR TRANSACCIÓN
                cliente.setId(idGenerado);
                return true;

            } catch (SQLException e) {
                con.rollback(); // DESHACEMOS TRANSACCIÓN
                System.err.println("Fallo insertando cliente, rollback ejecutado: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener conexión: " + e.getMessage());
            return false;
        }
    }

    // Registra un Empleado en dos tablas de forma atómica.
    // Si falla cualquier INSERT se hace rollback completo.

    @Override
    public boolean insertarEmpleado(Empleado empleado) {
        String sqlUsuario = "INSERT INTO usuarios (username, password, email, nombre, apellidos, dni, rol) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlEmpleado = "INSERT INTO empleados (id, puesto, fecha_contratacion) " +
                "VALUES (?, ?, ?)";

        try (Connection con = ConexionDB.conectar()) {

            con.setAutoCommit(false); // Inicio de transacción

            try (PreparedStatement psUsuario = con.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado)) {

                // INSERTAR EN USUARIOS

                psUsuario.setString(1, empleado.getUsername());
                psUsuario.setString(2, empleado.getPassword());
                psUsuario.setString(3, empleado.getEmail());
                psUsuario.setString(4, empleado.getNombre());
                psUsuario.setString(5, empleado.getApellidos());
                psUsuario.setString(6, empleado.getDni());
                psUsuario.setString(7, empleado.getRol());
                psUsuario.executeUpdate();

                // RECUPERAR EL ID GENERADO

                int idGenerado;
                try (ResultSet rs = psUsuario.getGeneratedKeys()) {
                    if (rs.next()) {
                        idGenerado = rs.getInt(1);
                    } else {
                        con.rollback();
                        return false;
                    }
                }

                // INSERTAR EN CLIENTES USANDO EL ID OBTENIDO

                psEmpleado.setInt(1, idGenerado);
                psEmpleado.setString(2, empleado.getPuesto());
                psEmpleado.setDate(3, Date.valueOf(empleado.getFechaContratacion()));
                psEmpleado.executeUpdate();

                con.commit(); // CONFIRMAR TRANSACCIÓN
                empleado.setId(idGenerado);
                return true;

            } catch (SQLException e) {
                con.rollback(); // DESHACEMOS TRANSACCIÓN
                System.err.println("Error en insertarEmpleado, rollback ejecutado: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener conexión en insertarEmpleado: " + e.getMessage());
            return false;
        }
    }

    // LOGIN: busca un usuario por username y password
    // Devuelve el Usuario si las credenciales son correctas, null si no existe.
    // La comparación de password se hace en SQL.

    @Override
    public Usuario login(String username, String password){
            String sql = "SELECT id, username, password, email, nombre, apellidos, dni, rol " +
                        "FROM usuarios WHERE username = ? AND password = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearUsuario(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
        }
        return null;

    }

    // SELECT POR ID
    // Devuelve un usuario por su id, o null si no existe

    @Override
    public Usuario buscarPorId(int id) {
        String sql = "SELECT id, username, password, email, nombre, apellidos, dni, rol " +
                "FROM usuarios WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearUsuario(rs);
                }

            }
        } catch (SQLException e) {
            System.err.println("Error en buscarPorId: " + e.getMessage());
        }
        return null;

    }

    // SELECT TODOS
    // Devuelve la lista completa de usuarios registrados

    @Override
    public List<Usuario> listarTodos() {
        String sql = "SELECT id, username, password, email, nombre, apellidos, dni, rol " +
                "FROM usuarios";
        List<Usuario> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error en listarTodos: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE
    // Actualiza los datos comunes de un usuario (no cambia el rol ni la password
    // aquí).

    @Override
    public boolean actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET username = ?, email = ?, nombre = ?, " +
                "apellidos = ?, dni = ? WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getEmail());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getApellidos());
            ps.setString(5, usuario.getDni());
            ps.setInt(6, usuario.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizar usuario: " + e.getMessage());
            return false;
        }
    }

    // DELETE
    // Elimina un usuario por id. El CASCADE en BD borra también clientes/empleados.

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en eliminar usuario: " + e.getMessage());
            return false;
        }
    }

    // AUXILIAR: MAPEA UN RESULTSET A UN OBJETO USUARIO

    private Usuario mapearUsuario(ResultSet rs) throws SQLException {

        return new Usuario(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("dni"),
                rs.getString("rol"));
    }
}
