package view.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/*
 * Paneles, textos, tabla y barras de desplazamiento con el estilo de Dorsal.
 * Todos leen los colores del tema al pintarse.
 */
public final class Paneles {

    private Paneles() {}

    public enum Fondo { FONDO, SUPERFICIE, LATERAL }

    /** Panel con el color de fondo de un rol del tema. */
    public static class Panel extends JPanel {
        private final Fondo fondo;

        public Panel(LayoutManager layout, Fondo fondo) {
            super(layout);
            this.fondo = fondo;
        }

        @Override
        public Color getBackground() {
            if (fondo == null) return super.getBackground();
            Tema.Paleta p = Tema.c();
            return switch (fondo) {
                case FONDO -> p.fondo();
                case SUPERFICIE -> p.superficie();
                case LATERAL -> p.lateral();
            };
        }
    }

    /** Tarjeta: superficie con esquinas redondeadas y borde suave. */
    public static class Tarjeta extends JPanel {
        public Tarjeta(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(Tema.c().superficie());
            g2.fill(forma);
            g2.setColor(Tema.c().borde());
            g2.draw(forma);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public enum Estilo { TITULO, SUBTITULO, TEXTO, SUAVE, ETIQUETA, ERROR, EXITO, LATERAL, LATERAL_SUAVE }

    /** Texto con un estilo del tema. */
    public static class Texto extends JLabel {
        private final Estilo estilo;

        public Texto(String texto, Estilo estilo) {
            super(texto);
            this.estilo = estilo;
            setFont(switch (estilo) {
                case TITULO -> Tema.fuente(Font.BOLD, 26);
                case SUBTITULO -> Tema.fuente(Font.BOLD, 18);
                case ETIQUETA -> Tema.fuente(Font.BOLD, 13);
                case SUAVE, ERROR, EXITO, LATERAL_SUAVE -> Tema.fuente(Font.PLAIN, 13);
                default -> Tema.fuente(Font.PLAIN, 14);
            });
        }

        @Override
        public Color getForeground() {
            if (estilo == null) return super.getForeground();
            Tema.Paleta p = Tema.c();
            return switch (estilo) {
                case TITULO, SUBTITULO, TEXTO, ETIQUETA -> p.texto();
                case SUAVE -> p.textoSuave();
                case ERROR -> p.rojo();
                case EXITO -> p.primario();
                case LATERAL -> Color.WHITE;
                case LATERAL_SUAVE -> p.lateralTexto();
            };
        }
    }

    /** Aplica el estilo de Dorsal a una tabla: filas altas, rayado suave y cabecera limpia. */
    public static void estilizarTabla(JTable tabla) {
        tabla.setRowHeight(36);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setFont(Tema.fuente(Font.PLAIN, 14));

        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, sel, false, fila, col);
                Tema.Paleta p = Tema.c();
                setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
                setForeground(p.texto());
                if (sel) setBackground(p.seleccion());
                else setBackground(fila % 2 == 0 ? p.superficie() : p.superficieAlt());
                // Números alineados a la derecha
                setHorizontalAlignment(valor instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
        });

        JTableHeader cabecera = tabla.getTableHeader();
        cabecera.setReorderingAllowed(false);
        cabecera.setPreferredSize(new Dimension(0, 40));
        cabecera.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel,
                                                           boolean foco, int fila, int col) {
                super.getTableCellRendererComponent(t, valor, false, false, fila, col);
                Tema.Paleta p = Tema.c();
                setFont(Tema.fuente(Font.BOLD, 13));
                setForeground(p.textoSuave());
                setBackground(p.superficie());
                setOpaque(true);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, p.borde()),
                    BorderFactory.createEmptyBorder(0, 14, 0, 14)));
                return this;
            }
        });
    }

    /** Panel de desplazamiento sin bordes antiguos y con barras finas. */
    public static JScrollPane scroll(Component vista) {
        JScrollPane sp = new JScrollPane(vista) {
            @Override public Color getBackground() { return Tema.c().superficie(); }
        };
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        sp.getVerticalScrollBar().setUI(new BarraFina());
        sp.getHorizontalScrollBar().setUI(new BarraFina());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        return sp;
    }

    /** Barra de desplazamiento fina y redondeada, sin flechas. */
    public static class BarraFina extends BasicScrollBarUI {
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(Tema.c().superficie());
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? Tema.c().textoSuave() : Tema.c().borde());
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
            g2.dispose();
        }

        @Override protected JButton createDecreaseButton(int o) { return sinBoton(); }
        @Override protected JButton createIncreaseButton(int o) { return sinBoton(); }

        private JButton sinBoton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }
    }

    /** Contenedor redondeado para la tabla. */
    public static JPanel envolverTabla(JScrollPane scroll) {
        Tarjeta t = new Tarjeta(new BorderLayout());
        t.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        t.add(scroll, BorderLayout.CENTER);
        return t;
    }
}
