package model;

public class LineaPedido {
    
    private int id;
    private int idPedido;
    private String tipoProducto; // "CAMISETA" O "CHANDAL"
    private int idProducto; // FK a camisetas.id o chandales.id
    private int cantidad;
    private double precioUnidad;
    private double subtotal; // Calculado en la BD: cantidad * precioUnidad

    // CONSTRUCTORES
    // CONSTRUCTOR VACÍO PARA DAO

    public LineaPedido(){}

    // CONSTRUCTOR PARA INSERT (sin id ni subtotal)
    // idPedido      - FK al pedido cabecera
    // tipoProducto  - "CAMISETA" o "CHANDAL"
    // idProducto    - id del producto en su tabla correspondiente
    // cantidad      - Unidades compradas de este producto
    // precioUnidad  - Precio unitario en el momento de la compra
    
    public LineaPedido(int idPedido, String tipoProducto, int idProducto, int cantidad, double precioUnidad) {
        this.idPedido = idPedido;
        this.tipoProducto = tipoProducto;
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.precioUnidad = precioUnidad;
    }

    // CONSTRUCTOR COMPLETO
    // id            - Clave primaria
    // idPedido      - FK al pedido cabecera
    // tipoProducto  - "CAMISETA" o "CHANDAL"
    // idProducto    - id del producto en su tabla correspondiente
    // cantidad      - Unidades compradas
    // precioUnidad  - Precio unitario en el momento de la compra
    // subtotal      - Valor calculado por la BD (cantidad * precioUnidad)

    public LineaPedido(int id, int idPedido, String tipoProducto, int idProducto, int cantidad, double precioUnidad,
            double subtotal) {
        this.id = id;
        this.idPedido = idPedido;
        this.tipoProducto = tipoProducto;
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.precioUnidad = precioUnidad;
        this.subtotal = subtotal;
    }

    // GETTERS Y SETTERS

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPedido() {
        return idPedido;
    }

    public void setIdPedido(int idPedido) {
        this.idPedido = idPedido;
    }

    public String getTipoProducto() {
        return tipoProducto;
    }

    public void setTipoProducto(String tipoProducto) {
        this.tipoProducto = tipoProducto;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecioUnidad() {
        return precioUnidad;
    }

    public void setPrecioUnidad(double precioUnidad) {
        this.precioUnidad = precioUnidad;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    // toString 

    @Override
    public String toString() {
        return "LineaPedido [id=" + id + ", idPedido=" + idPedido + ", tipoProducto=" + tipoProducto + ", idProducto="
                + idProducto + ", cantidad=" + cantidad + ", precioUnidad=" + precioUnidad + ", subtotal=" + subtotal
                + "]";
    }
}
