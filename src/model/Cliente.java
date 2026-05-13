package model;

// Hereda todos los atributos de Usuario

public class Cliente extends Usuario {
    
    private String direccionEnvio;
    private String telefonoContacto;


    // CONSTRUCTORES

    // CONSTRUCTOR VACÍO PARA DAO

    public Cliente(){
        super();
    }

    // Constructor completo
    // id               -> Clave primaria
    // username         -> Nombre de usuario único
    // password         -> Contraseña hasheada
    // email            -> Correo electrónico
    // nombre           -> Nombre real
    // apellidos        -> Apellidos
    // dni              -> DNI
    // direccionEnvio   -> Dirección de envío de pedidos
    // telefonoContacto -> Teléfono de contacto

    public Cliente(int id, String username, String password, String email, String nombre, String apellidos, String dni,
            String rol, String direccionEnvio, String telefonoContacto) {
        super(id, username, password, email, nombre, apellidos, dni, "CLIENTE"); // El rol se asigna automaticamente a todos los clientes
        this.direccionEnvio = direccionEnvio;
        this.telefonoContacto = telefonoContacto;
    }

    // GETTERS Y SETTERS

    public String getDireccionEnvio() {
        return direccionEnvio;
    }

    public void setDireccionEnvio(String direccionEnvio) {
        this.direccionEnvio = direccionEnvio;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

   // toString (sin contraseña por seguridad)

   @Override
    public String toString() {
        return "Cliente{" +
               "id="                + getId()           +
               ", username='"       + getUsername()     + '\'' +
               ", nombre='"         + getNombre()       + '\'' +
               ", apellidos='"      + getApellidos()    + '\'' +
               ", dni='"            + getDni()          + '\'' +
               ", email='"          + getEmail()        + '\'' +
               ", direccionEnvio='" + direccionEnvio    + '\'' +
               ", telefono='"       + telefonoContacto  + '\'' +
               '}';
    }
}
