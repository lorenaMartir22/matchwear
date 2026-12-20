package view;

import controller.DashboardController;
import model.Usuario;
import view.ui.Boton;
import view.ui.Campos;
import view.ui.Iconos;
import view.ui.Paneles;
import view.ui.Paneles.Estilo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/*
 * Ventana principal de Matchwear.
 * Estructura:
 *   - JMenuBar:       sesión y tema (claro / oscuro)
 *   - Barra lateral:  marca, módulos y usuario conectado
 *   - Centro:         título del módulo, nº de registros y tabla
 *   - Derecha:        ficha con el formulario CRUD adaptativo
 */
public class DashboardView extends JFrame {

    private final Usuario usuarioActivo;

    // Componentes principales
    private JMenuBar          menuBar;
    private JMenuItem         itemCambiarPassword;
    private JMenuItem         itemCerrarSesion;
    private JMenuItem         itemTemaClaro;
    private JMenuItem         itemTemaOscuro;

    // Barra lateral de navegación
    private Boton btnModClientes;
    private Boton btnModCamisetas;
    private Boton btnModChandales;
    private Boton btnModPedidos;
    private Boton btnModUsuarios;

    // Tabla central
    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JScrollPane       scrollTabla;
    private JLabel            lblContador;
    private Paneles.Marcador  marcador;

    // Panel derecho: formulario CRUD adaptativo
    private JPanel      panelFormulario;
    private JLabel[]    labelsFormulario;
    private JTextField[]camposFormulario;
    private JLabel      lblTipoProducto;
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
        setTitle("Matchwear: " + usuarioActivo.getNombre());
        setIconImage(Iconos.imagenLogo(64));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 740);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        JPanel raiz = new Paneles.Panel(new BorderLayout(), Paneles.Fondo.FONDO);
        setContentPane(raiz);

        crearMenu();
        raiz.add(crearBarraLateral(), BorderLayout.WEST);
        raiz.add(crearCentro(), BorderLayout.CENTER);
        raiz.add(crearFicha(), BorderLayout.EAST);

        instalarAtajos();
        setVisible(true);
        // El foco empieza en la tabla, no en el primer botón de la barra lateral
        tabla.requestFocusInWindow();
    }

    // Atajos: Ctrl+N nuevo, Ctrl+S guardar y Supr eliminar (solo con el foco en la tabla,
    // para no borrar un registro al pulsar Supr mientras se escribe en un campo)
    private void instalarAtajos() {
        int ctrl = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        InputMap teclas = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap acciones = getRootPane().getActionMap();
        teclas.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_N, ctrl), "nuevo");
        teclas.put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_S, ctrl), "guardar");
        acciones.put("nuevo",   accion(btnNuevo));
        acciones.put("guardar", accion(btnGuardar));

        tabla.getInputMap(JComponent.WHEN_FOCUSED)
            .put(KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_DELETE, 0), "eliminar");
        tabla.getActionMap().put("eliminar", accion(btnEliminar));
    }

    private static Action accion(JButton boton) {
        return new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { boton.doClick(); }
        };
    }

    // ---------------------------------------------------------------
    // Menú superior
    // ---------------------------------------------------------------
    private void crearMenu() {
        // Barra de menú plana con el color de superficie del tema
        menuBar = new JMenuBar() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(view.ui.Tema.c().superficie());
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(view.ui.Tema.c().borde());
                g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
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
    }

    // ---------------------------------------------------------------
    // Barra lateral: marca, módulos y usuario
    // ---------------------------------------------------------------
    private JPanel crearBarraLateral() {
        JPanel lateral = new Paneles.Panel(new BorderLayout(), Paneles.Fondo.LATERAL)
            .conCesped(Paneles.Lineas.AREA_ABAJO);   // el usuario conectado, dentro del área
        lateral.setPreferredSize(new Dimension(232, 0));
        lateral.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JLabel marca = Iconos.marca(32, 22, Color.WHITE);
        marca.setBorder(BorderFactory.createEmptyBorder(0, 8, 26, 0));
        lateral.add(marca, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));

        btnModClientes  = crearBotonModulo("Clientes",  Iconos.Tipo.CLIENTES);
        btnModCamisetas = crearBotonModulo("Camisetas", Iconos.Tipo.CAMISETA);
        btnModChandales = crearBotonModulo("Chándales", Iconos.Tipo.CHANDAL);
        btnModPedidos   = crearBotonModulo("Pedidos",   Iconos.Tipo.PEDIDOS);
        btnModUsuarios  = crearBotonModulo("Usuarios",  Iconos.Tipo.USUARIOS);

        for (Boton b : new Boton[]{btnModClientes, btnModCamisetas, btnModChandales, btnModPedidos, btnModUsuarios}) {
            nav.add(b);
            nav.add(Box.createRigidArea(new Dimension(0, 4)));
            // Marca como activo el módulo pulsado
            b.addActionListener(e -> marcarModulo(b));
        }
        lateral.add(nav, BorderLayout.CENTER);

        // Usuario conectado
        JPanel usuario = new JPanel(new GridLayout(0, 1, 0, 2));
        usuario.setOpaque(false);
        usuario.setBorder(BorderFactory.createEmptyBorder(14, 12, 6, 0));
        usuario.add(new Paneles.Texto(usuarioActivo.getNombre(), Estilo.LATERAL));
        String rol = usuarioActivo.getRol() != null ? usuarioActivo.getRol().toString().toLowerCase() : "";
        usuario.add(new Paneles.Texto(rol.isEmpty() ? " " : Character.toUpperCase(rol.charAt(0)) + rol.substring(1),
            Estilo.LATERAL_SUAVE));
        lateral.add(usuario, BorderLayout.SOUTH);

        return lateral;
    }

    // Crea un botón de módulo con icono y estado activo
    private Boton crearBotonModulo(String texto, Iconos.Tipo tipo) {
        Boton btn = new Boton(texto, Iconos.de(tipo), Boton.Variante.NAV);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return btn;
    }

    private void marcarModulo(Boton activo) {
        for (Boton b : new Boton[]{btnModClientes, btnModCamisetas, btnModChandales, btnModPedidos, btnModUsuarios}) {
            b.setActivo(b == activo);
        }
    }

    // ---------------------------------------------------------------
    // Centro: título, contador y tabla
    // ---------------------------------------------------------------
    private JPanel crearCentro() {
        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 14));

        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(0, 1, 0, 2));
        titulos.setOpaque(false);
        lblModuloActivo = new Paneles.Texto("Vestuario", Estilo.TITULO);
        lblContador = new Paneles.Texto("Elige un módulo en la barra lateral.", Estilo.SUAVE);
        titulos.add(lblModuloActivo);
        titulos.add(lblContador);
        cabecera.add(titulos, BorderLayout.CENTER);
        marcador = new Paneles.Marcador();
        marcador.setVisible(false);
        JPanel caja = new JPanel(new GridBagLayout());
        caja.setOpaque(false);
        caja.add(marcador);
        cabecera.add(caja, BorderLayout.EAST);
        centro.add(cabecera, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel() {
            // Celdas no editables directamente en la tabla
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modeloTabla) {
            @Override public Color getBackground() { return view.ui.Tema.c().superficie(); }

            // La cabecera no ocupa sitio hasta que hay columnas
            @Override
            protected javax.swing.table.JTableHeader createDefaultTableHeader() {
                return new javax.swing.table.JTableHeader(columnModel) {
                    @Override
                    public Dimension getPreferredSize() {
                        Dimension d = super.getPreferredSize();
                        if (getColumnModel().getColumnCount() == 0) d.height = 0;
                        return d;
                    }
                };
            }

            // Sin módulo elegido: círculo central del campo y una indicación
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getColumnCount() > 0) return;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), r = Math.min(w, h) / 5;
                g2.setColor(view.ui.Tema.c().borde());
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(0, h / 2, w, h / 2);
                g2.drawOval(w / 2 - r, h / 2 - r, 2 * r, 2 * r);
                g2.setColor(view.ui.Tema.c().fondo());
                g2.fillRoundRect(w / 2 - 150, h / 2 - 22, 300, 44, 22, 22);
                g2.setFont(view.ui.Tema.displayMedio(18));
                g2.setColor(view.ui.Tema.c().textoSuave());
                String txt = "Elige un módulo para empezar";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, h / 2 - fm.getHeight() / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Paneles.estilizarTabla(tabla);

        // El contador se actualiza solo cuando el Controller carga datos
        modeloTabla.addTableModelListener(e -> {
            actualizarContador();
            SwingUtilities.invokeLater(this::ajustarColumnas);
        });

        scrollTabla = Paneles.scroll(tabla);
        centro.add(Paneles.envolverTabla(scrollTabla), BorderLayout.CENTER);
        return centro;
    }

    // Ajusta el ancho de cada columna a su contenido; la última ocupa el espacio sobrante
    private void ajustarColumnas() {
        var columnas = tabla.getColumnModel();
        int total = columnas.getColumnCount();
        if (total == 0) return;
        for (int c = 0; c < total; c++) {
            var cabecera = tabla.getTableHeader().getDefaultRenderer()
                .getTableCellRendererComponent(tabla, columnas.getColumn(c).getHeaderValue(), false, false, -1, c);
            int ancho = cabecera.getPreferredSize().width;
            for (int f = 0; f < Math.min(tabla.getRowCount(), 200); f++) {
                Component celda = tabla.prepareRenderer(tabla.getCellRenderer(f, c), f, c);
                ancho = Math.max(ancho, celda.getPreferredSize().width);
            }
            columnas.getColumn(c).setPreferredWidth(Math.min(ancho + 8, 320));
        }
    }

    private void actualizarContador() {
        if (modeloTabla.getColumnCount() == 0) return;
        int n = modeloTabla.getRowCount();
        marcador.setValor(n, n == 1 ? "registro" : "registros");
        marcador.setVisible(true);
        lblContador.setText(n == 0
            ? "Todavía no hay registros. Usa la ficha para añadir el primero."
            : "Elige una fila para verla en la ficha.");
    }

    // ---------------------------------------------------------------
    // Derecha: ficha con el formulario CRUD (máx. 8 campos)
    // ---------------------------------------------------------------
    private JComponent crearFicha() {
        Paneles.Tarjeta ficha = new Paneles.Tarjeta(new BorderLayout(0, 14));
        ficha.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Cabecera: título a la izquierda y acciones compactas (solo icono) a la derecha
        btnNuevo    = new Boton("Nuevo (Ctrl+N)", Iconos.de(Iconos.Tipo.NUEVO), Boton.Variante.ICONO);
        btnGuardar  = new Boton("Guardar (Ctrl+S)", Iconos.de(Iconos.Tipo.GUARDAR), Boton.Variante.ICONO_PRIMARIO);
        btnEliminar = new Boton("Eliminar (Supr)", Iconos.de(Iconos.Tipo.ELIMINAR), Boton.Variante.ICONO_PELIGRO);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);
        acciones.add(btnNuevo);
        acciones.add(btnGuardar);
        acciones.add(btnEliminar);

        JPanel filaTitulo = new JPanel(new BorderLayout(8, 0));
        filaTitulo.setOpaque(false);
        filaTitulo.add(new Paneles.Texto("Ficha", Estilo.SUBTITULO), BorderLayout.CENTER);
        filaTitulo.add(acciones, BorderLayout.EAST);

        JPanel cabecera = new JPanel(new BorderLayout(0, 6));
        cabecera.setOpaque(false);
        cabecera.add(filaTitulo, BorderLayout.NORTH);
        cabecera.add(new Paneles.Texto("Elige una fila para editarla.", Estilo.SUAVE), BorderLayout.SOUTH);
        ficha.add(cabecera, BorderLayout.NORTH);

        panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // Creamos 8 pares etiqueta + campo genéricos; el Controller los rellena
        int maxCampos = 8;
        labelsFormulario = new JLabel[maxCampos];
        camposFormulario = new JTextField[maxCampos];

        for (int i = 0; i < maxCampos; i++) {
            labelsFormulario[i] = new Paneles.Texto("", Estilo.ETIQUETA);
            camposFormulario[i] = new Campos.Texto(null);
            labelsFormulario[i].setVisible(false);
            camposFormulario[i].setVisible(false);
            gbc.insets = new Insets(0, 0, 5, 0);
            panelFormulario.add(labelsFormulario[i], gbc);
            gbc.insets = new Insets(0, 0, 12, 0);
            panelFormulario.add(camposFormulario[i], gbc);
        }

        // Desplegable de tipo de producto (solo Pedidos)
        lblTipoProducto = new Paneles.Texto("Tipo de producto", Estilo.ETIQUETA);
        cmbTipoProducto = Campos.desplegable(new String[]{"CAMISETA", "CHANDAL"}) ;
        lblTipoProducto.setVisible(false);
        cmbTipoProducto.setVisible(false);
        gbc.insets = new Insets(0, 0, 5, 0);
        panelFormulario.add(lblTipoProducto, gbc);
        gbc.insets = new Insets(0, 0, 12, 0);
        panelFormulario.add(cmbTipoProducto, gbc);

        // El label acompaña al desplegable cuando el Controller lo muestra u oculta
        cmbTipoProducto.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e)  { lblTipoProducto.setVisible(true); }
            @Override public void componentHidden(java.awt.event.ComponentEvent e) { lblTipoProducto.setVisible(false); }
        });

        gbc.weighty = 1;
        panelFormulario.add(Box.createVerticalGlue(), gbc);

        JScrollPane scrollForm = Paneles.scroll(panelFormulario);
        scrollForm.setOpaque(false);
        ficha.add(scrollForm, BorderLayout.CENTER);


        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setOpaque(false);
        envoltorio.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 24));
        envoltorio.setPreferredSize(new Dimension(340, 0));
        envoltorio.add(ficha, BorderLayout.CENTER);
        return envoltorio;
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
                labelsFormulario[i].setText(nombres[i]);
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
