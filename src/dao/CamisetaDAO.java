package dao;

import model.Camiseta;
import java.util.List;

// DEFINE LAS OPERACIONES PERMITIDAS SOBRE LA ENTIDAD CAMISETA
// LA IMPLEMENTACIÓN DEBE RESPETAR ESTOS MÉTODOS


public interface CamisetaDAO {
    

    boolean insertar(Camiseta camiseta);

    Camiseta buscarPorId(int id);

    List<Camiseta> listarTodas();

    List<Camiseta> buscarPorEquipo(String equipo);

    boolean actualizar(Camiseta camiseta);

    boolean actualizarStock(int id, int nuevoStock);

    boolean eliminar(int id);
}
