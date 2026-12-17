package UI;

import Service.NetworkService;

import com.formdev.flatlaf.FlatClientProperties;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Small reusable pieces of the front-end. No project logic in here. */
public final class Widgets {
    private Widgets() {
    }

    public static Graphics2D quality(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    // ------------------------------------------------------------ panels

    /** page background that follows the theme */
    public static class Page extends JPanel {
        public Page(LayoutManager lm) {
            super(lm);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            setBackground(Theme.bg());
        }
    }

    /** rounded surface */
    static class Card extends JPanel {
        Card(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            RoundRectangle2D r = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, 24, 24);
            g.setColor(Theme.surface());
            g.fill(r);
            g.setColor(Theme.border());
            g.draw(r);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static class StatCard extends Card {
        private final Color accent;

        public StatCard(String title, String value, Color accent) {
            super(new net.miginfocom.swing.MigLayout("insets 12 18 12 12, wrap, gap 0", "[grow,fill]"));
            this.accent = accent;
            JLabel t = new JLabel(title);
            t.putClientProperty(FlatClientProperties.STYLE, "font:-1; foreground:$App.muted");
            JLabel v = new JLabel(value);
            v.putClientProperty(FlatClientProperties.STYLE, "font:bold +9");
            add(t);
            add(v);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = quality(g0);
            g.setColor(accent);
            g.fillRoundRect(0, 16, 4, getHeight() - 32, 4, 4);
            g.dispose();
        }
    }

    public static class ThemedScroll extends JScrollPane {
        public ThemedScroll(Component c) {
            super(c);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            setBorder(BorderFactory.createEmptyBorder());
            if (getViewport() != null)
                getViewport().setBackground(Theme.surface());
        }
    }

    static class ThemedTable extends JTable {
        ThemedTable(DefaultTableModel m) {
            super(m);
        }

        @Override
        public void updateUI() {
            super.updateUI();
            setBackground(Theme.surface());
        }
    }

    // -------------------------------------------------------- chips, avatar

    /** a path as a row of chips (arrows between them), or plain tags */
    public static class ChipPanel extends JComponent {
        private String[] items;
        private boolean arrows = true;

        public ChipPanel() {
        }

        public void setItems(String[] p, boolean arrows) {
            this.items = p;
            this.arrows = arrows;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (items == null)
                return;
            Graphics2D g = quality(g0);
            g.setFont(getFont().deriveFont(Font.BOLD, 13f));
            FontMetrics fm = g.getFontMetrics();
            int x = 0, y = 0, h = 32, gap = arrows ? 26 : 8;
            for (int i = 0; i < items.length; i++) {
                int w = fm.stringWidth(items[i]) + 28;
                if (x + w > getWidth() && x > 0) {
                    x = 0;
                    y += h + 10;
                }
                boolean end = arrows && (i == 0 || i == items.length - 1);
                g.setColor(end ? Theme.accent() : Theme.surface2());
                g.fillRoundRect(x, y, w, h, h, h);
                if (!end) {
                    g.setColor(Theme.border());
                    g.drawRoundRect(x, y, w - 1, h - 1, h, h);
                }
                g.setColor(end ? Color.WHITE : Theme.text());
                g.drawString(items[i], x + 14, y + (h + fm.getAscent()) / 2 - 2);
                x += w;
                if (arrows && i < items.length - 1) {
                    g.setColor(Theme.muted());
                    g.drawString("→", x + gap / 2 - 5, y + (h + fm.getAscent()) / 2 - 2);
                }
                x += gap;
            }
            g.dispose();
        }
    }

    public static class Avatar extends JComponent {
        private final String letter;

        public Avatar(String name) {
            letter = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            setPreferredSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            int s = Math.min(getWidth(), getHeight()) - 2;
            g.setPaint(new GradientPaint(0, 0, Theme.accent().brighter(), 0, s, Theme.accent().darker()));
            g.fillOval(1, 1, s, s);
            g.setColor(Color.WHITE);
            g.setFont(getFont().deriveFont(Font.BOLD, 26f));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(letter, 1 + (s - fm.stringWidth(letter)) / 2, 1 + (s + fm.getAscent()) / 2 - 3);
            g.dispose();
        }
    }

    // ------------------------------------------------- table + renderers

    /** numbered badge; the first three are colored */
    static class RankRenderer extends JComponent implements TableCellRenderer {
        private int rank;
        private Color bg;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            rank = v instanceof Integer ? (Integer) v : 0;
            bg = sel ? t.getSelectionBackground() : t.getBackground();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            g.setColor(bg);
            g.fillRect(0, 0, getWidth(), getHeight());
            int d = 24, y = (getHeight() - d) / 2, x = 8;
            Color c = rank == 1 ? new Color(0xffb020)
                    : rank == 2 ? new Color(0x94a3b8) : rank == 3 ? new Color(0xd9822b) : Theme.surface2();
            g.setColor(c);
            g.fillOval(x, y, d, d);
            g.setColor(rank <= 3 ? Color.WHITE : Theme.muted());
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g.getFontMetrics();
            String s = String.valueOf(rank);
            g.drawString(s, x + (d - fm.stringWidth(s)) / 2, y + (d + fm.getAscent()) / 2 - 2);
            g.dispose();
        }
    }

    /** number with a thin bar behind it (bar length = value / max of the column) */
    static class BarRenderer extends JComponent implements TableCellRenderer {
        private final int col;
        private int value, max = 1;
        private Color bg;
        private JTable watched;
        private boolean dirty = true;

        BarRenderer(int col) {
            this.col = col;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            value = v instanceof Integer ? (Integer) v : 0;
            if (watched != t) { // the max is computed once per data change, not once per cell
                watched = t;
                t.getModel().addTableModelListener(e -> dirty = true);
                dirty = true;
            }
            if (dirty) {
                max = 1;
                for (int i = 0; i < t.getRowCount(); i++) {
                    Object o = t.getValueAt(i, col);
                    if (o instanceof Integer && (Integer) o > max)
                        max = (Integer) o;
                }
                dirty = false;
            }
            bg = sel ? t.getSelectionBackground() : t.getBackground();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            g.setColor(bg);
            g.fillRect(0, 0, getWidth(), getHeight());
            int barH = 8, y = (getHeight() - barH) / 2, full = getWidth() - 56;
            g.setColor(Theme.surface2());
            g.fillRoundRect(6, y, full, barH, barH, barH);
            int w = (int) (full * (value / (double) max));
            if (w > 0) {
                g.setPaint(new GradientPaint(6, 0, Theme.accent(), 6 + full, 0, Theme.cyan()));
                g.fillRoundRect(6, y, Math.max(w, barH), barH, barH, barH);
            }
            g.setColor(Theme.text());
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g.getFontMetrics();
            String s = String.valueOf(value);
            g.drawString(s, getWidth() - fm.stringWidth(s) - 8, (getHeight() + fm.getAscent()) / 2 - 2);
            g.dispose();
        }
    }

    /** "#1 (4)" pill in the same color the graph uses for that group */
    static class GroupRenderer extends JComponent implements TableCellRenderer {
        private String text = "";
        private int row;
        private Color bg;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            text = String.valueOf(v);
            row = r;
            bg = sel ? t.getSelectionBackground() : t.getBackground();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            g.setColor(bg);
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setFont(getFont().deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g.getFontMetrics();
            int w = fm.stringWidth(text) + 22, h = 24, y = (getHeight() - h) / 2;
            g.setColor(Theme.GROUPS[row % Theme.GROUPS.length]);
            g.fillRoundRect(6, y, w, h, h, h);
            g.setColor(Color.WHITE);
            g.drawString(text, 17, y + (h + fm.getAscent()) / 2 - 2);
            g.dispose();
        }
    }

    /** table with an empty-state message until the first result arrives */
    public static class ResultView extends JPanel {
        public final DefaultTableModel model;
        public final JTable table;
        private final CardLayout cl = new CardLayout();

        public ResultView(String emptyText, String... cols) {
            super(null);
            setLayout(cl);
            setOpaque(false);
            model = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            table = new ThemedTable(model);
            table.setRowHeight(38);
            table.setShowGrid(false);
            table.setIntercellSpacing(new Dimension(0, 0));
            table.getTableHeader().setReorderingAllowed(false);
            table.putClientProperty(FlatClientProperties.STYLE, Theme.TABLE);
            table.getTableHeader().putClientProperty(FlatClientProperties.STYLE, Theme.TABLE_HEADER);

            JLabel empty = new JLabel("<html><div style='text-align:center'>" + emptyText + "</div></html>",
                    SwingConstants.CENTER);
            empty.putClientProperty(FlatClientProperties.STYLE, "foreground:$App.muted");
            add(empty, "empty");
            add(new ThemedScroll(table), "table");
            cl.show(this, "empty");
        }

        public void rank(int col) {
            table.getColumnModel().getColumn(col).setCellRenderer(new RankRenderer());
            table.getColumnModel().getColumn(col).setMaxWidth(60);
        }

        public void bar(int col) {
            table.getColumnModel().getColumn(col).setCellRenderer(new BarRenderer(col));
        }

        public void group(int col) {
            table.getColumnModel().getColumn(col).setCellRenderer(new GroupRenderer());
            table.getColumnModel().getColumn(col).setMaxWidth(110);
        }

        public void showTable() {
            cl.show(this, "table");
        }

        void showEmpty() {
            cl.show(this, "empty");
        }
    }

    // ---------------------------------------------------------- bar chart

    /**
     * horizontal bars (name, bar, value); the bars grow in when the data arrives
     */
    public static class BarChart extends JComponent {
        private String[] names = new String[0];
        private int[] values = new int[0];
        private double progress = 1;
        private Timer timer;

        public void setData(String[] n, int[] v) {
            names = n;
            values = v;
            progress = 0;
            if (timer != null)
                timer.stop();
            timer = new Timer(16, e -> {
                progress = Math.min(1, progress + 0.06);
                repaint();
                if (progress >= 1)
                    ((Timer) e.getSource()).stop();
            });
            timer.start();
            setPreferredSize(new Dimension(200, names.length * 38 + 8));
            revalidate();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            int max = 1;
            for (int v : values)
                max = Math.max(max, v);
            g.setFont(getFont().deriveFont(Font.PLAIN, 13f));
            FontMetrics fm = g.getFontMetrics();
            int nameW = 0;
            for (String s : names)
                nameW = Math.max(nameW, fm.stringWidth(s));
            nameW += 14;
            int barX = nameW, barW = getWidth() - nameW - 40, h = 10;
            for (int i = 0; i < names.length; i++) {
                int y = i * 38 + 4, cy = y + 19;
                g.setColor(Theme.text());
                g.drawString(names[i], 0, cy + fm.getAscent() / 2 - 2);
                g.setColor(Theme.surface2());
                g.fillRoundRect(barX, cy - h / 2, barW, h, h, h);
                int w = (int) (barW * (values[i] / (double) max) * progress);
                if (w > 0) {
                    g.setPaint(new GradientPaint(barX, 0, Theme.accent(), barX + barW, 0, Theme.cyan()));
                    g.fillRoundRect(barX, cy - h / 2, Math.max(w, h), h, h, h);
                }
                g.setColor(Theme.muted());
                String v = String.valueOf(values[i]);
                g.drawString(v, getWidth() - fm.stringWidth(v) - 2, cy + fm.getAscent() / 2 - 2);
            }
            g.dispose();
        }

        @Override
        public void removeNotify() {
            if (timer != null)
                timer.stop();
            super.removeNotify();
        }
    }

    /**
     * floating card with a soft shadow; the content gets an inner margin of 14 for
     * the shadow
     */
    public static class Floating extends JPanel {
        public static final int M = 14;

        public Floating(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = quality(g0);
            int w = getWidth() - 2 * M, h = getHeight() - 2 * M;
            for (int i = 10; i >= 1; i--) { // shadow = stacked transparent rounded rects
                g.setColor(new Color(0, 0, 0, Theme.dark ? 9 : 6));
                g.fillRoundRect(M - i, M - i + 5, w + 2 * i, h + 2 * i, 26 + i, 26 + i);
            }
            g.setColor(Theme.surface());
            g.fillRoundRect(M, M, w, h, 26, 26);
            g.setColor(Theme.border());
            g.drawRoundRect(M, M, w - 1, h - 1, 26, 26);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** a panel whose content fades and slides in every time play() is called */
    public static class FadePanel extends JPanel {
        private float a = 1f;
        private Timer t;

        public FadePanel(LayoutManager lm) {
            super(lm);
            setOpaque(false);
        }

        public void play() {
            a = 0f;
            if (t != null)
                t.stop();
            t = new Timer(15, e -> {
                a = Math.min(1f, a + 0.09f);
                repaint();
                if (a >= 1f)
                    ((Timer) e.getSource()).stop();
            });
            t.start();
        }

        @Override
        public void paint(Graphics g0) {
            if (a >= 1f) {
                super.paint(g0);
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            float e = 1f - (float) Math.pow(1 - a, 3); // ease-out
            g.translate(0, (1 - e) * 14);
            g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0.01f, e)));
            super.paint(g);
            g.dispose();
        }

        @Override
        public void removeNotify() {
            if (t != null)
                t.stop();
            super.removeNotify();
        }
    }

    public static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable r;

        public SimpleDocListener(Runnable r) {
            this.r = r;
        }

        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }

        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }

        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            r.run();
        }
    }

    // ------------------------------------------------------- user picker

    /**
     * Text box that finds users while you type (name prefix, or an ID number) and
     * lists
     * every match as "name (ID: n)", so two users with the same name are two
     * different choices.
     * Works for any number of users (it never fills a huge drop-down list).
     */
    public static class UserPicker extends JTextField {
        private final NetworkService svc;
        private final JPopupMenu pop = new JPopupMenu();
        private int id = -1;
        private boolean quiet;

        public UserPicker(NetworkService svc, int initial) {
            this.svc = svc;
            pop.setFocusable(false);
            putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type a name or an ID...");
            putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
            if (initial >= 0 && initial < svc.userCount())
                setSelected(initial);
            getDocument().addDocumentListener(new SimpleDocListener(this::typed));
            addActionListener(e -> { // Enter picks the first match
                int[] hits = matches();
                if (id < 0 && hits.length > 0)
                    setSelected(hits[0]);
                pop.setVisible(false);
            });
        }

        /** the chosen user, or -1 if the text does not name one clearly */
        public int selectedId() {
            if (id >= 0)
                return id;
            int[] hits = matches();
            if (hits.length == 1)
                return hits[0];
            String q = getText().trim().toLowerCase();
            int found = -1;
            for (int h : hits)
                if (svc.nameOf(h).toLowerCase().equals(q)) {
                    if (found >= 0)
                        return -1;
                    found = h;
                }
            return found;
        }

        public void setSelected(int newId) {
            quiet = true;
            id = newId;
            setText(svc.label(newId));
            putClientProperty(FlatClientProperties.OUTLINE, null);
            pop.setVisible(false);
            quiet = false;
        }

        private int[] matches() {
            String q = getText().trim();
            if (q.isEmpty())
                return new int[0];
            try { // a plain number is an ID
                int n = Integer.parseInt(q);
                if (n >= 0 && n < svc.userCount())
                    return new int[] { n };
            } catch (NumberFormatException ignore) {
            }
            int cut = q.indexOf(" (ID");
            if (cut < 0)
                cut = q.indexOf(" #");
            String name = cut > 0 ? q.substring(0, cut) : q;
            return svc.autocomplete(name);
        }

        private void typed() {
            if (quiet)
                return;
            id = -1;
            pop.setVisible(false);
            pop.removeAll();
            int[] hits = matches();
            boolean bad = !getText().trim().isEmpty() && hits.length == 0;
            putClientProperty(FlatClientProperties.OUTLINE, bad ? FlatClientProperties.OUTLINE_ERROR : null);
            int shown = Math.min(hits.length, 8);
            for (int i = 0; i < shown; i++) {
                int u = hits[i];
                JMenuItem it = new JMenuItem(svc.label(u) + "   \u00b7   " + svc.friendCount(u) + " friends");
                it.addActionListener(e -> setSelected(u));
                pop.add(it);
            }
            if (hits.length > shown) {
                JMenuItem more = new JMenuItem("+" + (hits.length - shown) + " more, keep typing");
                more.setEnabled(false);
                pop.add(more);
            }
            if (hits.length > 0 && isShowing() && isFocusOwner())
                pop.show(this, 0, getHeight() + 4);
        }
    }
}
