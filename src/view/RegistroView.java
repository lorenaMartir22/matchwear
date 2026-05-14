package view;

import controller.RegistroController;

import javax.swing.*;
import java.awt.*;


 // Ventana de Registro dinámico.
 // Muestra u oculta campos según el rol seleccionado en el JComboBox.
 // La lógica de inserción la gestiona RegistroController.
 
public class RegistroView extends JFrame {

    // Campos comunes
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JTextField     txtEmail;
    private JTextField     txtNombre;
    private JTextField     txtApellidos;
    private JTextField     txtDni;
    private JComboBox<String> cmbRol;

    // Campos exclusivos de Cliente
    private JLabel     lblDireccion;
    private JTextField txtDireccion;
    private JLabel     lblTelefono;
    private JTextField txtTelefono;

    // Campos exclusivos de Empleado
    private JLabel     lblPuesto;
    private JTextField txtPuesto;
    private JLabel     lblFecha;
    private JTextField txtFecha;       // Formato YYYY-MM-DD

    // Botones
    private JButton btnGuardar;
    private JButton btnVolver;

    // Label de feedback
    private JLabel lblMensaje;

    public RegistroView() {
        initComponentes();
        new RegistroController(this);
    }

    private void initComponentes() {
        setTitle("Tienda Fútbol — Registro");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(460, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(4, 0, 4, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Título
        JLabel lblTitulo = new JLabel("Registro de Usuario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(lblTitulo, gbc);

        // Selector de rol — va primero para que el Controller
        // pueda mostrar/ocultar campos al cambiar la selección
        panel.add(new JLabel("Rol:"), gbc);
        cmbRol = new JComboBox<>(new String[]{"CLIENTE", "EMPLEADO"});
        panel.add(cmbRol, gbc);

        // Campos comunes
        panel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(); panel.add(txtUsername, gbc);

        panel.add(new JLabel("Contraseña:"), gbc);
        txtPassword = new JPasswordField(); panel.add(txtPassword, gbc);

        panel.add(new JLabel("Email:"), gbc);
        txtEmail = new JTextField(); panel.add(txtEmail, gbc);

        panel.add(new JLabel("Nombre:"), gbc);
        txtNombre = new JTextField(); panel.add(txtNombre, gbc);

        panel.add(new JLabel("Apellidos:"), gbc);
        txtApellidos = new JTextField(); panel.add(txtApellidos, gbc);

        panel.add(new JLabel("DNI:"), gbc);
        txtDni = new JTextField(); panel.add(txtDni, gbc);

        // Campos de Cliente
        lblDireccion = new JLabel("Dirección de envío:");
        txtDireccion = new JTextField();
        lblTelefono  = new JLabel("Teléfono:");
        txtTelefono  = new JTextField();
        panel.add(lblDireccion, gbc);
        panel.add(txtDireccion, gbc);
        panel.add(lblTelefono,  gbc);
        panel.add(txtTelefono,  gbc);

        // Campos de Empleado (ocultos por defecto) 
        lblPuesto = new JLabel("Puesto:");
        txtPuesto = new JTextField();
        lblFecha  = new JLabel("Fecha contratación (YYYY-MM-DD):");
        txtFecha  = new JTextField();
        panel.add(lblPuesto, gbc);
        panel.add(txtPuesto, gbc);
        panel.add(lblFecha,  gbc);
        panel.add(txtFecha,  gbc);

        // Ocultamos los de Empleado al inicio
        setVisibleCamposEmpleado(false);

        // Mensaje de feedback
        lblMensaje = new JLabel("", SwingConstants.CENTER);
        lblMensaje.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lblMensaje, gbc);

        // Botones
        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 0));
        btnVolver  = new JButton("← Volver");
        btnGuardar = new JButton("Registrar");
        btnGuardar.setBackground(new Color(34, 139, 34));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);
        panelBotones.add(btnVolver);
        panelBotones.add(btnGuardar);
        panel.add(panelBotones, gbc);

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        add(scroll);
        setVisible(true);
    }

    // Control de visibilidad dinámica

    public void setVisibleCamposCliente(boolean visible) {
        lblDireccion.setVisible(visible);
        txtDireccion.setVisible(visible);
        lblTelefono.setVisible(visible);
        txtTelefono.setVisible(visible);
        revalidate();
        repaint();
    }

    public void setVisibleCamposEmpleado(boolean visible) {
        lblPuesto.setVisible(visible);
        txtPuesto.setVisible(visible);
        lblFecha.setVisible(visible);
        txtFecha.setVisible(visible);
        revalidate();
        repaint();
    }

    
    // Getters que usa el Controller

    public String getRol()           { return (String) cmbRol.getSelectedItem(); }
    public String getUsername()      { return txtUsername.getText().trim(); }
    public String getPassword()      { return new String(txtPassword.getPassword()); }
    public String getEmail()         { return txtEmail.getText().trim(); }
    public String getNombre()        { return txtNombre.getText().trim(); }
    public String getApellidos()     { return txtApellidos.getText().trim(); }
    public String getDni()           { return txtDni.getText().trim(); }
    public String getDireccion()     { return txtDireccion.getText().trim(); }
    public String getTelefono()      { return txtTelefono.getText().trim(); }
    public String getPuesto()        { return txtPuesto.getText().trim(); }
    public String getFechaTexto()    { return txtFecha.getText().trim(); }

    public JComboBox<String> getCmbRol()  { return cmbRol; }
    public JButton getBtnGuardar()        { return btnGuardar; }
    public JButton getBtnVolver()         { return btnVolver; }

    public void mostrarMensaje(String msg, boolean esError) {
        lblMensaje.setForeground(esError ? Color.RED : new Color(34, 139, 34));
        lblMensaje.setText(msg);
    }

    public void limpiarCampos() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtEmail.setText("");
        txtNombre.setText("");
        txtApellidos.setText("");
        txtDni.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtPuesto.setText("");
        txtFecha.setText("");
        lblMensaje.setText("");
    }
}