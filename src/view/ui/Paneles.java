package view.ui;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/*
 * Paneles, textos, tabla y barras de desplazamiento con el estilo de Matchwear.
 * Todos leen los colores del tema al pintarse.
 */
public final class Paneles {

    private Paneles() {}

    public enum Fondo { FONDO, SUPERFICIE, LATERAL }

    /** Panel con el color de fondo de un rol del tema. */
    public static class Panel extends JPanel {
        private final Fondo fondo;
        private Lineas cesped;

        public Panel(LayoutManager layout, Fondo fondo) {
            super(layout);
            this.fondo = fondo;
        }

        /** Pinta el fondo como césped segado, con las líneas indicadas. */
        public Panel conCesped(Lineas lineas) {
            this.cesped = lineas;
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (cesped != null) pintarCesped((Graphics2D) g, getWidth(), getHeight(), cesped);
            else super.paintComponent(g);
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

    // ---------------------------------------------------------------
    // El campo de fútbol: césped segado y líneas de cal
    // ---------------------------------------------------------------

    public enum Lineas { NINGUNA, CAMPO_COMPLETO, AREA_ABAJO }

    /** Pinta franjas de césped segado y, opcionalmente, las líneas del campo. */
    public static void pintarCesped(Graphics2D g, int w, int h, Lineas lineas) {
        g = (Graphics2D) g.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color base = Tema.c().lateral();
        Color franja = Tema.mezcla(base, Tema.c().primario(), Tema.esOscuro() ? 0.07f : 0.10f);
        int bandas = 10;
        float alto = h / (float) bandas;
        for (int i = 0; i < bandas; i++) {
            g.setColor(i % 2 == 0 ? base : franja);
            g.fillRect(0, Math.round(i * alto), w, Math.round(alto) + 1);
        }

        g.setColor(new Color(255, 255, 255, Tema.esOscuro() ? 26 : 34));
        g.setStroke(new BasicStroke(2f));
        int m = 26;
        switch (lineas) {
            case CAMPO_COMPLETO -> {
                int cw = w - 2 * m, ch = h - 2 * m;
                g.drawRect(m, m, cw, ch);                               // banda y línea de fondo
                g.drawLine(m, h / 2, w - m, h / 2);                     // medio campo
                int r = Math.round(Math.min(w, h) * 0.17f);
                g.drawOval(w / 2 - r, h / 2 - r, 2 * r, 2 * r);         // círculo central
                g.fillOval(w / 2 - 3, h / 2 - 3, 6, 6);                 // punto central
                int aw = Math.round(cw * 0.58f), ah = Math.round(ch * 0.15f);
                int pw = Math.round(cw * 0.28f), ph = Math.round(ch * 0.055f);
                g.drawRect(w / 2 - aw / 2, m, aw, ah);                  // área de arriba
                g.drawRect(w / 2 - pw / 2, m, pw, ph);                  // área pequeña
                g.drawRect(w / 2 - aw / 2, h - m - ah, aw, ah);         // área de abajo
                g.drawRect(w / 2 - pw / 2, h - m - ph, pw, ph);
                int ra = Math.round(r * 0.75f);
                g.drawArc(w / 2 - ra, m + ah - ra, 2 * ra, 2 * ra, 210, 120);       // semicírculo del área
                g.drawArc(w / 2 - ra, h - m - ah - ra, 2 * ra, 2 * ra, 30, 120);
            }
            case AREA_ABAJO -> {
                int aw = w - 2 * 18, ah = 120;
                g.drawRect(18, h - ah, aw, ah + 2);
                int pw = Math.round(aw * 0.5f);
                g.drawRect(w / 2 - pw / 2, h - 44, pw, 46);
                int ra = 46;
                g.drawArc(w / 2 - ra, h - ah - ra, 2 * ra, 2 * ra, 210, 120);
            }
            case NINGUNA -> { }
        }
        g.dispose();
    }

    /** Marcador de estadio: número grande en amarillo sobre fondo oscuro. */
    public static class Marcador extends JComponent {
        private String numero = "--";
        private String etiqueta = "registros";

        public Marcador() {
            setPreferredSize(new Dimension(150, 54));
            setMinimumSize(new Dimension(150, 54));
        }

        public void setValor(int n, String etiqueta) {
            this.numero = n < 0 ? "--" : (n < 10 ? "0" + n : String.valueOf(n));
            this.etiqueta = etiqueta;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Tema.c().lateral());
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 10, 10));

            // Número
            g2.setFont(Tema.display(30));
            FontMetrics fm = g2.getFontMetrics();
            int nx = 16;
            int ny = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(Tema.c().amarillo());
            g2.drawString(numero, nx, ny);

            // Separador y etiqueta
            int sx = nx + fm.stringWidth(numero) + 12;
            g2.setColor(new Color(255, 255, 255, 40));
            g2.drawLine(sx, 12, sx, h - 12);
            g2.setFont(Tema.displayMedio(15));
            FontMetrics fe = g2.getFontMetrics();
            g2.setColor(Tema.c().lateralTexto());
            g2.drawString(etiqueta, sx + 12, (h - fe.getHeight()) / 2 + fe.getAscent());
            g2.dispose();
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
                case TITULO -> Tema.display(34);
                case SUBTITULO -> Tema.displayMedio(21);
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

    /** Aplica el estilo de Matchwear a una tabla: filas altas, rayado suave y cabecera limpia. */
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
        sp.setVerticalScrollBar(new Barra(JScrollBar.VERTICAL));
        sp.setHorizontalScrollBar(new Barra(JScrollBar.HORIZONTAL));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        return sp;
    }

    /** Barra que conserva su diseño aunque se cambie de tema (updateUI). */
    public static class Barra extends JScrollBar {
        public Barra(int orientacion) { super(orientacion); }

        @Override
        public void updateUI() { setUI(new BarraFina()); }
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
