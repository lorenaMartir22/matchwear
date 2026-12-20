package view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/*
 * Botón con el estilo de Kitroom, pintado a mano.
 * Variantes:
 *   PRIMARIO   → verde césped, acción principal
 *   SECUNDARIO → contorno, acciones neutras
 *   PELIGRO    → tarjeta roja, borrar
 *   NAV        → botón de la barra lateral, con estado activo
 *   ENLACE     → texto subrayado al pasar el ratón
 */
public class Boton extends JButton {

    public enum Variante { PRIMARIO, SECUNDARIO, PELIGRO, NAV, ENLACE }

    private final Variante variante;
    private boolean activo;

    public Boton(String texto, Variante variante) {
        this(texto, null, variante);
    }

    public Boton(String texto, Icon icono, Variante variante) {
        super(texto, icono);
        this.variante = variante;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setIconTextGap(12);

        if (variante == Variante.NAV) {
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            setFont(Tema.fuente(Font.PLAIN, 14));
        } else if (variante == Variante.ENLACE) {
            setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
            setFont(Tema.fuente(Font.PLAIN, 13));
        } else {
            setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
            setFont(Tema.fuente(Font.BOLD, 14));
        }
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
        setFont(Tema.fuente(activo ? Font.BOLD : Font.PLAIN, 14));
        repaint();
    }

    public boolean isActivo() { return activo; }

    @Override
    public Color getForeground() {
        if (variante == null) return super.getForeground();
        Tema.Paleta p = Tema.c();
        return switch (variante) {
            case PRIMARIO   -> p.sobrePrimario();
            case PELIGRO    -> p.sobreRojo();
            case SECUNDARIO -> p.texto();
            case NAV        -> activo ? Color.WHITE : p.lateralTexto();
            case ENLACE     -> p.primario();
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Tema.Paleta p = Tema.c();
        ButtonModel m = getModel();
        boolean hover = m.isRollover() && isEnabled();
        boolean pulsado = m.isPressed();
        float w = getWidth(), h = getHeight(), arc = 10;
        RoundRectangle2D forma = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1, h - 1, arc, arc);

        switch (variante) {
            case PRIMARIO -> {
                g2.setColor(hover || pulsado ? p.primarioHover() : p.primario());
                g2.fill(forma);
            }
            case PELIGRO -> {
                g2.setColor(hover || pulsado ? Tema.mezcla(p.rojo(), Color.BLACK, 0.12f) : p.rojo());
                g2.fill(forma);
            }
            case SECUNDARIO -> {
                g2.setColor(hover ? p.superficieAlt() : p.superficie());
                g2.fill(forma);
                g2.setColor(hover ? p.textoSuave() : p.borde());
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(forma);
            }
            case NAV -> {
                if (activo) {
                    g2.setColor(p.primario());
                    g2.fill(forma);
                } else if (hover) {
                    g2.setColor(p.lateralHover());
                    g2.fill(forma);
                }
            }
            case ENLACE -> { /* solo texto */ }
        }

        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        }

        // Anillo de foco para navegar con teclado
        if (isFocusOwner() && variante != Variante.ENLACE) {
            g2.setColor(variante == Variante.NAV ? p.amarillo() : p.primario());
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, w - 3, h - 3, arc, arc));
        }
        g2.dispose();

        super.paintComponent(g);

        if (variante == Variante.ENLACE && (hover || isFocusOwner())) {
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(getText());
            int x = (getWidth() - tw) / 2;
            int y = (getHeight() + fm.getAscent()) / 2 + 2;
            g.setColor(getForeground());
            g.drawLine(x, y, x + tw, y);
        }
    }
}
