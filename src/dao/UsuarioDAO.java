package dao;

import model.Cliente;
import model.Empleado;
import model.Usuario;
import java.util.List;

// DEFINE LAS OPERACIONES PERMITIDAS SOBRE LA ENTIDAD USUARIO
// LA IMPLEMENTACIÓN DEBE RESPETAR ESTOS MÉTODOS

public interface UsuarioDAO {
    
    boolean insertarCliente(Cliente cliente);

    boolean insertarEmpleado(Empleado empleado);

    Usuario login(String username, String password);

    Usuario buscarPorId(int id);

    List<Usuario> listarTodos();

    boolean actualizar(Usuario usuario);

    boolean eliminar(int id);
}
