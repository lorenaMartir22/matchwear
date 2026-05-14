package dto;

import java.time.LocalDateTime;

/*
 * DTO para mostrar un pedido con toda la información necesaria para la vista.
 * Agrupa datos de: pedidos + usuarios + lineas_pedido (cabecera del pedido).
 * No representa ninguna tabla directamente, solo el resultado de un JOIN.
 */
public class PedidoDetalleDTO {

    private int           idPedido;
    private String        nombreCliente;    // CONCAT(nombre, ' ', apellidos) de usuarios
    private String        dniCliente;
    private LocalDateTime fechaCompra;
    private double        precioTotal;      // Suma de todos los subtotales del pedido

    // Constructor vacío
    public PedidoDetalleDTO() {}

    // Constructor completo
    // idPedido       -> id del pedido cabecera
    // nombreCliente  -> nombre y apellidos del cliente
    // dniCliente     -> dni del cliente
    // fechaCompra    -> fecha y hora del pedido
    // precioTotal    -> importe total del pedido
    public PedidoDetalleDTO(int idPedido, String nombreCliente, String dniCliente,
                             LocalDateTime fechaCompra, double precioTotal) {
        this.idPedido      = idPedido;
        this.nombreCliente = nombreCliente;
        this.dniCliente    = dniCliente;
        this.fechaCompra   = fechaCompra;
        this.precioTotal   = precioTotal;
    }

    // Getters y Setters
    public int           getIdPedido()                       { return idPedido; }
    public void          setIdPedido(int idPedido)           { this.idPedido = idPedido; }

    public String        getNombreCliente()                          { return nombreCliente; }
    public void          setNombreCliente(String nombreCliente)      { this.nombreCliente = nombreCliente; }

    public String        getDniCliente()                     { return dniCliente; }
    public void          setDniCliente(String dniCliente)    { this.dniCliente = dniCliente; }

    public LocalDateTime getFechaCompra()                            { return fechaCompra; }
    public void          setFechaCompra(LocalDateTime fechaCompra)   { this.fechaCompra = fechaCompra; }

    public double        getPrecioTotal()                        { return precioTotal; }
    public void          setPrecioTotal(double precioTotal)      { this.precioTotal = precioTotal; }

    @Override
    public String toString() {
        return "PedidoDetalleDTO{" +
               "idPedido="       + idPedido      +
               ", cliente='"     + nombreCliente + '\'' +
               ", dni='"         + dniCliente    + '\'' +
               ", fechaCompra="  + fechaCompra   +
               ", precioTotal="  + precioTotal   +
               '}';
    }
}