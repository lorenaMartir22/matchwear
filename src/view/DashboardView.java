package view;

import controller.DashboardController;
import model.Usuario;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/*
 * Ventana principal de la aplicación.
 * Estructura:
 *   - JMenuBar:       opciones de sesión y tema
 *   - Panel lateral:  botones de módulo (navegación)
 *   - JTable central: muestra los datos del módulo activo
 *   - Panel derecho:  formulario CRUD adaptativo
 */
public class DashboardView extends JFrame {

    private final Usuario usuarioActivo;

    // Componentes principales
    private JMenuBar          menuBar;
    private JMenuItem         itemCambiarPassword;
    private JMenuItem         itemCerrarSesion;
    private JMenuItem         itemTemaClaro;
    private JMenuItem         itemTemaOscuro;

    // Panel lateral de navegación
    private JButton btnModClientes;
    private JButton btnModCamisetas;
    private JButton btnModChandales;
    private JButton btnModPedidos;
    private JButton btnModUsuarios;

    // Tabla central
    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JScrollPane       scrollTabla;

    // Panel derecho — formulario CRUD adaptativo
    private JPanel      panelFormulario;
    private JLabel[]    labelsFormulario;
    private JTextField[]camposFormulario;
    private JComboBox<String> cmbTipoProducto; // Solo visible en módulo Pedidos
    private JButton     btnNuevo;
    private JButton     btnGuardar;
    private JButton     btnEliminar;
    private JLabel      lblModuloActivo;

    public DashboardView(Usuario usuarioActivo) {
        this.usuarioActivo = usuarioActivo;
        initComponentes();
        new DashboardController(this, usuarioActivo);
    }

    private void initComponentes() {
        setTitle("Tienda Fútbol — Dashboard  |  " + usuarioActivo.getNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

       
        // JMenuBar
        
        menuBar             = new JMenuBar();
        JMenu menuSesion    = new JMenu("Sesión");
        JMenu menuTema      = new JMenu("Tema");

        itemCambiarPassword = new JMenuItem("Cambiar contraseña");
        itemCerrarSesion    = new JMenuItem("Cerrar sesión");
        itemTemaClaro       = new JMenuItem("Claro");
        itemTemaOscuro      = new JMenuItem("Oscuro");

        menuSesion.add(itemCambiarPassword);
        menuSesion.addSeparator();
        menuSesion.add(itemCerrarSesion);
        menuTema.add(itemTemaClaro);
        menuTema.add(itemTemaOscuro);

        menuBar.add(menuSesion);
        menuBar.add(menuTema);
        setJMenuBar(menuBar);

        
        // Panel lateral de navegación
       
        JPanel panelLateral = new JPanel();
        panelLateral.setLayout(new BoxLayout(panelLateral, BoxLayout.Y_AXIS));
        panelLateral.setBackground(new Color(45, 45, 45));
        panelLateral.setPreferredSize(new Dimension(160, 0));
        panelLateral.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel lblMenu = new JLabel("MÓDULOS");
        lblMenu.setForeground(Color.GRAY);
        lblMenu.setFont(new Font("Arial", Font.BOLD, 11));
        lblMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelLateral.add(lblMenu);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 10)));

        btnModClientes  = crearBotonModulo("👤 Clientes");
        btnModCamisetas = crearBotonModulo("👕 Camisetas");
        btnModChandales = crearBotonModulo("🧥 Chándales");
        btnModPedidos   = crearBotonModulo("📦 Pedidos");
        btnModUsuarios  = crearBotonModulo("🔑 Usuarios");

        panelLateral.add(btnModClientes);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 8)));
        panelLateral.add(btnModCamisetas);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 8)));
        panelLateral.add(btnModChandales);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 8)));
        panelLateral.add(btnModPedidos);
        panelLateral.add(Box.createRigidArea(new Dimension(0, 8)));
        panelLateral.add(btnModUsuarios);

        add(panelLateral, BorderLayout.WEST);

        
        // Panel central — tabla
        
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 5));

        lblModuloActivo = new JLabel("Selecciona un módulo");
        lblModuloActivo.setFont(new Font("Arial", Font.BOLD, 16));
        lblModuloActivo.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        panelCentral.add(lblModuloActivo, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel() {
            // Celdas no editables directamente en la tabla
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);
        scrollTabla = new JScrollPane(tabla);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);

       
        // Panel derecho — formulario CRUD adaptativo (máx 8 campos)
        
        panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setPreferredSize(new Dimension(230, 0));
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Operaciones"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(4, 6, 4, 6);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Creamos 8 pares label+campo genéricos; el Controller los rellena
        int maxCampos = 8;
        labelsFormulario = new JLabel[maxCampos];
        camposFormulario = new JTextField[maxCampos];

        for (int i = 0; i < maxCampos; i++) {
            labelsFormulario[i] = new JLabel("");
            camposFormulario[i] = new JTextField();
            panelFormulario.add(labelsFormulario[i], gbc);
            panelFormulario.add(camposFormulario[i], gbc);
        }

        // ComboBox tipo producto (solo Pedidos)
        cmbTipoProducto = new JComboBox<>(new String[]{"CAMISETA", "CHANDAL"});
        cmbTipoProducto.setVisible(false);
        panelFormulario.add(cmbTipoProducto, gbc);

        // Separador
        panelFormulario.add(new JSeparator(), gbc);

        // Botones de operación
        btnNuevo    = new JButton("Nuevo");
        btnGuardar  = new JButton("Guardar");
        btnEliminar = new JButton("Eliminar");

        btnNuevo.setBackground(new Color(30, 144, 255));
        btnNuevo.setForeground(Color.WHITE);
        btnNuevo.setFocusPainted(false);

        btnGuardar.setBackground(new Color(34, 139, 34));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFocusPainted(false);

        btnEliminar.setBackground(new Color(178, 34, 34));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);

        panelFormulario.add(btnNuevo,    gbc);
        panelFormulario.add(btnGuardar,  gbc);
        panelFormulario.add(btnEliminar, gbc);

        add(panelFormulario, BorderLayout.EAST);

        setVisible(true);
    }

    // Crea un botón de módulo con estilo uniforme
    private JButton crearBotonModulo(String texto) {
        JButton btn = new JButton(texto);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(140, 36));
        btn.setBackground(new Color(70, 70, 70));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    
    // Getters que usa el Controller
   
    public JTable            getTabla()              { return tabla; }
    public DefaultTableModel getModeloTabla()        { return modeloTabla; }
    public JLabel            getLblModuloActivo()    { return lblModuloActivo; }

    public JButton getBtnModClientes()   { return btnModClientes; }
    public JButton getBtnModCamisetas()  { return btnModCamisetas; }
    public JButton getBtnModChandales()  { return btnModChandales; }
    public JButton getBtnModPedidos()    { return btnModPedidos; }
    public JButton getBtnModUsuarios()   { return btnModUsuarios; }

    public JMenuItem getItemCambiarPassword() { return itemCambiarPassword; }
    public JMenuItem getItemCerrarSesion()    { return itemCerrarSesion; }
    public JMenuItem getItemTemaClaro()       { return itemTemaClaro; }
    public JMenuItem getItemTemaOscuro()      { return itemTemaOscuro; }

    public JLabel[]    getLabelsFormulario()  { return labelsFormulario; }
    public JTextField[]getCamposFormulario()  { return camposFormulario; }
    public JComboBox<String> getCmbTipoProducto() { return cmbTipoProducto; }

    public JButton getBtnNuevo()    { return btnNuevo; }
    public JButton getBtnGuardar()  { return btnGuardar; }
    public JButton getBtnEliminar() { return btnEliminar; }

    public Usuario getUsuarioActivo() { return usuarioActivo; }

    // Actualiza el título del módulo activo
    public void setTituloModulo(String titulo) {
        lblModuloActivo.setText(titulo);
    }

    // Configura los labels y campos del formulario lateral dinámicamente
    // nombres: array con los nombres de los campos a mostrar
    public void configurarFormulario(String[] nombres) {
        for (int i = 0; i < labelsFormulario.length; i++) {
            if (i < nombres.length) {
                labelsFormulario[i].setText(nombres[i] + ":");
                labelsFormulario[i].setVisible(true);
                camposFormulario[i].setVisible(true);
                camposFormulario[i].setText("");
            } else {
                labelsFormulario[i].setVisible(false);
                camposFormulario[i].setVisible(false);
            }
        }
        panelFormulario.revalidate();
        panelFormulario.repaint();
    }

    // Rellena el formulario con los datos de la fila seleccionada
    public void rellenarFormulario(String[] valores) {
        for (int i = 0; i < camposFormulario.length && i < valores.length; i++) {
            camposFormulario[i].setText(valores[i]);
        }
    }

    // Limpia todos los campos del formulario
    public void limpiarFormulario() {
        for (JTextField campo : camposFormulario) {
            campo.setText("");
        }
    }
}