package dto;

/*
 * DTO para mostrar una línea de pedido con la descripción completa del producto.
 * Agrupa datos de: lineas_pedido + camisetas/chandales (según tipo_producto).
 * No representa ninguna tabla directamente, solo el resultado de un JOIN + UNION.
 */
public class LineaPedidoDetalleDTO {

    private int    idLinea;
    private int    idPedido;
    private String tipoProducto;    // "CAMISETA" o "CHANDAL"
    private int    idProducto;
    private String equipo;          // De camisetas o chandales
    private String temporada;       // De camisetas o chandales
    private String talla;           // De camisetas o chandales
    private String descripcionExtra; // dorsal_nombre (camiseta) o tipo+composicion (chandal)
    private int    cantidad;
    private double precioUnidad;
    private double subtotal;        // cantidad * precioUnidad, calculado en BD

    // Constructor vacío
    public LineaPedidoDetalleDTO() {}

    // Constructor completo
    // idLinea          -> id de la línea de pedido
    // idPedido         -> id del pedido al que pertenece
    // tipoProducto     -> "CAMISETA" o "CHANDAL"
    // idProducto       -> id en su tabla de producto
    // equipo           -> nombre del equipo
    // temporada        -> temporada del producto
    // talla            -> talla del producto
    // descripcionExtra -> dorsal/nombre si es camiseta; tipo si es chándal
    // cantidad         -> unidades compradas
    // precioUnidad     -> precio unitario en el momento de la compra
    // subtotal         -> cantidad * precioUnidad
    public LineaPedidoDetalleDTO(int idLinea, int idPedido, String tipoProducto,
                                  int idProducto, String equipo, String temporada,
                                  String talla, String descripcionExtra,
                                  int cantidad, double precioUnidad, double subtotal) {
        this.idLinea          = idLinea;
        this.idPedido         = idPedido;
        this.tipoProducto     = tipoProducto;
        this.idProducto       = idProducto;
        this.equipo           = equipo;
        this.temporada        = temporada;
        this.talla            = talla;
        this.descripcionExtra = descripcionExtra;
        this.cantidad         = cantidad;
        this.precioUnidad     = precioUnidad;
        this.subtotal         = subtotal;
    }

    // Getters y Setters
    public int    getIdLinea()                       { return idLinea; }
    public void   setIdLinea(int idLinea)            { this.idLinea = idLinea; }

    public int    getIdPedido()                      { return idPedido; }
    public void   setIdPedido(int idPedido)          { this.idPedido = idPedido; }

    public String getTipoProducto()                          { return tipoProducto; }
    public void   setTipoProducto(String tipoProducto)       { this.tipoProducto = tipoProducto; }

    public int    getIdProducto()                    { return idProducto; }
    public void   setIdProducto(int idProducto)      { this.idProducto = idProducto; }

    public String getEquipo()                        { return equipo; }
    public void   setEquipo(String equipo)           { this.equipo = equipo; }

    public String getTemporada()                     { return temporada; }
    public void   setTemporada(String temporada)     { this.temporada = temporada; }

    public String getTalla()                         { return talla; }
    public void   setTalla(String talla)             { this.talla = talla; }

    public String getDescripcionExtra()                          { return descripcionExtra; }
    public void   setDescripcionExtra(String descripcionExtra)   { this.descripcionExtra = descripcionExtra; }

    public int    getCantidad()                      { return cantidad; }
    public void   setCantidad(int cantidad)          { this.cantidad = cantidad; }

    public double getPrecioUnidad()                          { return precioUnidad; }
    public void   setPrecioUnidad(double precioUnidad)       { this.precioUnidad = precioUnidad; }

    public double getSubtotal()                      { return subtotal; }
    public void   setSubtotal(double subtotal)       { this.subtotal = subtotal; }

    @Override
    public String toString() {
        return "LineaPedidoDetalleDTO{" +
               "idLinea="          + idLinea          +
               ", idPedido="       + idPedido         +
               ", tipoProducto='"  + tipoProducto     + '\'' +
               ", equipo='"        + equipo           + '\'' +
               ", temporada='"     + temporada        + '\'' +
               ", talla='"         + talla            + '\'' +
               ", descripcion='"   + descripcionExtra + '\'' +
               ", cantidad="       + cantidad         +
               ", precioUnidad="   + precioUnidad     +
               ", subtotal="       + subtotal         +
               '}';
    }
}