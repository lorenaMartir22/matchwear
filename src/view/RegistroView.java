package view;

import controller.RegistroController;
import view.ui.Boton;
import view.ui.Campos;
import view.ui.Iconos;
import view.ui.Paneles;
import view.ui.Paneles.Estilo;

import javax.swing.*;
import java.awt.*;


 // Ventana de Registro de Matchwear.
 // Muestra u oculta campos según el rol seleccionado.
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
        setTitle("Matchwear: crear cuenta");
        setIconImage(Iconos.imagenLogo(64));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(680, 720);
        setMinimumSize(new Dimension(600, 560));
        setLocationRelativeTo(null);

        JPanel raiz = new Paneles.Panel(new BorderLayout(), Paneles.Fondo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // Cabecera: marca + título
        JPanel cabecera = new JPanel(new GridLayout(0, 1, 0, 4));
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 4, 18, 4));
        cabecera.add(Iconos.marca(28, 18, null));
        cabecera.add(new Paneles.Texto("Crear cuenta", Estilo.TITULO));
        cabecera.add(new Paneles.Texto("Los clientes compran; los empleados gestionan la tienda.", Estilo.SUAVE));
        raiz.add(cabecera, BorderLayout.NORTH);

        // Tarjeta con el formulario a dos columnas
        Paneles.Tarjeta tarjeta = new Paneles.Tarjeta(new GridBagLayout());
        tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        cmbRol = Campos.desplegable(new String[]{"CLIENTE", "EMPLEADO"});
        txtUsername  = new Campos.Texto("nombre de usuario");
        txtPassword  = new Campos.Clave("mínimo 6 caracteres");
        txtEmail     = new Campos.Texto("correo@ejemplo.com");
        txtNombre    = new Campos.Texto("Nombre");
        txtApellidos = new Campos.Texto("Apellidos");
        txtDni       = new Campos.Texto("12345678A");

        txtDireccion = new Campos.Texto("Calle, número, ciudad");
        txtTelefono  = new Campos.Texto("600 000 000");
        txtPuesto    = new Campos.Texto("Dependiente, encargado…");
        txtFecha     = new Campos.Texto("AAAA-MM-DD");

        lblDireccion = etiqueta("Dirección de envío");
        lblTelefono  = etiqueta("Teléfono");
        lblPuesto    = etiqueta("Puesto");
        lblFecha     = etiqueta("Fecha de contratación");

        int fila = 0;
        fila = par(tarjeta, fila, etiqueta("Rol"), cmbRol, null, null);
        fila = par(tarjeta, fila, etiqueta("Usuario"), txtUsername, etiqueta("Contraseña"), txtPassword);
        fila = par(tarjeta, fila, etiqueta("Nombre"), txtNombre, etiqueta("Apellidos"), txtApellidos);
        fila = par(tarjeta, fila, etiqueta("Email"), txtEmail, etiqueta("DNI"), txtDni);
        fila = par(tarjeta, fila, lblDireccion, txtDireccion, lblTelefono, txtTelefono);
        fila = par(tarjeta, fila, lblPuesto, txtPuesto, lblFecha, txtFecha);

        // Mensaje de feedback
        lblMensaje = new JLabel(" ");
        lblMensaje.setFont(view.ui.Tema.fuente(Font.BOLD, 13));
        GridBagConstraints gbc = base(0, fila++);
        gbc.gridwidth = 2;
        gbc.insets = new Insets(4, 0, 0, 0);
        tarjeta.add(lblMensaje, gbc);

        // Empuja el contenido hacia arriba cuando sobran filas
        gbc = base(0, fila);
        gbc.gridwidth = 2;
        gbc.weighty = 1;
        tarjeta.add(Box.createVerticalGlue(), gbc);

        JScrollPane scroll = Paneles.scroll(tarjeta);
        raiz.add(scroll, BorderLayout.CENTER);

        // Botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        btnVolver  = new Boton("Volver al inicio de sesión", Boton.Variante.SECUNDARIO);
        btnGuardar = new Boton("Crear cuenta", Boton.Variante.PRIMARIO);
        botones.add(btnVolver);
        botones.add(btnGuardar);
        raiz.add(botones, BorderLayout.SOUTH);

        setContentPane(raiz);

        // Los campos de Empleado empiezan ocultos
        setVisibleCamposEmpleado(false);
        setVisible(true);
    }

    private static JLabel etiqueta(String texto) {
        return new Paneles.Texto(texto, Estilo.ETIQUETA);
    }

    private static GridBagConstraints base(int x, int y) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        return gbc;
    }

    // Añade una fila con dos pares etiqueta + campo (el segundo es opcional)
    private static int par(JPanel p, int fila, JLabel l1, JComponent c1, JLabel l2, JComponent c2) {
        GridBagConstraints gbc = base(0, fila);
        gbc.insets = new Insets(0, 0, 6, l2 != null ? 8 : 0);
        p.add(l1, gbc);
        gbc = base(0, fila + 1);
        gbc.insets = new Insets(0, 0, 16, l2 != null ? 8 : 0);
        p.add(c1, gbc);
        if (l2 != null) {
            gbc = base(1, fila);
            gbc.insets = new Insets(0, 8, 6, 0);
            p.add(l2, gbc);
            gbc = base(1, fila + 1);
            gbc.insets = new Insets(0, 8, 16, 0);
            p.add(c2, gbc);
        }
        return fila + 2;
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
        lblMensaje.setForeground(esError ? view.ui.Tema.c().rojo() : view.ui.Tema.c().primario());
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
        lblMensaje.setText(" ");
    }
}
