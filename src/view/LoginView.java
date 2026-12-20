package view;

import controller.LoginController;
import view.ui.Boton;
import view.ui.Campos;
import view.ui.Iconos;
import view.ui.Paneles;
import view.ui.Paneles.Estilo;
import view.ui.Tema;

import javax.swing.*;
import java.awt.*;

// Ventana de Login de Dorsal.
// Izquierda: panel de marca. Derecha: formulario de acceso.
// La lógica de validación la gestiona LoginController.

public class LoginView extends JFrame {

    // Componentes
    private JTextField     txtUsername;
    private JPasswordField txtPassword;
    private JButton        btnEntrar;
    private JButton        lblRegistro;
    private JLabel         lblError;

    public LoginView() {
        initComponentes();
        new LoginController(this);
    }

    private void initComponentes() {
        setTitle("Dorsal: iniciar sesión");
        setIconImage(Iconos.imagenLogo(64));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(880, 540);
        setMinimumSize(new Dimension(760, 500));
        setLocationRelativeTo(null);

        JPanel raiz = new Paneles.Panel(new GridLayout(1, 2), Paneles.Fondo.FONDO);
        raiz.add(crearPanelMarca());
        raiz.add(crearPanelFormulario());
        setContentPane(raiz);
        setVisible(true);
    }

    // Panel izquierdo con la identidad de la tienda
    private JPanel crearPanelMarca() {
        JPanel marca = new Paneles.Panel(new GridBagLayout(), Paneles.Fondo.LATERAL) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Un gran "10" de fondo, como el dorsal en la espalda de una camiseta
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(Tema.fuente(Font.BOLD, 340));
                g2.setColor(new Color(255, 255, 255, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("10", getWidth() - fm.stringWidth("10") + 40, getHeight() + 60);
                g2.dispose();
            }
        };
        marca.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel logo = Iconos.marca(44, 30, Color.WHITE);
        gbc.insets = new Insets(0, 0, 18, 0);
        marca.add(logo, gbc);

        JLabel lema = new Paneles.Texto(
            "<html>Camisetas, chándales y pedidos<br>de tu tienda, en un solo vestuario.</html>",
            Estilo.LATERAL_SUAVE);
        lema.setFont(Tema.fuente(Font.PLAIN, 16));
        gbc.insets = new Insets(0, 0, 0, 0);
        marca.add(lema, gbc);

        // Empuja el contenido hacia arriba
        gbc.weighty = 1;
        marca.add(Box.createVerticalGlue(), gbc);
        return marca;
    }

    // Panel derecho con el formulario de acceso
    private JPanel crearPanelFormulario() {
        JPanel contenedor = new Paneles.Panel(new GridBagLayout(), Paneles.Fondo.FONDO);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        gbc.insets = new Insets(0, 0, 4, 0);
        form.add(new Paneles.Texto("Iniciar sesión", Estilo.TITULO), gbc);
        gbc.insets = new Insets(0, 0, 26, 0);
        form.add(new Paneles.Texto("Entra con tu usuario de la tienda.", Estilo.SUAVE), gbc);

        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(new Paneles.Texto("Usuario", Estilo.ETIQUETA), gbc);
        txtUsername = new Campos.Texto("tu usuario");
        gbc.insets = new Insets(0, 0, 16, 0);
        form.add(txtUsername, gbc);

        gbc.insets = new Insets(0, 0, 6, 0);
        form.add(new Paneles.Texto("Contraseña", Estilo.ETIQUETA), gbc);
        txtPassword = new Campos.Clave("••••••••");
        gbc.insets = new Insets(0, 0, 8, 0);
        form.add(txtPassword, gbc);

        // Mensaje de error (vacío por defecto)
        lblError = new Paneles.Texto(" ", Estilo.ERROR);
        gbc.insets = new Insets(0, 0, 12, 0);
        form.add(lblError, gbc);

        btnEntrar = new Boton("Entrar", Boton.Variante.PRIMARIO);
        gbc.insets = new Insets(0, 0, 14, 0);
        form.add(btnEntrar, gbc);

        JPanel registro = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        registro.setOpaque(false);
        registro.add(new Paneles.Texto("¿No tienes cuenta?", Estilo.SUAVE));
        lblRegistro = new Boton("Regístrate", Boton.Variante.ENLACE);
        registro.add(lblRegistro);
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(registro, gbc);

        form.setPreferredSize(new Dimension(320, form.getPreferredSize().height));
        contenedor.add(form);
        return contenedor;
    }


    // Métodos que usa el Controller para leer/escribir la vista

    public String getUsername()    { return txtUsername.getText().trim(); }
    public String getPassword()    { return new String(txtPassword.getPassword()); }
    public JButton getBtnEntrar()  { return btnEntrar; }
    public JButton getLblRegistro() { return lblRegistro; }

    // Muestra u oculta el mensaje de error
    public void mostrarError(String mensaje) {
        lblError.setText(mensaje);
    }

    public void limpiarError() {
        lblError.setText(" ");
    }
}
