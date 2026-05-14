package controller;

import dao.UsuarioDAO;
import dao.UsuarioDAOImpl;
import model.Cliente;
import model.Empleado;
import view.LoginView;
import view.RegistroView;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/*
 * Controlador de la ventana de Registro.
 * Gestiona el formulario dinámico y la inserción con transacción.
 */
public class RegistroController {

    private final RegistroView vista;
    private final UsuarioDAO  usuarioDAO;

    public RegistroController(RegistroView vista) {
        this.vista      = vista;
        this.usuarioDAO = new UsuarioDAOImpl();
        initEventos();
    }

    private void initEventos() {

        // Cambio de rol → mostrar/ocultar campos dinámicamente
        vista.getCmbRol().addActionListener(e -> actualizarCamposDinamicos());

        // Estado inicial según el rol por defecto (CLIENTE)
        actualizarCamposDinamicos();

        // Botón Registrar
        vista.getBtnGuardar().addActionListener(e -> registrar());

        // Botón Volver
        vista.getBtnVolver().addActionListener(e -> {
            vista.dispose();
            new LoginView();
        });
    }

    // Muestra u oculta los campos según el rol seleccionado
    private void actualizarCamposDinamicos() {
        String rol = vista.getRol();
        vista.setVisibleCamposCliente("CLIENTE".equals(rol));
        vista.setVisibleCamposEmpleado("EMPLEADO".equals(rol));
    }

    private void registrar() {
        // Validar campos comunes vacíos
        if (vista.getUsername().isEmpty() || vista.getPassword().isEmpty() ||
            vista.getEmail().isEmpty()    || vista.getNombre().isEmpty()   ||
            vista.getApellidos().isEmpty()|| vista.getDni().isEmpty()) {
            vista.mostrarMensaje("Rellena todos los campos obligatorios.", true);
            return;
        }

        String rol = vista.getRol();
        boolean exito;

        if ("CLIENTE".equals(rol)) {
            exito = registrarCliente();
        } else {
            exito = registrarEmpleado();
        }

        if (exito) {
            vista.mostrarMensaje("Registro completado correctamente.", false);
            vista.limpiarCampos();
        }
    }

    private boolean registrarCliente() {
        if (vista.getDireccion().isEmpty() || vista.getTelefono().isEmpty()) {
            vista.mostrarMensaje("Rellena dirección y teléfono.", true);
            return false;
        }

        Cliente cliente = new Cliente(
            0,
            vista.getUsername(),
            vista.getPassword(),
            vista.getEmail(),
            vista.getNombre(),
            vista.getApellidos(),
            vista.getDni(),
            "CLIENTE",
            vista.getDireccion(),
            vista.getTelefono()
        );

        boolean exito = usuarioDAO.insertarCliente(cliente);
        if (!exito) vista.mostrarMensaje("Error al registrar. Username, email o DNI ya existen.", true);
        return exito;
    }

    private boolean registrarEmpleado() {
        if (vista.getPuesto().isEmpty() || vista.getFechaTexto().isEmpty()) {
            vista.mostrarMensaje("Rellena puesto y fecha de contratación.", true);
            return false;
        }

        // Validar formato de fecha
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(vista.getFechaTexto());
        } catch (DateTimeParseException ex) {
            vista.mostrarMensaje("Formato de fecha incorrecto. Usa YYYY-MM-DD.", true);
            return false;
        }

        Empleado empleado = new Empleado(
            0,
            vista.getUsername(),
            vista.getPassword(),
            vista.getEmail(),
            vista.getNombre(),
            vista.getApellidos(),
            vista.getDni(),
            "EMPLEADO",
            vista.getPuesto(),
            fecha
        );

        boolean exito = usuarioDAO.insertarEmpleado(empleado);
        if (!exito) vista.mostrarMensaje("Error al registrar. Username, email o DNI ya existen.", true);
        return exito;
    }
}