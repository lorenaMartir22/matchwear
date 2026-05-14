package dao;

import dto.ClienteResumenDTO;
import dto.LineaPedidoDetalleDTO;
import dto.PedidoDetalleDTO;
import model.LineaPedido;
import model.Pedido;
import java.util.List;

// DEFINE LAS OPERACIONES PERMITIDAS SOBRE LAS ENTIDADES PEDIDO Y LINEAPEDIDO
// LA IMPLEMENTACIÓN DEBE RESPETAR ESTOS MÉTODOS

public interface PedidoDAO {

    boolean insertarPedidoCompleto(Pedido pedido, List<LineaPedido> lineas);

    List<PedidoDetalleDTO> listarConDetalle();

    List<LineaPedidoDetalleDTO> listarLineasConDetalle(int idPedido);

    List<ClienteResumenDTO> listarClientesResumen();

    List<Pedido> listarPorCliente(int idCliente);

    List<LineaPedido> listarLineasDePedido(int idPedido);

    boolean eliminar(int id);
}
