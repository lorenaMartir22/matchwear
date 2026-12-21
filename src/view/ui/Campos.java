package view.ui;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/*
 * Campos de texto de Matchwear: borde redondeado, color de foco verde
 * y texto de ejemplo (placeholder) cuando están vacíos.
 */
public final class Campos {

    private Campos() {}

    /** Campo de texto normal. */
    public static class Texto extends JTextField {
        private final String ejemplo;

        public Texto(String ejemplo) {
            this.ejemplo = ejemplo;
            preparar(this);
        }

        @Override public Color getBackground() { return Tema.c().superficie(); }
        @Override public Color getForeground() { return Tema.c().texto(); }
        @Override public Color getCaretColor() { return Tema.c().texto(); }
        @Override public Color getSelectionColor() { return Tema.c().seleccion(); }

        @Override
        protected void paintComponent(Graphics g) {
            pintarFondo(this, g);
            super.paintComponent(g);
            pintarEjemplo(this, g, ejemplo);
        }
    }

    /** Campo de contraseña. */
    public static class Clave extends JPasswordField {
        private final String ejemplo;

        public Clave(String ejemplo) {
            this.ejemplo = ejemplo;
            preparar(this);
        }

        @Override public Color getBackground() { return Tema.c().superficie(); }
        @Override public Color getForeground() { return Tema.c().texto(); }
        @Override public Color getCaretColor() { return Tema.c().texto(); }
        @Override public Color getSelectionColor() { return Tema.c().seleccion(); }

        @Override
        protected void paintComponent(Graphics g) {
            pintarFondo(this, g);
            super.paintComponent(g);
            pintarEjemplo(this, g, ejemplo);
        }
    }

    private static void preparar(JTextComponent campo) {
        campo.setFont(Tema.fuente(Font.PLAIN, 14));
        campo.setBorder(new BordeRedondeado(campo));
        campo.setOpaque(false);
        campo.setPreferredSize(new Dimension(220, 40));
        campo.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { campo.repaint(); }
            @Override public void focusLost(FocusEvent e)   { campo.repaint(); }
        });
    }

    static void pintarFondo(JComponent c, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Tema.c().superficie());
        g2.fill(new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), 10, 10));
        g2.dispose();
    }

    private static void pintarEjemplo(JTextComponent campo, Graphics g, String ejemplo) {
        if (ejemplo == null || !campo.getText().isEmpty()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(Tema.c().textoSuave());
        g2.setFont(campo.getFont());
        Insets in = campo.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = (campo.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(ejemplo, in.left, y);
        g2.dispose();
    }

    /** Borde redondeado que pinta también el fondo del campo. */
    public static class BordeRedondeado extends AbstractBorder {
        private final JComponent campo;

        public BordeRedondeado(JComponent campo) { this.campo = campo; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Tema.Paleta p = Tema.c();
            boolean foco = campo.isFocusOwner();
            RoundRectangle2D forma = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, 10, 10);
            g2.setColor(foco ? p.primario() : p.borde());
            g2.setStroke(new BasicStroke(foco ? 2f : 1.2f));
            g2.draw(forma);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(9, 12, 9, 12); }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.set(9, 12, 9, 12);
            return insets;
        }
    }

    /** Desplegable con el mismo aspecto que los campos. */
    public static <T> JComboBox<T> desplegable(T[] opciones) {
        JComboBox<T> combo = new JComboBox<>(opciones) {
            @Override public Color getBackground() { return Tema.c().superficie(); }
            @Override public Color getForeground() { return Tema.c().texto(); }

            @Override
            protected void paintComponent(Graphics g) {
                pintarFondo(this, g);
                super.paintComponent(g);
            }

            // Conserva el diseño aunque se cambie de tema
            @Override
            public void updateUI() { setUI(uiDesplegable()); }
        };
        combo.setRenderer(rendererDesplegable());
        combo.setOpaque(false);
        combo.setFont(Tema.fuente(Font.PLAIN, 14));
        combo.setPreferredSize(new Dimension(220, 40));
        combo.setBorder(new BordeRedondeado(combo));
        combo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        combo.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { combo.repaint(); }
            @Override public void focusLost(FocusEvent e)   { combo.repaint(); }
        });
        return combo;
    }

    private static javax.swing.plaf.ComboBoxUI uiDesplegable() {
        return new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton flecha = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(Tema.c().textoSuave());
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.drawPolyline(new int[]{cx - 5, cx, cx + 5}, new int[]{cy - 2, cy + 3, cy - 2}, 3);
                        g2.dispose();
                    }
                };
                flecha.setContentAreaFilled(false);
                flecha.setBorderPainted(false);
                flecha.setFocusPainted(false);
                flecha.setOpaque(false);
                flecha.setPreferredSize(new Dimension(32, 32));
                return flecha;
            }

            // Sin el fondo resaltado del valor actual
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
        };
    }

    private static ListCellRenderer<Object> rendererDesplegable() {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int i, boolean sel, boolean foco) {
                super.getListCellRendererComponent(lista, valor, i, sel, false);
                setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 8));
                setForeground(Tema.c().texto());
                setBackground(sel && i >= 0 ? Tema.c().seleccion() : Tema.c().superficie());
                setOpaque(i >= 0);
                return this;
            }
        };
    }
}
