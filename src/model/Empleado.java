package model;

import java.time.LocalDate;

// Hereda todos los atributos de Usuario

public class Empleado extends Usuario{
    
    // ATRIBUTOS

    private String puesto;
    private LocalDate fechaContratacion;

    // CONSTRUCTORES 

    // CONSTRUCTOR VACÍO PARA DAO

    public Empleado(){
        super();
    }

    // CONSTRUCTOR COMPLETO
    // id                -> Clave primaria
    // username          -> Nombre de usuario único
    // password          -> Contraseña hasheada
    // email             -> Correo electrónico
    // nombre            -> Nombre real
    // apellidos         -> Apellidos
    // dni               -> DNI
    // puesto            -> Puesto de trabajo (ej: "Dependiente", "Manager")
    // fechaContratacion -> Fecha de alta en la empresa
    
    public Empleado(int id, String username, String password, String email, String nombre, String apellidos, String dni,
            String rol, String puesto, LocalDate fechaContratacion) {
        
        super(id, username, password, email, nombre, apellidos, dni, "EMPLEADO");// El rol se asigna automaticamente a todos los empleados
        this.puesto = puesto;
        this.fechaContratacion = fechaContratacion;
    }

    // GETTERS Y SETTERS
    
    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public LocalDate getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(LocalDate fechaContratacion) {
        this.fechaContratacion = fechaContratacion;
    }

   // toString (sin contraseña por seguridad)

    @Override
    public String toString() {
        return "Empleado{" +
               "id="                  + getId()              +
               ", username='"         + getUsername()        + '\'' +
               ", nombre='"           + getNombre()          + '\'' +
               ", apellidos='"        + getApellidos()       + '\'' +
               ", dni='"              + getDni()             + '\'' +
               ", email='"            + getEmail()           + '\'' +
               ", puesto='"           + puesto               + '\'' +
               ", fechaContratacion=" + fechaContratacion    +
               '}';
    }
}
