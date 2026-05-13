package dao;

import model.LineaPedido;
import model.Pedido;
import java.util.List;

// DEFINE LAS OPERACIONES PERMITIDAS SOBRE LAS ENTIDADES PEDIDO Y LINEAPEDIDO
// LA IMPLEMENTACIÓN DEBE RESPETAR ESTOS MÉTODOS

public interface PedidoDAO {
    
    boolean insertarPedidoCompleto(Pedido pedido, List<LineaPedido> lineas);

    List<String[]> listarConDetalle();

    List<Pedido> listarPorCliente(int idCliente);

    List<LineaPedido> listarLineasDePedido(int idPedido);

    boolean eliminar(int id);
}
