package controller;

import dao.UsuarioDAO;
import dao.UsuarioDAOImpl;
import model.Usuario;
import view.LoginView;
import view.RegistroView;
import view.DashboardView;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/*
 * Controlador de la ventana de Login.
 * Escucha eventos de LoginView, valida credenciales con UsuarioDAO
 * y redirige al Dashboard o muestra error.
 */
public class LoginController {

    private final LoginView    vista;
    private final UsuarioDAO  usuarioDAO;

    public LoginController(LoginView vista) {
        this.vista      = vista;
        this.usuarioDAO = new UsuarioDAOImpl();
        initEventos();
    }

    private void initEventos() {

        // Botón Entrar
        vista.getBtnEntrar().addActionListener(e -> validarLogin());

        // Pulsar Enter en cualquier campo también lanza el login
        vista.getBtnEntrar().getRootPane().setDefaultButton(vista.getBtnEntrar());

        // Enlace a Registro
        vista.getLblRegistro().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                vista.dispose();
                new RegistroView();
            }
        });
    }

    private void validarLogin() {
        String username = vista.getUsername();
        String password = vista.getPassword();

        // Validación básica de campos vacíos
        if (username.isEmpty() || password.isEmpty()) {
            vista.mostrarError("Por favor rellena todos los campos.");
            return;
        }

        // Consulta en BD — la password debe venir hasheada si así se guardó
        Usuario usuario = usuarioDAO.login(username, password);

        if (usuario != null) {
            vista.limpiarError();
            vista.dispose();
            new DashboardView(usuario); // Pasa el usuario para controlar permisos
        } else {
            vista.mostrarError("Usuario o contraseña incorrectos.");
        }
    }
}