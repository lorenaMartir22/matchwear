package model;

import java.time.LocalDateTime;

public class Pedido {
    
    //ATRIBUTOS

    private int id;
    private int idCliente;
    private LocalDateTime fechaCompra;
    private double precioTotal;

    // CONSTRUCTORES

    // CONSTRUCTOR VACÍO PARA DAO

    public Pedido(){}

    // CONSTRUCTOR COMPLETO
    // id          - Clave primaria 
    // idCliente   - FK a la tabla clientes
    // fechaCompra - Fecha y hora exacta del pedido
    // precioTotal - Suma de subtotales de todas las líneas del pedido

    public Pedido(int id, int idCliente, LocalDateTime fechaCompra, double precioTotal) {
        this.id = id;
        this.idCliente = idCliente;
        this.fechaCompra = fechaCompra;
        this.precioTotal = precioTotal;
    }

    // GETTERS Y SETTERS
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        this.idCliente = idCliente;
    }

    public LocalDateTime getFechaCompra() {
        return fechaCompra;
    }

    public void setFechaCompra(LocalDateTime fechaCompra) {
        this.fechaCompra = fechaCompra;
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public void setPrecioTotal(double precioTotal) {
        this.precioTotal = precioTotal;
    }

    // toString

    @Override
    public String toString() {
        return "Pedido [id=" + id + ", idCliente=" + idCliente + ", fechaCompra=" + fechaCompra + ", precioTotal="
                + precioTotal + "]";
    }
}
