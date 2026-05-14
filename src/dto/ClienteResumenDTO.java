package dto;

/*
 * DTO para mostrar un resumen de cliente en tablas de la vista.
 * Agrupa datos de: usuarios + clientes en una sola clase plana.
 * Evita tener que manejar dos objetos separados en la vista.
 */
public class ClienteResumenDTO {

    private int    id;
    private String nombreCompleto;    // CONCAT(nombre, ' ', apellidos)
    private String dni;
    private String email;
    private String telefono;
    private String direccionEnvio;

    // Constructor vacío
    public ClienteResumenDTO() {}

    // Constructor completo
    // id             -> id del usuario/cliente
    // nombreCompleto -> nombre y apellidos concatenados
    // dni            -> documento de identidad
    // email          -> correo electrónico
    // telefono       -> teléfono de contacto
    // direccionEnvio -> dirección de envío registrada
    public ClienteResumenDTO(int id, String nombreCompleto, String dni,
                              String email, String telefono, String direccionEnvio) {
        this.id             = id;
        this.nombreCompleto = nombreCompleto;
        this.dni            = dni;
        this.email          = email;
        this.telefono       = telefono;
        this.direccionEnvio = direccionEnvio;
    }

    // Getters y Setters
    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }

    public String getNombreCompleto()                        { return nombreCompleto; }
    public void   setNombreCompleto(String nombreCompleto)   { this.nombreCompleto = nombreCompleto; }

    public String getDni()                   { return dni; }
    public void   setDni(String dni)         { this.dni = dni; }

    public String getEmail()                 { return email; }
    public void   setEmail(String email)     { this.email = email; }

    public String getTelefono()                      { return telefono; }
    public void   setTelefono(String telefono)       { this.telefono = telefono; }

    public String getDireccionEnvio()                        { return direccionEnvio; }
    public void   setDireccionEnvio(String direccionEnvio)   { this.direccionEnvio = direccionEnvio; }

    @Override
    public String toString() {
        return "ClienteResumenDTO{" +
               "id="               + id             +
               ", nombre='"        + nombreCompleto + '\'' +
               ", dni='"           + dni            + '\'' +
               ", email='"         + email          + '\'' +
               ", telefono='"      + telefono       + '\'' +
               ", direccion='"     + direccionEnvio + '\'' +
               '}';
    }
}