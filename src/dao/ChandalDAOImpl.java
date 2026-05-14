package dao;

import db.ConexionDB;
import model.Chandal;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


 // DAO para la entidad Chandal.
 // Operaciones CRUD completas sobre la tabla 'chandales'.
              
public class ChandalDAOImpl implements ChandalDAO {

    // INSERT
    // Inserta un chándal nuevo y asigna el id generado al objeto.
    // Devuelve true si la inserción fue correcta.

    @Override
    public boolean insertar(Chandal chandal) {
        String sql = "INSERT INTO chandales (equipo, temporada, talla, tipo, incluye_chaqueta, incluye_pantalon, precio, stock_disponible) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, chandal.getEquipo());
            ps.setString(2, chandal.getTemporada());
            ps.setString(3, chandal.getTalla());
            ps.setString(4, chandal.getTipo());
            ps.setBoolean(5, chandal.isIncluyeChaqueta());
            ps.setBoolean(6, chandal.isIncluyePantalon());
            ps.setDouble(7, chandal.getPrecio());
            ps.setInt(8, chandal.getStockDisponible());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    chandal.setId(rs.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            System.err.println("Error en insertar chándal: " + e.getMessage());
            return false;
        }
    }

    
    // SELECT por id
    // Devuelve un Chandal por su id, o null si no existe.

    @Override
    public Chandal buscarPorId(int id) {
        String sql = "SELECT id, equipo, temporada, talla, tipo, incluye_chaqueta, incluye_pantalon, precio, stock_disponible " +
                     "FROM chandales WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearChandal(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en buscarPorId chándal: " + e.getMessage());
        }
        return null;
    }

    
    // SELECT todos
    // Devuelve la lista completa de chándales disponibles.

    @Override
    public List<Chandal> listarTodos() {
        String sql = "SELECT id, equipo, temporada, talla, tipo, incluye_chaqueta, incluye_pantalon, precio, stock_disponible " +
                     "FROM chandales";
        List<Chandal> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearChandal(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error en listarTodos chándales: " + e.getMessage());
        }
        return lista;
    }

    
    // SELECT CON FILTRO POR TIPO 
    // Devuelve chándales filtrados por tipo: "ENTRENAMIENTO" o "CASUAL".

    @Override
    public List<Chandal> listarPorTipo(String tipo) {
        String sql = "SELECT id, equipo, temporada, talla, tipo, incluye_chaqueta, incluye_pantalon, precio, stock_disponible " +
                     "FROM chandales WHERE tipo = ?";
        List<Chandal> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearChandal(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en listarPorTipo chándal: " + e.getMessage());
        }
        return lista;
    }

    
    // UPDATE
    // Actualiza todos los campos de un chándal existente.
    // Devuelve true si se modificó alguna fila.

    @Override
    public boolean actualizar(Chandal chandal) {
        String sql = "UPDATE chandales SET equipo = ?, temporada = ?, talla = ?, tipo = ?, " +
                     "incluye_chaqueta = ?, incluye_pantalon = ?, precio = ?, stock_disponible = ? " +
                     "WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, chandal.getEquipo());
            ps.setString(2, chandal.getTemporada());
            ps.setString(3, chandal.getTalla());
            ps.setString(4, chandal.getTipo());
            ps.setBoolean(5, chandal.isIncluyeChaqueta());
            ps.setBoolean(6, chandal.isIncluyePantalon());
            ps.setDouble(7, chandal.getPrecio());
            ps.setInt(8, chandal.getStockDisponible());
            ps.setInt(9, chandal.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizar chándal: " + e.getMessage());
            return false;
        }
    }

    
    // UPDATE solo stock
    // Actualiza únicamente el stock de un chándal.

    @Override
    public boolean actualizarStock(int id, int nuevoStock) {
        String sql = "UPDATE chandales SET stock_disponible = ? WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizarStock chándal: " + e.getMessage());
            return false;
        }
    }

   
    // DELETE
    // Elimina un chándal por su id.

    @Override
    public boolean eliminar(int id) {
        String sql = "DELETE FROM chandales WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en eliminar chándal: " + e.getMessage());
            return false;
        }
    }

    // AUXILIAR: MAPEA UN RESULTSET A UN OBJETO CHANDAL

    private Chandal mapearChandal(ResultSet rs) throws SQLException {
        return new Chandal(
            rs.getInt("id"),
            rs.getString("equipo"),
            rs.getString("temporada"),
            rs.getString("talla"),
            rs.getString("tipo"),
            rs.getBoolean("incluye_chaqueta"),
            rs.getBoolean("incluye_pantalon"),
            rs.getDouble("precio"),
            rs.getInt("stock_disponible")
        );
    }
}