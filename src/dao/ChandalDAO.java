package dao;

import model.Chandal;
import java.util.List;

// DEFINE LAS OPERACIONES PERMITIDAS SOBRE LA ENTIDAD CHANDAL
// LA IMPLEMENTACIÓN DEBE RESPETAR ESTOS MÉTODOS


public interface ChandalDAO {
    
    boolean insertar(Chandal chandal);

    Chandal buscarPorId(int id);

    List<Chandal> listarTodos();

    List<Chandal> listarPorTipo(String tipo);

    boolean actualizar(Chandal chandal);

    boolean actualizarStock(int id, int nuevoStock);

    boolean eliminar(int id); 
}
