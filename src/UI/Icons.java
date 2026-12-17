package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small line icons drawn with Java2D (no image files needed). */
public final class Icons {
    private Icons() {
    }

    /** draws icon `name` inside the square (x, y, s, s) */
    public static void paint(Graphics2D g0, String name, double x, double y, double s, Color c) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(s / 24.0, s / 24.0); // draw on a 24 x 24 grid
        g.setColor(c);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (name) {
            case "overview":
                g.draw(new RoundRectangle2D.Double(3.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 3.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(3.5, 13.5, 7, 7, 2.5, 2.5));
                g.draw(new RoundRectangle2D.Double(13.5, 13.5, 7, 7, 2.5, 2.5));
                break;
            case "users":
                g.draw(new Ellipse2D.Double(8, 4, 8, 8));
                g.draw(new Arc2D.Double(4, 14, 16, 12, 0, 180, Arc2D.OPEN));
                break;
            case "top":
                g.draw(new Line2D.Double(8, 4, 16, 4));
                g.draw(new Line2D.Double(8, 4, 8, 10));
                g.draw(new Line2D.Double(16, 4, 16, 10));
                g.draw(new Arc2D.Double(8, 6, 8, 8, 180, 180, Arc2D.OPEN));
                g.draw(new Line2D.Double(12, 14, 12, 18));
                g.draw(new Line2D.Double(8, 20, 16, 20));
                g.draw(new Line2D.Double(12, 18, 12, 20));
                g.draw(new Arc2D.Double(3, 5, 5, 5, 90, 180, Arc2D.OPEN));
                g.draw(new Arc2D.Double(16, 5, 5, 5, 270, 180, Arc2D.OPEN));
                break;
            case "sort":
                g.draw(new Line2D.Double(4, 6, 20, 6));
                g.draw(new Line2D.Double(4, 12, 15, 12));
                g.draw(new Line2D.Double(4, 18, 10, 18));
                break;
            case "suggest":
                g.draw(new Ellipse2D.Double(5, 4, 8, 8));
                g.draw(new Arc2D.Double(2, 14, 14, 12, 0, 180, Arc2D.OPEN));
                g.draw(new Line2D.Double(19, 8, 19, 14));
                g.draw(new Line2D.Double(16, 11, 22, 11));
                break;
            case "communities":
                g.draw(new Ellipse2D.Double(9, 3, 6, 6));
                g.draw(new Ellipse2D.Double(3, 15, 6, 6));
                g.draw(new Ellipse2D.Double(15, 15, 6, 6));
                g.draw(new Line2D.Double(11, 9, 7, 15));
                g.draw(new Line2D.Double(13, 9, 17, 15));
                g.draw(new Line2D.Double(9, 18, 15, 18));
                break;
            case "clusters":
                g.draw(new Ellipse2D.Double(2.5, 4, 11, 11));
                g.draw(new Ellipse2D.Double(10.5, 9, 11, 11));
                break;
            case "degrees":
                g.draw(new Ellipse2D.Double(3, 15, 5, 5));
                g.draw(new Ellipse2D.Double(16, 4, 5, 5));
                g.draw(new Path2D.Double() {
                    {
                        moveTo(8, 17);
                        curveTo(14, 17, 10, 8, 16, 7);
                    }
                });
                break;
            case "strongest":
                Path2D bolt = new Path2D.Double();
                bolt.moveTo(13, 2);
                bolt.lineTo(5, 13);
                bolt.lineTo(11, 13);
                bolt.lineTo(10, 22);
                bolt.lineTo(19, 10);
                bolt.lineTo(13, 10);
                bolt.closePath();
                g.draw(bolt);
                break;
            case "reach":
                g.fill(new Ellipse2D.Double(10, 10, 4, 4));
                g.draw(new Arc2D.Double(6, 6, 12, 12, 140, 80, Arc2D.OPEN));
                g.draw(new Arc2D.Double(6, 6, 12, 12, -40, 80, Arc2D.OPEN));
                g.draw(new Arc2D.Double(2, 2, 20, 20, 140, 80, Arc2D.OPEN));
                g.draw(new Arc2D.Double(2, 2, 20, 20, -40, 80, Arc2D.OPEN));
                break;
            case "search":
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14, 14, 20, 20));
                break;
            case "sun":
                g.draw(new Ellipse2D.Double(7, 7, 10, 10));
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    g.draw(new Line2D.Double(12 + 7.5 * Math.cos(a), 12 + 7.5 * Math.sin(a), 12 + 10 * Math.cos(a),
                            12 + 10 * Math.sin(a)));
                }
                break;
            case "moon":
                Area m = new Area(new Ellipse2D.Double(4, 3, 16, 16));
                m.subtract(new Area(new Ellipse2D.Double(10, 0, 14, 14)));
                g.draw(m);
                break;
            case "panel":
                g.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 4, 4));
                g.draw(new Line2D.Double(14, 4, 14, 20));
                break;
            case "fit":
                g.draw(new Path2D.Double() {
                    {
                        moveTo(4, 9);
                        lineTo(4, 4);
                        lineTo(9, 4);
                    }
                });
                g.draw(new Path2D.Double() {
                    {
                        moveTo(15, 4);
                        lineTo(20, 4);
                        lineTo(20, 9);
                    }
                });
                g.draw(new Path2D.Double() {
                    {
                        moveTo(20, 15);
                        lineTo(20, 20);
                        lineTo(15, 20);
                    }
                });
                g.draw(new Path2D.Double() {
                    {
                        moveTo(9, 20);
                        lineTo(4, 20);
                        lineTo(4, 15);
                    }
                });
                break;
            case "shake":
                g.draw(new Path2D.Double() {
                    {
                        moveTo(3, 8);
                        lineTo(8, 13);
                        lineTo(13, 6);
                        lineTo(18, 14);
                        lineTo(21, 10);
                    }
                });
                break;
            case "follow":
                g.draw(new Line2D.Double(4, 18, 18, 6));
                g.draw(new Path2D.Double() {
                    {
                        moveTo(11, 5.5);
                        lineTo(18.5, 5.5);
                        lineTo(18.5, 13);
                    }
                });
                break;
            case "zoomin":
            case "zoomout":
                g.draw(new Ellipse2D.Double(4, 4, 12, 12));
                g.draw(new Line2D.Double(14, 14, 20, 20));
                g.draw(new Line2D.Double(7.5, 10, 12.5, 10));
                if (name.equals("zoomin"))
                    g.draw(new Line2D.Double(10, 7.5, 10, 12.5));
                break;
            case "weights":
                g.draw(new Line2D.Double(3, 20, 21, 20));
                g.draw(new RoundRectangle2D.Double(4.5, 12, 3.5, 8, 1.5, 1.5));
                g.draw(new RoundRectangle2D.Double(10.2, 5, 3.5, 15, 1.5, 1.5));
                g.draw(new RoundRectangle2D.Double(16, 9, 3.5, 11, 1.5, 1.5));
                break;
            case "labels":
                g.draw(new RoundRectangle2D.Double(3, 7, 18, 10, 10, 10));
                g.draw(new Line2D.Double(8, 12, 16, 12));
                break;
            default:
                g.draw(new Ellipse2D.Double(6, 6, 12, 12));
        }
        g.dispose();
    }

    /** Swing Icon that takes the color of the component it is painted on. */
    public static Icon icon(String name, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                paint((Graphics2D) g, name, x, y, size, c != null ? c.getForeground() : Color.GRAY);
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** rounded colored square with an icon inside (page header badge) */
    public static class Badge extends JComponent {
        private String name;
        private Color color;

        public Badge(String name, Color color) {
            this.name = name;
            this.color = color;
            setPreferredSize(new Dimension(44, 44));
        }

        public void set(String name, Color color) {
            this.name = name;
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Widgets.quality(g0);
            g.setColor(Theme.alpha(color, 38));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            Icons.paint(g, name, getWidth() / 2.0 - 11, getHeight() / 2.0 - 11, 22, color);
            g.dispose();
        }
    }
}
