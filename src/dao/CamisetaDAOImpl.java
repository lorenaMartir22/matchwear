package dao;

import db.ConexionDB;
import model.Camiseta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO para la entidad Camiseta.
// Operaciones CRUD completas sobre la tabla 'camisetas'.

public class CamisetaDAOImpl implements CamisetaDAO {
    
    // INSERT
    
    // Inserta una camiseta nueva y asigna el id generado al objeto.
    // Devuelve true si la inserción fue correcta.

    @Override
    public boolean insertar(Camiseta camiseta){

        String sql = "INSERT INTO camisetas (equipo, temporada, talla, dorsal_nombre, precio, stock_disponible) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setString(1, camiseta.getEquipo());
            ps.setString(2, camiseta.getTemporada());
            ps.setString(3, camiseta.getTalla());
            ps.setString(4, camiseta.getDorsalNombre());
            ps.setDouble(5, camiseta.getPrecio());
            ps.setInt(6, camiseta.getStockDisponible());
            ps.executeUpdate(); 

            try(ResultSet rs = ps.getGeneratedKeys()){
                if(rs.next()){
                    camiseta.setId(rs.getInt(1));
                }
            }
            return true;

        } catch (SQLException e) {
            System.err.println("Error en insertar camiseta: " + e.getMessage());
            return false;
        }
    }

    // SELECT POR ID
    // Devuelve una Camiseta por su id, o null si no existe.
    
    @Override
    public Camiseta buscarPorId(int id){

        String sql = "SELECT id, equipo, temporada, talla, dorsal_nombre, precio, stock_disponible " +
                    "FROM camisetas WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);

            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return mapearCamiseta(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en buscarPorId camiseta: " + e.getMessage());

        }
        return null;
    }

    // SELECT TODOS
    // Devuelve la lista completa de camisetas disponibles.

    @Override
    public List<Camiseta> listarTodas(){

        String sql = "SELECT id, equipo, temporada, talla, dorsal_nombre, precio, stock_disponible " +
                    "FROM camisetas";
        List<Camiseta> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                lista.add(mapearCamiseta(rs));    
            }
        } catch (SQLException e) {
            System.err.println("Error en listarTodas camisetas: " + e.getMessage());
        }
        return lista;
    }

    // UPDATE 
    // Actualiza todos los campos de una camiseta existente.
    // Devuelve true si se modificó alguna fila.

    @Override
    public boolean actualizar(Camiseta camiseta){

        String sql = "UPDATE camisetas SET equipo = ?, temporada = ?, talla = ?, " +
                    "dorsal_nombre = ?, precio = ?, stock_disponible = ? WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, camiseta.getEquipo());
            ps.setString(2, camiseta.getTemporada());
            ps.setString(3, camiseta.getTalla());
            ps.setString(4, camiseta.getDorsalNombre());
            ps.setDouble(5, camiseta.getPrecio());
            ps.setInt(6, camiseta.getStockDisponible());
            ps.setInt(7, camiseta.getId());

            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Error en actualizar camiseta: " + e.getMessage());
            return false;
        }
    }


    // UPDATE SOLO STOCK
    // Actualiza únicamente el stock de una camiseta.
    // Útil al procesar un pedido sin tocar el resto de datos.

    @Override
    public boolean actualizarStock(int id, int nuevoStock) {
        String sql = "UPDATE camisetas SET stock_disponible = ? WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizarStock camiseta: " + e.getMessage());
            return false;
        }
    }


    // DELETE 
    // Elimina una camiseta por su id.
    // Devuelve true si se eliminó alguna fila.

    @Override
    public boolean eliminar(int id){

        String sql = "DELETE FROM camisetas WHERE id = ?";

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en eliminar camiseta: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Camiseta> buscarPorEquipo(String equipo) {
        String sql = "SELECT id, equipo, temporada, talla, dorsal_nombre, precio, stock_disponible " +
                "FROM camisetas WHERE equipo LIKE ?";
        List<Camiseta> lista = new ArrayList<>();

        try (Connection con = ConexionDB.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + equipo + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCamiseta(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en buscarPorEquipo camiseta: " + e.getMessage());
        }
        return lista;
    }

    // AUXILIAR: MAPEA UN RESULTSET A UN OBJETO CAMISETA

    private Camiseta mapearCamiseta(ResultSet rs) throws SQLException {
        return new Camiseta(
            rs.getInt("id"),
            rs.getString("equipo"),
            rs.getString("temporada"),
            rs.getString("talla"),
            rs.getString("dorsal_nombre"), // Puede venir null desde BD
            rs.getDouble("precio"),
            rs.getInt("stock_disponible")
        );
    }

}
