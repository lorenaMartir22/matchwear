package view.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/*
 * Iconos de Matchwear dibujados con Java2D (sin imágenes ni emojis),
 * así se ven nítidos en cualquier pantalla y cambian de color con el tema.
 * Los iconos de trazo usan el color de texto del componente que los contiene.
 */
public final class Iconos {

    private Iconos() {}

    public enum Tipo { CLIENTES, CAMISETA, CHANDAL, PEDIDOS, USUARIOS, NUEVO, GUARDAR, ELIMINAR }

    /** Icono de trazo de 18 px para la navegación. */
    public static Icon de(Tipo tipo) {
        return new Trazo(tipo, 18);
    }

    /** Logo: camiseta verde con el número 10. */
    public static Icon logo(int tam) {
        return new Logo(tam);
    }

    /** Logo como imagen, para el icono de las ventanas. */
    public static Image imagenLogo(int tam) {
        BufferedImage img = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        new Logo(tam).paintIcon(null, g, 0, 0);
        g.dispose();
        return img;
    }

    // Silueta de camiseta en una caja de 24x24
    private static Path2D camiseta() {
        Path2D p = new Path2D.Float();
        p.moveTo(8, 3);
        p.curveTo(9.5, 5, 14.5, 5, 16, 3);
        p.lineTo(21.5, 6);
        p.lineTo(19.5, 10.5);
        p.lineTo(17, 9.5);
        p.lineTo(17, 21);
        p.lineTo(7, 21);
        p.lineTo(7, 9.5);
        p.lineTo(4.5, 10.5);
        p.lineTo(2.5, 6);
        p.closePath();
        return p;
    }

    private static class Trazo implements Icon {
        private final Tipo tipo;
        private final int tam;

        Trazo(Tipo tipo, int tam) { this.tipo = tipo; this.tam = tam; }

        @Override public int getIconWidth()  { return tam; }
        @Override public int getIconHeight() { return tam; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.scale(tam / 24.0, tam / 24.0);
            g2.setColor(c != null ? c.getForeground() : Tema.c().texto());
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            switch (tipo) {
                case CLIENTES -> {
                    g2.drawOval(8, 3, 8, 8);
                    g2.draw(new java.awt.geom.Arc2D.Float(4, 13, 16, 14, 0, 180, java.awt.geom.Arc2D.OPEN));
                }
                case CAMISETA -> {
                    g2.draw(camiseta());
                }
                case CHANDAL -> {
                    Path2D p = camiseta();
                    g2.draw(p);
                    g2.drawLine(12, 5, 12, 21);       // cremallera
                    g2.drawLine(4, 8, 6, 9);          // franja de la manga
                    g2.drawLine(20, 8, 18, 9);
                }
                case PEDIDOS -> {
                    g2.draw(new RoundRectangle2D.Float(3.5f, 7, 17, 13.5f, 3, 3));
                    g2.drawLine(3, 11, 21, 11);
                    g2.drawLine(10, 7, 9, 3);
                    g2.drawLine(14, 7, 15, 3);
                    g2.drawLine(9, 3, 15, 3);
                }
                case NUEVO -> {
                    g2.drawLine(12, 5, 12, 19);
                    g2.drawLine(5, 12, 19, 12);
                }
                case GUARDAR -> {
                    g2.drawPolyline(new int[]{5, 10, 19}, new int[]{12, 17, 7}, 3);
                }
                case ELIMINAR -> {
                    g2.drawLine(4, 7, 20, 7);
                    g2.drawLine(9, 7, 10, 4);
                    g2.drawLine(10, 4, 14, 4);
                    g2.drawLine(14, 4, 15, 7);
                    g2.draw(new RoundRectangle2D.Float(6, 7, 12, 13, 3, 3));
                    g2.drawLine(10, 11, 10, 16);
                    g2.drawLine(14, 11, 14, 16);
                }
                case USUARIOS -> {
                    g2.drawOval(3, 8, 8, 8);
                    g2.drawLine(11, 12, 21, 12);
                    g2.drawLine(18, 12, 18, 15);
                    g2.drawLine(21, 12, 21, 15);
                }
            }
            g2.dispose();
        }
    }

    private static class Logo implements Icon {
        private final int tam;

        Logo(int tam) { this.tam = tam; }

        @Override public int getIconWidth()  { return tam; }
        @Override public int getIconHeight() { return tam; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.translate(x, y);
            double s = tam / 24.0;
            g2.scale(s, s);

            // Camiseta en verde césped con cuello amarillo tarjeta
            g2.setColor(Tema.CLARO.primario());
            g2.fill(camiseta());
            g2.setColor(Tema.CLARO.amarillo());
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D cuello = new Path2D.Float();
            cuello.moveTo(8.6, 3.6);
            cuello.curveTo(10, 5.6, 14, 5.6, 15.4, 3.6);
            g2.draw(cuello);

            // Dorsal número 10
            g2.setColor(Color.WHITE);
            Font f = Tema.fuente(Font.BOLD, 8).deriveFont(7.6f);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics();
            String n = "10";
            float tx = 12 - fm.stringWidth(n) / 2f;
            float ty = 16.6f;
            g2.drawString(n, tx, ty);
            g2.dispose();
        }
    }

    /** Etiqueta con el logo y el nombre, para cabeceras. */
    public static JLabel marca(int tamLogo, float tamTexto, Color colorTexto) {
        JLabel l = new JLabel("Matchwear", logo(tamLogo), SwingConstants.LEFT);
        l.setFont(Tema.display(tamTexto));
        l.setForeground(colorTexto);
        l.setIconTextGap(10);
        return l;
    }
}
