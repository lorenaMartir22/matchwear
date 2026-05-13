package model;

public class Chandal {
    
    // ATRIBUTOS

    private int id;
    private String equipo;
    private String temporada; // EJ: "2024/2025"
    private String talla; // EJ: "S", "M", "L", "XL"
    private String tipo; // "ENTRENAMIENTO" O "CASUAL"
    private boolean incluyeChaqueta;
    private boolean incluyePantalon;
    private double precio;
    private int stockDisponible;

    // CONSTRUCTORES

    // CONSTRUCTOR VACÍO PARA DAO

    public Chandal() {}

    // CONSTRUCTOR COMPLETO
    // id               - Clave primaria (0 si aún no persistido)
    // equipo           - Nombre del equipo (ej: "FC Barcelona")
    // temporada        - Temporada (ej: "2024/2025")
    // talla            - Talla de la prenda
    // tipo             - "ENTRENAMIENTO" o "CASUAL"
    // incluyeChaqueta  - true si el pack incluye chaqueta
    // incluyePantalon  - true si el pack incluye pantalón
    // precio           - Precio de venta al público
    // stockDisponible  - Unidades disponibles en almacén

    public Chandal(int id, String equipo, String temporada, String talla, String tipo, boolean incluyeChaqueta,
            boolean incluyePantalon, double precio, int stockDisponible) {
        this.id = id;
        this.equipo = equipo;
        this.temporada = temporada;
        this.talla = talla;
        this.tipo = tipo;
        this.incluyeChaqueta = incluyeChaqueta;
        this.incluyePantalon = incluyePantalon;
        this.precio = precio;
        this.stockDisponible = stockDisponible;
    }

    // GETTERS Y SETTERS
    
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEquipo() {
        return equipo;
    }

    public void setEquipo(String equipo) {
        this.equipo = equipo;
    }

    public String getTemporada() {
        return temporada;
    }

    public void setTemporada(String temporada) {
        this.temporada = temporada;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public boolean isIncluyeChaqueta() {
        return incluyeChaqueta;
    }

    public void setIncluyeChaqueta(boolean incluyeChaqueta) {
        this.incluyeChaqueta = incluyeChaqueta;
    }

    public boolean isIncluyePantalon() {
        return incluyePantalon;
    }

    public void setIncluyePantalon(boolean incluyePantalon) {
        this.incluyePantalon = incluyePantalon;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
    }

    // toString
    @Override
    public String toString() {
        return "Chandal [id=" + id + ", equipo=" + equipo + ", temporada=" + temporada + ", talla=" + talla + ", tipo="
                + tipo + ", incluyeChaqueta=" + incluyeChaqueta + ", incluyePantalon=" + incluyePantalon + ", precio="
                + precio + ", stockDisponible=" + stockDisponible + "]";
    }

    
    
}
