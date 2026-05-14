package view;

import controller.LoginController;

import javax.swing.*;
import java.awt.*;

// Ventana de Login.
// Contiene: campo username, JPasswordField, botón Entrar y enlace a Registro.
// La lógica de validación la gestiona LoginController.

public class LoginView extends JFrame {

    // Componentes
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JButton        btnEntrar;
    private JLabel         lblRegistro;
    private JLabel         lblError;

    public LoginView() {
        initComponentes();
        new LoginController(this);
    }

    private void initComponentes() {
        setTitle("Tienda Fútbol — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con padding
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(6, 0, 6, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Título
        JLabel lblTitulo = new JLabel("Iniciar Sesión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
        panel.add(lblTitulo, gbc);

        // Username
        panel.add(new JLabel("Usuario:"), gbc);
        txtUsername = new JTextField();
        panel.add(txtUsername, gbc);

        // Password
        panel.add(new JLabel("Contraseña:"), gbc);
        txtPassword = new JPasswordField();
        panel.add(txtPassword, gbc);

        // Label de error (oculto por defecto)
        lblError = new JLabel("", SwingConstants.CENTER);
        lblError.setForeground(Color.RED);
        lblError.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lblError, gbc);

        // Botón Entrar
        btnEntrar = new JButton("Entrar");
        btnEntrar.setBackground(new Color(30, 144, 255));
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        panel.add(btnEntrar, gbc);

        // Enlace a Registro
        lblRegistro = new JLabel("¿No tienes cuenta? Regístrate aquí", SwingConstants.CENTER);
        lblRegistro.setForeground(new Color(30, 144, 255));
        lblRegistro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblRegistro.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lblRegistro, gbc);

        add(panel);
        setVisible(true);
    }

    
    // Métodos que usa el Controller para leer/escribir la vista

    public String getUsername()    { return txtUsername.getText().trim(); }
    public String getPassword()    { return new String(txtPassword.getPassword()); }
    public JButton getBtnEntrar()  { return btnEntrar; }
    public JLabel getLblRegistro() { return lblRegistro; }

    // Muestra u oculta el mensaje de error
    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    public void limpiarError() {
        lblError.setText("");
    }
}