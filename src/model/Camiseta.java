package model;

public class Camiseta {
    
    // ATRIBUTOS

    private int id;
    private String equipo;
    private String temporada; // Ej: "2024/2025"
    private String talla; // Ej: "S", "M", "L", "XL", "XXL"
    private String dorsalNombre; // Ej: "10 - MESSI" — null si es genérica
    private double precio;
    private int stockDisponible;

    // CONSTRUCTORES

    // CONSTRUCTOR VACÍO PARA DAO

    public Camiseta(){}

    // CONSTRUCTOR COMMPLETO
    // id              -> Clave primaria (0 si aún no persistida)
    // equipo          -> Nombre del equipo (ej: "Real Madrid")
    // temporada       -> Temporada (ej: "2024/2025")
    // talla           -> Talla de la prenda
    // dorsalNombre    -> Dorsal y nombre serigrafiado; null si es genérica
    // precio          -> Precio de venta al público
    // stockDisponible -> Unidades disponibles en almacén

    public Camiseta(int id, String equipo, String temporada, String talla, String dorsalNombre, double precio,
            int stockDisponible) {
        this.id = id;
        this.equipo = equipo;
        this.temporada = temporada;
        this.talla = talla;
        this.dorsalNombre = dorsalNombre;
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


    public String getDorsalNombre() {
        return dorsalNombre;
    }


    public void setDorsalNombre(String dorsalNombre) {
        this.dorsalNombre = dorsalNombre;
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
        return "Camiseta [id=" + id + ", equipo=" + equipo + ", temporada=" + temporada + ", talla=" + talla
                + ", dorsalNombre=" + dorsalNombre + ", precio=" + precio + ", stockDisponible=" + stockDisponible
                + "]";
    }

    
    
}
