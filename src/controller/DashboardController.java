package controller;

import dao.*;
import dto.ClienteResumenDTO;
import dto.LineaPedidoDetalleDTO;
import dto.PedidoDetalleDTO;
import model.*;
import view.DashboardView;
import view.LoginView;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;


 // Controlador principal del Dashboard.
 // Gestiona la navegación entre módulos, la carga de datos en la JTable
 // y todas las operaciones CRUD del formulario lateral.
 
public class DashboardController {

    private final DashboardView  vista;
    private final Usuario        usuarioActivo;

    // DAOs
    private final UsuarioDAO   usuarioDAO   = new UsuarioDAOImpl();
    private final CamisetaDAO  camisetaDAO  = new CamisetaDAOImpl();
    private final ChandalDAO   chandalDAO   = new ChandalDAOImpl();
    private final PedidoDAO    pedidoDAO    = new PedidoDAOImpl();

    // Módulo activo: "CLIENTES","CAMISETAS","CHANDALES","PEDIDOS","USUARIOS"
    private String moduloActivo = "";

    public DashboardController(DashboardView vista, Usuario usuarioActivo) {
        this.vista          = vista;
        this.usuarioActivo  = usuarioActivo;
        initEventos();
    }

    
    // Registro de todos los eventos
   

    private void initEventos() {

        //  Botones de módulo 
        vista.getBtnModClientes().addActionListener(e  -> cargarModulo("CLIENTES"));
        vista.getBtnModCamisetas().addActionListener(e -> cargarModulo("CAMISETAS"));
        vista.getBtnModChandales().addActionListener(e -> cargarModulo("CHANDALES"));
        vista.getBtnModPedidos().addActionListener(e   -> cargarModulo("PEDIDOS"));
        vista.getBtnModUsuarios().addActionListener(e  -> cargarModulo("USUARIOS"));

        // Selección de fila en la tabla → rellena formulario 
        vista.getTabla().getSelectionModel().addListSelectionListener(
            (ListSelectionEvent e) -> {
                if (!e.getValueIsAdjusting()) rellenarFormularioDesdeFila();
            }
        );

        //  Botones CRUD 
        vista.getBtnNuevo().addActionListener(e    -> vista.limpiarFormulario());
        vista.getBtnGuardar().addActionListener(e  -> guardar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());

        //  Menú Sesión 
        vista.getItemCerrarSesion().addActionListener(e -> cerrarSesion());
        vista.getItemCambiarPassword().addActionListener(e -> cambiarPassword());

        //  Menú Tema 
        vista.getItemTemaClaro().addActionListener(e  -> aplicarTema(false));
        vista.getItemTemaOscuro().addActionListener(e -> aplicarTema(true));
    }

    
    // Carga de módulo: configura formulario + carga tabla

    private void cargarModulo(String modulo) {
        moduloActivo = modulo;
        vista.limpiarFormulario();
        vista.getCmbTipoProducto().setVisible(false);

        switch (modulo) {
            case "CLIENTES"  -> {
                vista.setTituloModulo("👤 Gestión de Clientes");
                vista.configurarFormulario(new String[]{
                    "Nombre completo", "DNI", "Email", "Teléfono", "Dirección envío"
                });
                cargarTablaClientes();
            }
            case "CAMISETAS" -> {
                vista.setTituloModulo("👕 Gestión de Camisetas");
                vista.configurarFormulario(new String[]{
                    "Equipo", "Temporada", "Talla", "Dorsal/Nombre", "Precio", "Stock"
                });
                cargarTablaCamisetas();
            }
            case "CHANDALES" -> {
                vista.setTituloModulo("🧥 Gestión de Chándales");
                vista.configurarFormulario(new String[]{
                    "Equipo", "Temporada", "Talla", "Tipo (ENTRENAMIENTO/CASUAL)",
                    "Chaqueta (true/false)", "Pantalón (true/false)", "Precio", "Stock"
                });
                cargarTablaChandales();
            }
            case "PEDIDOS"   -> {
                vista.setTituloModulo("📦 Gestión de Pedidos");
                vista.configurarFormulario(new String[]{
                    "ID Cliente", "ID Producto", "Cantidad", "Precio Unidad"
                });
                vista.getCmbTipoProducto().setVisible(true);
                cargarTablaPedidos();
            }
            case "USUARIOS"  -> {
                vista.setTituloModulo("🔑 Gestión de Usuarios");
                vista.configurarFormulario(new String[]{
                    "Username", "Email", "Nombre", "Apellidos", "DNI"
                });
                cargarTablaUsuarios();
            }
        }
    }

    
    // Carga de datos en la JTable por módulo
   
    private void cargarTablaClientes() {
        String[] columnas = {"ID", "Nombre completo", "DNI", "Email", "Teléfono", "Dirección"};
        vista.getModeloTabla().setColumnIdentifiers(columnas);
        vista.getModeloTabla().setRowCount(0);

        List<ClienteResumenDTO> lista = pedidoDAO.listarClientesResumen();
        for (ClienteResumenDTO c : lista) {
            vista.getModeloTabla().addRow(new Object[]{
                c.getId(), c.getNombreCompleto(), c.getDni(),
                c.getEmail(), c.getTelefono(), c.getDireccionEnvio()
            });
        }
    }

    private void cargarTablaCamisetas() {
        String[] columnas = {"ID", "Equipo", "Temporada", "Talla", "Dorsal/Nombre", "Precio", "Stock"};
        vista.getModeloTabla().setColumnIdentifiers(columnas);
        vista.getModeloTabla().setRowCount(0);

        for (Camiseta c : camisetaDAO.listarTodas()) {
            vista.getModeloTabla().addRow(new Object[]{
                c.getId(), c.getEquipo(), c.getTemporada(), c.getTalla(),
                c.getDorsalNombre(), c.getPrecio(), c.getStockDisponible()
            });
        }
    }

    private void cargarTablaChandales() {
        String[] columnas = {"ID", "Equipo", "Temporada", "Talla", "Tipo", "Chaqueta", "Pantalón", "Precio", "Stock"};
        vista.getModeloTabla().setColumnIdentifiers(columnas);
        vista.getModeloTabla().setRowCount(0);

        for (Chandal ch : chandalDAO.listarTodos()) {
            vista.getModeloTabla().addRow(new Object[]{
                ch.getId(), ch.getEquipo(), ch.getTemporada(), ch.getTalla(),
                ch.getTipo(), ch.isIncluyeChaqueta(), ch.isIncluyePantalon(),
                ch.getPrecio(), ch.getStockDisponible()
            });
        }
    }

    private void cargarTablaPedidos() {
        String[] columnas = {"ID Pedido", "Cliente", "DNI", "Fecha", "Total €"};
        vista.getModeloTabla().setColumnIdentifiers(columnas);
        vista.getModeloTabla().setRowCount(0);

        for (PedidoDetalleDTO p : pedidoDAO.listarConDetalle()) {
            vista.getModeloTabla().addRow(new Object[]{
                p.getIdPedido(), p.getNombreCliente(), p.getDniCliente(),
                p.getFechaCompra(), p.getPrecioTotal()
            });
        }
    }

    private void cargarTablaUsuarios() {
        String[] columnas = {"ID", "Username", "Email", "Nombre", "Apellidos", "DNI", "Rol"};
        vista.getModeloTabla().setColumnIdentifiers(columnas);
        vista.getModeloTabla().setRowCount(0);

        for (Usuario u : usuarioDAO.listarTodos()) {
            vista.getModeloTabla().addRow(new Object[]{
                u.getId(), u.getUsername(), u.getEmail(),
                u.getNombre(), u.getApellidos(), u.getDni(), u.getRol()
            });
        }
    }

    
    // Rellena el formulario al seleccionar una fila en la tabla

    private void rellenarFormularioDesdeFila() {
        int fila = vista.getTabla().getSelectedRow();
        if (fila < 0) return;

        JTextField[] campos = vista.getCamposFormulario();

        switch (moduloActivo) {
            case "CLIENTES"  -> {
                campos[0].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 1))); // nombre
                campos[1].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 2))); // dni
                campos[2].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 3))); // email
                campos[3].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 4))); // telefono
                campos[4].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 5))); // direccion
            }
            case "CAMISETAS" -> {
                campos[0].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 1)));
                campos[1].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 2)));
                campos[2].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 3)));
                campos[3].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 4)));
                campos[4].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 5)));
                campos[5].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 6)));
            }
            case "CHANDALES" -> {
                campos[0].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 1)));
                campos[1].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 2)));
                campos[2].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 3)));
                campos[3].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 4)));
                campos[4].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 5)));
                campos[5].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 6)));
                campos[6].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 7)));
                campos[7].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 8)));
            }
            case "USUARIOS"  -> {
                campos[0].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 1)));
                campos[1].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 2)));
                campos[2].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 3)));
                campos[3].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 4)));
                campos[4].setText(String.valueOf(vista.getModeloTabla().getValueAt(fila, 5)));
            }
        }
    }

    
    // Guardar: INSERT si no hay fila seleccionada, UPDATE si la hay

    private void guardar() {
        JTextField[] c = vista.getCamposFormulario();
        int fila = vista.getTabla().getSelectedRow();
        boolean esNuevo = (fila < 0);

        try {
            switch (moduloActivo) {
                case "CAMISETAS" -> guardarCamiseta(c, fila, esNuevo);
                case "CHANDALES" -> guardarChandal(c, fila, esNuevo);
                case "PEDIDOS"   -> guardarPedido(c);
                case "USUARIOS"  -> guardarUsuario(c, fila, esNuevo);
                case "CLIENTES"  -> JOptionPane.showMessageDialog(vista,
                    "Para modificar un cliente usa el módulo Usuarios.", "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista,
                "Precio, stock o cantidad deben ser números válidos.", "Error de formato",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarCamiseta(JTextField[] c, int fila, boolean esNuevo) {
        Camiseta cam = new Camiseta(
            esNuevo ? 0 : (int) vista.getModeloTabla().getValueAt(fila, 0),
            c[0].getText().trim(),
            c[1].getText().trim(),
            c[2].getText().trim(),
            c[3].getText().trim().isEmpty() ? null : c[3].getText().trim(),
            Double.parseDouble(c[4].getText().trim()),
            Integer.parseInt(c[5].getText().trim())
        );

        boolean ok = esNuevo ? camisetaDAO.insertar(cam) : camisetaDAO.actualizar(cam);
        feedback(ok, "CAMISETAS");
    }

    private void guardarChandal(JTextField[] c, int fila, boolean esNuevo) {
        Chandal ch = new Chandal(
            esNuevo ? 0 : (int) vista.getModeloTabla().getValueAt(fila, 0),
            c[0].getText().trim(),
            c[1].getText().trim(),
            c[2].getText().trim(),
            c[3].getText().trim().toUpperCase(),
            Boolean.parseBoolean(c[4].getText().trim()),
            Boolean.parseBoolean(c[5].getText().trim()),
            Double.parseDouble(c[6].getText().trim()),
            Integer.parseInt(c[7].getText().trim())
        );

        boolean ok = esNuevo ? chandalDAO.insertar(ch) : chandalDAO.actualizar(ch);
        feedback(ok, "CHANDALES");
    }

    private void guardarPedido(JTextField[] c) {
        // Un pedido nuevo crea una línea con un solo producto
        // Para pedidos con múltiples líneas se usaría un diálogo dedicado
        try {
            int    idCliente    = Integer.parseInt(c[0].getText().trim());
            int    idProducto   = Integer.parseInt(c[1].getText().trim());
            int    cantidad     = Integer.parseInt(c[2].getText().trim());
            double precioUnidad = Double.parseDouble(c[3].getText().trim());
            String tipo         = (String) vista.getCmbTipoProducto().getSelectedItem();

            Pedido pedido = new Pedido(0, idCliente, LocalDateTime.now(), 0);
            LineaPedido linea = new LineaPedido(0, tipo, idProducto, cantidad, precioUnidad);

            boolean ok = pedidoDAO.insertarPedidoCompleto(pedido, List.of(linea));
            feedback(ok, "PEDIDOS");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(vista,
                "ID Cliente, ID Producto y Cantidad deben ser números enteros.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarUsuario(JTextField[] c, int fila, boolean esNuevo) {
        if (esNuevo) {
            JOptionPane.showMessageDialog(vista,
                "Para crear usuarios usa la ventana de Registro.", "Info",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = (int) vista.getModeloTabla().getValueAt(fila, 0);
        Usuario u = new Usuario(id, c[0].getText().trim(), "",
            c[1].getText().trim(), c[2].getText().trim(),
            c[3].getText().trim(), c[4].getText().trim(), "");
        boolean ok = usuarioDAO.actualizar(u);
        feedback(ok, "USUARIOS");
    }

    
    // Eliminar la fila seleccionada
    

    private void eliminar() {
        int fila = vista.getTabla().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista,
                "Selecciona una fila para eliminar.", "Aviso",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(vista,
            "¿Seguro que quieres eliminar este registro?", "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        int id = (int) vista.getModeloTabla().getValueAt(fila, 0);
        boolean ok = switch (moduloActivo) {
            case "CAMISETAS" -> camisetaDAO.eliminar(id);
            case "CHANDALES" -> chandalDAO.eliminar(id);
            case "PEDIDOS"   -> pedidoDAO.eliminar(id);
            case "USUARIOS"  -> usuarioDAO.eliminar(id);
            default          -> false;
        };

        feedback(ok, moduloActivo);
    }

    
    // Feedback visual + recarga de tabla
   

    private void feedback(boolean ok, String modulo) {
        if (ok) {
            JOptionPane.showMessageDialog(vista,
                "Operación realizada correctamente.", "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
            vista.limpiarFormulario();
            cargarModulo(modulo);
        } else {
            JOptionPane.showMessageDialog(vista,
                "Error al realizar la operación.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }


    // Menú: cerrar sesión, cambiar contraseña, tema

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(vista,
            "¿Cerrar sesión?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            vista.dispose();
            new LoginView();
        }
    }

    private void cambiarPassword() {
        JPasswordField pfActual  = new JPasswordField();
        JPasswordField pfNueva   = new JPasswordField();
        JPasswordField pfRepetir = new JPasswordField();

        Object[] campos = {
            "Contraseña actual:",  pfActual,
            "Nueva contraseña:",   pfNueva,
            "Repetir contraseña:", pfRepetir
        };

        int opcion = JOptionPane.showConfirmDialog(vista, campos,
            "Cambiar contraseña", JOptionPane.OK_CANCEL_OPTION);

        if (opcion != JOptionPane.OK_OPTION) return;

        String actual  = new String(pfActual.getPassword());
        String nueva   = new String(pfNueva.getPassword());
        String repetir = new String(pfRepetir.getPassword());

        if (!nueva.equals(repetir)) {
            JOptionPane.showMessageDialog(vista,
                "Las contraseñas nuevas no coinciden.", "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Verificamos que la actual es correcta
        Usuario verificado = usuarioDAO.login(usuarioActivo.getUsername(), actual);
        if (verificado == null) {
            JOptionPane.showMessageDialog(vista,
                "La contraseña actual es incorrecta.", "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        usuarioActivo.setPassword(nueva);
        boolean ok = usuarioDAO.actualizar(usuarioActivo);
        // Reutilizamos actualizar; para la password añadiríamos un método específico
        JOptionPane.showMessageDialog(vista,
            ok ? "Contraseña actualizada." : "Error al actualizar.",
            ok ? "Éxito" : "Error",
            ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void aplicarTema(boolean oscuro) {
        try {
            String laf = oscuro
                ? "javax.swing.plaf.nimbus.NimbusLookAndFeel"
                : UIManager.getSystemLookAndFeelClassName();
            UIManager.setLookAndFeel(laf);
            SwingUtilities.updateComponentTreeUI(vista);
        } catch (Exception ex) {
            System.err.println("Error al aplicar tema: " + ex.getMessage());
        }
    }
}