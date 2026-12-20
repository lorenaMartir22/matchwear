package view.ui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

/*
 * Identidad visual de Matchwear.
 * Guarda la paleta activa (clara u oscura) y la tipografía.
 * Los componentes de este paquete leen los colores en el momento de pintar,
 * así que cambiar de tema solo requiere repintar la ventana.
 *
 * Colores con sentido futbolero:
 *   verde césped  → acción principal
 *   noche de estadio → barra lateral
 *   tarjeta amarilla → avisos
 *   tarjeta roja  → borrar
 */
public final class Tema {

    // Paleta de colores de un tema
    public record Paleta(
        Color fondo, Color superficie, Color superficieAlt, Color borde,
        Color texto, Color textoSuave,
        Color primario, Color primarioHover, Color sobrePrimario,
        Color lateral, Color lateralTexto, Color lateralHover,
        Color amarillo, Color rojo, Color sobreRojo, Color seleccion
    ) {}

    public static final Paleta CLARO = new Paleta(
        hex("#F3F6F2"), hex("#FFFFFF"), hex("#F1F5F0"), hex("#D9E1D6"),
        hex("#13211A"), hex("#55655B"),
        hex("#1B7F4B"), hex("#156A3E"), hex("#FFFFFF"),
        hex("#0F241A"), hex("#C5D6CB"), hex("#1A3627"),
        hex("#F2C230"), hex("#C2343C"), hex("#FFFFFF"), hex("#D6EEDD")
    );

    public static final Paleta OSCURO = new Paleta(
        hex("#0D1611"), hex("#142019"), hex("#18261E"), hex("#27382D"),
        hex("#E6EEE8"), hex("#9EB2A5"),
        hex("#2FA866"), hex("#3DBD77"), hex("#05130B"),
        hex("#08100C"), hex("#A8BDB0"), hex("#13241A"),
        hex("#F2C230"), hex("#E0555C"), hex("#160406"), hex("#1E3D2B")
    );

    private static Paleta actual = CLARO;
    private static boolean oscuro = false;
    private static String familia;
    private static Font oswaldBold;
    private static Font oswaldMedio;
    private static boolean fuentesCargadas;

    private Tema() {}

    public static Paleta c()          { return actual; }
    public static boolean esOscuro()  { return oscuro; }

    /** Instala el tema al arrancar la aplicación. */
    public static void instalar() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("No se pudo cargar el aspecto base: " + e.getMessage());
        }
        aplicarDefaults();
    }

    /** Cambia entre tema claro y oscuro y refresca todas las ventanas abiertas. */
    public static void setOscuro(boolean valor) {
        oscuro = valor;
        actual = valor ? OSCURO : CLARO;
        aplicarDefaults();
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
            w.repaint();
        }
    }

    /** Fuente de la interfaz: Segoe UI en Windows, la mejor disponible en otros sistemas. */
    public static Font fuente(int estilo, float tamano) {
        if (familia == null) {
            List<String> disponibles = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            familia = "SansSerif";
            for (String f : new String[]{"Segoe UI", "Inter", "Helvetica Neue", "Noto Sans", "DejaVu Sans"}) {
                if (disponibles.contains(f)) { familia = f; break; }
            }
        }
        return new Font(familia, estilo, Math.round(tamano));
    }

    /**
     * Fuente de marcador (Oswald, condensada) para la marca y los títulos.
     * Va incluida en view/ui/fuentes con su licencia OFL; si no se encuentra,
     * usa la fuente de la interfaz en negrita.
     */
    public static Font display(float tamano) {
        cargarFuentes();
        return oswaldBold != null ? oswaldBold.deriveFont(tamano) : fuente(Font.BOLD, tamano);
    }

    public static Font displayMedio(float tamano) {
        cargarFuentes();
        return oswaldMedio != null ? oswaldMedio.deriveFont(tamano) : fuente(Font.BOLD, tamano);
    }

    private static void cargarFuentes() {
        if (fuentesCargadas) return;
        fuentesCargadas = true;
        oswaldBold  = cargarFuente("Oswald-Bold.ttf");
        oswaldMedio = cargarFuente("Oswald-Medium.ttf");
    }

    private static Font cargarFuente(String archivo) {
        // 1) Desde el classpath (bin/view/ui/fuentes)  2) Desde la carpeta src al ejecutar desde el IDE
        try (InputStream in = Tema.class.getResourceAsStream("fuentes/" + archivo)) {
            if (in != null) return registrar(Font.createFont(Font.TRUETYPE_FONT, in));
        } catch (Exception ignorada) { /* probamos la ruta de archivo */ }
        for (String ruta : new String[]{"src/view/ui/fuentes/", "view/ui/fuentes/"}) {
            File f = new File(ruta + archivo);
            if (f.exists()) {
                try {
                    return registrar(Font.createFont(Font.TRUETYPE_FONT, f));
                } catch (Exception ignorada) { /* siguiente ruta */ }
            }
        }
        System.err.println("Fuente no encontrada: " + archivo + " (se usará la del sistema)");
        return null;
    }

    private static Font registrar(Font f) {
        GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
        return f;
    }

    public static Color hex(String h) {
        return Color.decode(h);
    }

    public static Color mezcla(Color a, Color b, float t) {
        return new Color(
            Math.round(a.getRed()   + (b.getRed()   - a.getRed())   * t),
            Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            Math.round(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t));
    }

    // Colores por defecto para componentes estándar (menús, diálogos, combos)
    private static void aplicarDefaults() {
        Paleta p = actual;
        FontUIResource base = new FontUIResource(fuente(Font.PLAIN, 14));
        for (String k : new String[]{"Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "Menu.font", "MenuItem.font", "MenuBar.font", "OptionPane.messageFont",
                "OptionPane.buttonFont", "Table.font", "TableHeader.font", "List.font", "ToolTip.font"}) {
            UIManager.put(k, base);
        }
        put("Panel.background", p.fondo());
        put("OptionPane.background", p.superficie());
        put("OptionPane.messageForeground", p.texto());
        put("Label.foreground", p.texto());
        put("Button.background", p.superficieAlt());
        put("Button.foreground", p.texto());
        put("TextField.background", p.superficie());
        put("TextField.foreground", p.texto());
        put("TextField.caretForeground", p.texto());
        put("PasswordField.background", p.superficie());
        put("PasswordField.foreground", p.texto());
        put("ComboBox.background", p.superficie());
        put("ComboBox.foreground", p.texto());
        put("ComboBox.selectionBackground", p.seleccion());
        put("ComboBox.selectionForeground", p.texto());
        put("ComboBox.buttonBackground", p.superficie());
        put("ComboBox.buttonDarkShadow", p.textoSuave());
        put("List.background", p.superficie());
        put("List.foreground", p.texto());
        put("MenuBar.background", p.superficie());
        put("Menu.background", p.superficie());
        put("Menu.foreground", p.texto());
        put("Menu.selectionBackground", p.seleccion());
        put("Menu.selectionForeground", p.texto());
        put("MenuItem.background", p.superficie());
        put("MenuItem.foreground", p.texto());
        put("MenuItem.selectionBackground", p.seleccion());
        put("MenuItem.selectionForeground", p.texto());
        put("PopupMenu.background", p.superficie());
        put("Separator.foreground", p.borde());
        put("ToolTip.background", p.lateral());
        put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        put("ScrollPane.background", p.superficie());
        put("Viewport.background", p.superficie());
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, p.borde()));
        UIManager.put("MenuBar.gradient", null);   // barra de menú plana, sin el degradado de Metal
        UIManager.put("MenuItem.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
        UIManager.put("Menu.border", BorderFactory.createEmptyBorder(4, 8, 4, 8));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(p.borde()));
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
    }

    private static void put(String clave, Color color) {
        UIManager.put(clave, new ColorUIResource(color));
    }
}
