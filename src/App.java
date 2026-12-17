import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatAnimatedLafChange;
import net.miginfocom.swing.MigLayout;
import raven.modal.Drawer;
import raven.modal.ModalDialog;
import raven.modal.Toast;
import raven.modal.component.SimpleModalBorder;
import raven.modal.drawer.item.Item;
import raven.modal.drawer.menu.AbstractMenuElement;
import raven.modal.drawer.menu.MenuOption;
import raven.modal.drawer.simple.SimpleDrawerBuilder;
import raven.modal.drawer.simple.footer.SimpleFooter;
import raven.modal.drawer.simple.footer.SimpleFooterData;
import raven.modal.drawer.simple.header.SimpleHeaderData;
import raven.modal.toast.option.ToastLocation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

import Service.NetworkService;
import Service.NetworkService.Ranked;
import UI.*;
import UI.Widgets.Floating;
import UI.Widgets.UserPicker;
import UI.Widgets.FadePanel;
import UI.Widgets.*;

/**
 * FRONT-END ONLY (Swing + FlatLaf + raven modal-dialog).
 * No algorithm and no data structure in this file: every value comes from
 * NetworkService.
 */
public class App extends JFrame {

    private static final String[] PAGES = {
            "Overview", "Users", "Top connected", "Sorted lists", "Suggest friends", "Communities", "User clusters",
            "Degrees of separation", "Strongest path", "Who can reach whom" };
    static final String[] ICONS = { "overview", "users", "top", "sort", "suggest", "communities", "clusters", "degrees",
            "strongest", "reach" };
    private static final Color[] BADGE_COLORS = { new Color(0x7c5cff), new Color(0x06b6d4), new Color(0xf59e0b),
            new Color(0x10b981),
            new Color(0xf43f6e), new Color(0x8b5cf6), new Color(0x0ea5e9), new Color(0xf97316), new Color(0xec4899),
            new Color(0x14b8a6) };
    private static final String[] SUBTITLES = {
            "The network at a glance", "Everyone in the network", "Most friends first", "Merge-sorted lists",
            "People you may know", "Groups of connected users", "Groups cut from the strongest-link tree (MST)",
            "Shortest chain between two users", "Strongest follow chain (Dijkstra)",
            "Everyone a user can reach by follows" };

    private final NetworkService svc;
    private final GraphView graph;
    private final CardLayout cards = new CardLayout();
    private final JPanel cardPanel = new JPanel(cards);
    private final JLabel pageTitle = new JLabel();
    private final JLabel pageSub = new JLabel();
    private String currentPage = PAGES[0];

    // controls other pages need (modal buttons jump to them)
    private UserPicker suggestUser, reachUser;
    private JButton suggestGo, reachGo;

    public App(NetworkService svc) {
        this.svc = svc;
        setTitle("Social Network Analyzer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        graph = new GraphView(svc);

        Stage stage = new Stage();
        stage.add(graph, JLayeredPane.DEFAULT_LAYER);

        search = searchBox();
        stage.add(search, JLayeredPane.PALETTE_LAYER);

        toolbar = new Toolbar();
        IconButton follows = new IconButton("follow", "Show follow arrows", true, on -> graph.setShowFollows(on));
        follows.setOn(graph.isShowFollows());
        toolbar.add(follows);
        toolbar.add(new IconButton("weights", "Show interaction counts", true, on -> graph.setShowWeights(on)));
        IconButton labels = new IconButton("labels", "Show names", true, on -> graph.setShowLabels(on));
        labels.setOn(true);
        toolbar.add(labels);
        toolbar.addSep();
        toolbar.add(new IconButton("zoomout", "Zoom out", false, on -> graph.zoomBy(1 / 1.5)));
        toolbar.add(new IconButton("zoomin", "Zoom in", false, on -> graph.zoomBy(1.5)));
        toolbar.add(new IconButton("fit", "Fit graph to view", false, on -> graph.fit(true)));
        toolbar.add(new IconButton("shake", "Re-run layout", false, on -> graph.shake()));
        toolbar.addSep();
        themeBtn = new IconButton(Theme.dark ? "sun" : "moon", "Switch light / dark", false, on -> toggleTheme());
        toolbar.add(themeBtn);
        panelBtn = new IconButton("panel", "Hide / show panel", false, on -> togglePanel());
        toolbar.add(panelBtn);
        stage.add(toolbar, JLayeredPane.PALETTE_LAYER);

        side = new Floating(new MigLayout("insets 34 34 34 34, wrap, gap 4", "[grow,fill]", "[][grow,fill]"));
        JPanel head = new JPanel(new MigLayout("insets 0, gap 12", "[][grow]"));
        head.setOpaque(false);
        badge = new Icons.Badge("overview", Theme.accent());
        JPanel titles = new JPanel(new MigLayout("insets 0, wrap, gap 0"));
        titles.setOpaque(false);
        pageTitle.putClientProperty(FlatClientProperties.STYLE, "font:bold +5");
        pageSub.putClientProperty(FlatClientProperties.STYLE, "foreground:$App.muted; font:-1");
        titles.add(pageTitle);
        titles.add(pageSub);
        head.add(badge);
        head.add(titles);
        side.add(head, "gapbottom 14");
        fade = new FadePanel(new BorderLayout());
        cardPanel.setOpaque(false);
        cardPanel.add(overviewPage(), PAGES[0]);
        cardPanel.add(usersPage(), PAGES[1]);
        cardPanel.add(topPage(), PAGES[2]);
        cardPanel.add(sortPage(), PAGES[3]);
        cardPanel.add(suggestPage(), PAGES[4]);
        cardPanel.add(communitiesPage(), PAGES[5]);
        cardPanel.add(clustersPage(), PAGES[6]);
        cardPanel.add(degreesPage(), PAGES[7]);
        cardPanel.add(strongestPage(), PAGES[8]);
        cardPanel.add(reachPage(), PAGES[9]);
        fade.add(cardPanel);
        side.add(fade);
        stage.add(side, JLayeredPane.MODAL_LAYER);

        JPanel root = new Page(new BorderLayout());
        root.add(stage);
        setContentPane(root);
        Drawer.installDrawer(this, new AppDrawer(this));

        graph.setNodeClickListener(this::openUserModal);
        graph.setPadding(0, PW - Floating.M);
        showPage(PAGES[0]);
        setMinimumSize(new Dimension(1050, 660));
        setSize(1360, 820);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------- stage and floating UI

    private static final int PW = 430; // side panel width incl. shadow margin
    private Stage stageRef;
    private JComponent search;
    private Toolbar toolbar;
    private IconButton themeBtn, panelBtn;
    private Floating side;
    private FadePanel fade;
    private Icons.Badge badge;
    private double slide = 1, slideTarget = 1;
    private Timer slideTimer;

    /** graph full-size, everything else floats over it */
    private final class Stage extends JLayeredPane {
        Stage() {
            stageRef = this;
        }

        @Override
        public void doLayout() {
            int w = getWidth(), h = getHeight();
            graph.setBounds(0, 0, w, h);
            int px = w - (int) Math.round(PW * slide);
            side.setBounds(px, 0, PW, h);
            search.setBounds(24, 22, 250, 44);
            Dimension t = toolbar.getPreferredSize();
            toolbar.setBounds(px + Floating.M - 12 - t.width, 22, t.width, t.height);
        }
    }

    private void togglePanel() {
        slideTarget = slideTarget > 0.5 ? 0 : 1;
        graph.setPadding(0, slideTarget > 0.5 ? PW - Floating.M : 0);
        if (slideTimer != null)
            slideTimer.stop();
        slideTimer = new Timer(14, e -> {
            slide += (slideTarget - slide) * 0.22;
            if (Math.abs(slideTarget - slide) < 0.004) {
                slide = slideTarget;
                ((Timer) e.getSource()).stop();
            }
            stageRef.revalidate();
            stageRef.repaint();
        });
        slideTimer.start();
    }

    /** rounded pill that holds the tool buttons */
    private static final class Toolbar extends JPanel {
        Toolbar() {
            super(new FlowLayout(FlowLayout.LEFT, 4, 5));
            setOpaque(false);
        }

        void addSep() {
            JComponent s = new JComponent() {
                @Override
                protected void paintComponent(Graphics g) {
                    g.setColor(Theme.border());
                    g.fillRect(getWidth() / 2, 6, 1, getHeight() - 12);
                }
            };
            s.setPreferredSize(new Dimension(7, 34));
            add(s);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Widgets.quality(g0);
            g.setColor(new Color(0, 0, 0, Theme.dark ? 40 : 18));
            g.fillRoundRect(0, 3, getWidth(), getHeight() - 2, 26, 26);
            g.setColor(Theme.surface());
            g.fillRoundRect(0, 0, getWidth(), getHeight() - 2, 26, 26);
            g.setColor(Theme.border());
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, 26, 26);
            g.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, 46);
        }
    }

    /** round icon button (optionally a toggle) with a hover fade */
    private static final class IconButton extends JComponent {
        private String icon;
        private final boolean toggle;
        private boolean on, hover;
        private float hv;
        private final java.util.function.Consumer<Boolean> action;

        IconButton(String icon, String tip, boolean toggle, java.util.function.Consumer<Boolean> action) {
            this.icon = icon;
            this.toggle = toggle;
            this.action = action;
            setToolTipText(tip);
            setPreferredSize(new Dimension(36, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Timer t = new Timer(16, null);
            t.addActionListener(e -> {
                float target = hover ? 1f : 0f;
                hv += (target - hv) * 0.35f;
                if (Math.abs(target - hv) < 0.02) {
                    hv = target;
                    t.stop();
                }
                repaint();
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    t.start();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    t.start();
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent e) {
                    if (!contains(e.getPoint()))
                        return;
                    if (IconButton.this.toggle)
                        on = !on;
                    action.accept(on);
                    repaint();
                }
            });
        }

        void setOn(boolean b) {
            on = b;
            repaint();
        }

        void setIcon(String s) {
            icon = s;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = Widgets.quality(g0);
            if (on) {
                g.setColor(Theme.alpha(Theme.accent(), 36));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            } else if (hv > 0) {
                g.setColor(Theme.alpha(Theme.muted(), (int) (36 * hv)));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
            }
            Icons.paint(g, icon, getWidth() / 2.0 - 9, getHeight() / 2.0 - 9, 18,
                    on ? Theme.accent() : Theme.mix(Theme.muted(), Theme.text(), hv));
            g.dispose();
        }
    }

    void showPage(String name) {
        currentPage = name;
        pageTitle.setText(name);
        for (int i = 0; i < PAGES.length; i++)
            if (PAGES[i].equals(name))
                pageSub.setText(SUBTITLES[i]);
        cards.show(cardPanel, name);
        graph.clearHighlight();
        for (int i = 0; i < PAGES.length; i++)
            if (PAGES[i].equals(name))
                badge.set(ICONS[i], BADGE_COLORS[i % BADGE_COLORS.length]);
        fade.play();
    }

    void toggleTheme() {
        FlatAnimatedLafChange.showSnapshot();
        Theme.dark = !Theme.dark;
        Theme.install();
        com.formdev.flatlaf.FlatLaf.updateUI();
        themeBtn.setIcon(Theme.dark ? "sun" : "moon");
        FlatAnimatedLafChange.hideSnapshotWithAnimation();
        SwingUtilities.invokeLater(() -> {
            for (Component c : getRootPane().getComponents())
                SwingUtilities.updateComponentTreeUI(c);
            repaint();
        });
    }

    // ------------------------------------------------------------ search

    private JTextField searchBox() {
        JTextField search = new JTextField();
        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search a user...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        search.putClientProperty(FlatClientProperties.STYLE,
                "arc:999; margin:6,14,6,10; background:$App.surface; borderColor:$App.border; focusedBorderColor:$App.accent");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, Icons.icon("search", 16));
        JPopupMenu pop = new JPopupMenu();
        pop.setFocusable(false);
        search.getDocument().addDocumentListener(new SimpleDocListener(() -> {
            String q = search.getText().trim();
            pop.setVisible(false);
            pop.removeAll();
            if (q.isEmpty())
                return;
            int[] hits = searchHits(q);
            for (int i = 0; i < Math.min(hits.length, 8); i++) {
                int id = hits[i];
                JMenuItem it = new JMenuItem(svc.label(id) + "   \u00b7   " + svc.friendCount(id) + " friends");
                it.addActionListener(e -> {
                    search.setText("");
                    graph.focus(id);
                    openUserModal(id);
                });
                pop.add(it);
            }
            if (hits.length > 8) {
                JMenuItem more = new JMenuItem("+" + (hits.length - 8) + " more, keep typing");
                more.setEnabled(false);
                pop.add(more);
            }
            if (hits.length > 0 && search.isShowing()) {
                pop.show(search, 0, search.getHeight() + 4);
                search.requestFocusInWindow();
            }
        }));
        return search;
    }

    /** name prefix, or an ID number */
    private int[] searchHits(String q) {
        try {
            int n = Integer.parseInt(q);
            if (n >= 0 && n < svc.userCount())
                return new int[] { n };
        } catch (NumberFormatException ignore) {
        }
        return svc.autocomplete(q);
    }

    // ------------------------------------------------------------ pages

    private JPanel overviewPage() {
        JPanel p = page();
        JPanel stats = new JPanel(new MigLayout("insets 0, gap 10", "[grow,fill][grow,fill][grow,fill]"));
        stats.setOpaque(false);
        stats.add(new StatCard("Users", String.valueOf(svc.userCount()), Theme.accent()));
        stats.add(new StatCard("Friendships", String.valueOf(svc.friendEdges().length), Theme.cyan()));
        stats.add(new StatCard("Follows", String.valueOf(svc.followEdges().length), Theme.pink()));
        p.add(stats);
        p.add(label(svc.userCount() > 12 ? "Top 12 users by friends" : "Friends per user"), "gaptop 12");
        BarChart chart = new BarChart();
        Ranked[] r = svc.sortedByFriendCount();
        int shown = Math.min(r.length, 12);
        String[] nm = new String[shown];
        int[] v = new int[shown];
        for (int i = 0; i < shown; i++) {
            nm[i] = svc.label(r[i].id);
            v[i] = r[i].count;
        }
        chart.setData(nm, v);
        JScrollPane sp = new ThemedScroll(chart);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        p.add(sp, "grow, push");
        p.add(label("Tip: click a user on the graph to see details."));
        return p;
    }

    private JPanel usersPage() {
        JPanel p = page();
        JTextField search = new JTextField();
        search.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Filter by name or ID...");
        search.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        ResultView rv = new ResultView("", "ID", "Name", "Friends", "Followers", "Following");
        rv.bar(2);
        rv.table.getColumnModel().getColumn(0).setMaxWidth(70);
        rv.table.getColumnModel().getColumn(2).setPreferredWidth(150);
        for (int id = 0; id < svc.userCount(); id++)
            addUserRow(rv.model, id);
        rv.showTable();
        search.getDocument().addDocumentListener(new SimpleDocListener(() -> {
            String q = search.getText().trim();
            rv.model.setRowCount(0);
            if (q.isEmpty()) {
                for (int id = 0; id < svc.userCount(); id++)
                    addUserRow(rv.model, id);
            } else {
                for (int id : searchHits(q))
                    addUserRow(rv.model, id);
            }
        }));
        rv.table.getSelectionModel().addListSelectionListener(e -> {
            int row = rv.table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0)
                graph.focus((Integer) rv.table.getValueAt(row, 0));
        });
        p.add(search);
        p.add(rv, "grow, push");
        return p;
    }

    private void addUserRow(DefaultTableModel m, int id) {
        if (id < 0)
            return;
        m.addRow(new Object[] { id, svc.nameOf(id), svc.friendCount(id), svc.followerCount(id),
                svc.followingCount(id) });
    }

    private JPanel topPage() {
        JPanel p = page();
        JSpinner k = spinner();
        JButton go = primary("Show top connected");
        ResultView rv = new ResultView("Press <b>Show top connected</b>", "#", "Name", "Friends");
        rv.rank(0);
        rv.bar(2);
        p.add(label("How many users (K)"));
        p.add(k);
        p.add(go);
        p.add(rv, "grow, push");
        go.addActionListener(e -> {
            Ranked[] res = svc.topConnected((Integer) k.getValue());
            fill(rv, res);
            graph.highlight(ids(res), false);
            toast(Toast.Type.SUCCESS, "Top " + res.length + " most connected users");
        });
        return p;
    }

    private JPanel sortPage() {
        JPanel p = page();
        JButton byName = primary("Sort by name");
        JButton byFriends = ghost("Sort by friend count");
        ResultView rv = new ResultView("Choose how to sort", "#", "Name", "Friends");
        rv.rank(0);
        rv.bar(2);
        p.add(byName, "split 2");
        p.add(byFriends);
        p.add(rv, "grow, push");
        byName.addActionListener(e -> {
            fill(rv, svc.sortedByName());
            toast(Toast.Type.INFO, "Sorted by name");
        });
        byFriends.addActionListener(e -> {
            fill(rv, svc.sortedByFriendCount());
            toast(Toast.Type.INFO, "Sorted by friend count");
        });
        return p;
    }

    private JPanel suggestPage() {
        JPanel p = page();
        suggestUser = userBox(0);
        JSpinner k = spinner();
        suggestGo = primary("Show suggestions");
        ResultView rv = new ResultView("Pick a user and press <b>Show suggestions</b>", "#", "Name", "Mutual friends");
        rv.rank(0);
        rv.bar(2);
        p.add(label("User"));
        p.add(suggestUser);
        p.add(label("How many (K)"));
        p.add(k);
        p.add(suggestGo);
        p.add(rv, "grow, push");
        suggestGo.addActionListener(e -> {
            int uid = suggestUser.selectedId();
            if (uid < 0) {
                toast(Toast.Type.ERROR, "Pick a user from the list");
                return;
            }
            String name = svc.label(uid);
            Ranked[] res = svc.suggestFriends(uid, (Integer) k.getValue());
            if (res == null) {
                toast(Toast.Type.ERROR, "Unknown user: " + name);
                return;
            }
            fill(rv, res);
            int[] hl = new int[res.length + 1];
            hl[0] = uid;
            for (int i = 0; i < res.length; i++)
                hl[i + 1] = res[i].id;
            graph.highlight(hl, false);
            if (res.length == 0)
                toast(Toast.Type.WARNING, "No suggestions for " + name);
            else
                toast(Toast.Type.SUCCESS, res.length + " suggestion(s) for " + name);
        });
        return p;
    }

    private JPanel communitiesPage() {
        JPanel p = page();
        JButton go = primary("Find communities");
        ResultView rv = new ResultView("Press <b>Find communities</b>", "Group", "Members");
        rv.group(0);
        p.add(go);
        p.add(rv, "grow, push");
        go.addActionListener(e -> {
            int[][] comps = svc.communities();
            showGroups(rv, comps);
            toast(Toast.Type.SUCCESS, comps.length + " communit" + (comps.length == 1 ? "y" : "ies") + " found");
        });
        return p;
    }

    private JPanel clustersPage() {
        JPanel p = page();
        int min = Math.max(1, svc.communities().length);
        JSpinner k = new JSpinner(
                new SpinnerNumberModel(Math.min(min + 1, svc.userCount()), 1, Math.max(1, svc.userCount()), 1));
        JButton go = primary("Split into clusters");
        ResultView rv = new ResultView("Choose the number of clusters", "Group", "Members");
        rv.group(0);
        p.add(label("Number of clusters (at least " + min + ", at most " + svc.userCount() + ")"));
        p.add(k);
        p.add(go);
        p.add(rv, "grow, push");
        go.addActionListener(e -> {
            try {
                int[][] cl = svc.userClusters((Integer) k.getValue());
                showGroups(rv, cl);
                toast(Toast.Type.SUCCESS, cl.length + " cluster(s)");
            } catch (IllegalArgumentException ex) {
                toast(Toast.Type.ERROR, ex.getMessage());
            }
        });
        return p;
    }

    /** fills the table and colors the graph, one color per group */
    private void showGroups(ResultView rv, int[][] groups) {
        rv.model.setRowCount(0);
        int[] groupOf = new int[svc.userCount()];
        for (int c = 0; c < groups.length; c++) {
            StringBuilder sb = new StringBuilder();
            for (int id : groups[c]) {
                if (sb.length() > 0)
                    sb.append(", ");
                sb.append(svc.label(id));
                if (id >= 0 && id < groupOf.length)
                    groupOf[id] = c;
            }
            rv.model.addRow(new Object[] { "#" + (c + 1) + " (" + groups[c].length + ")", sb.toString() });
        }
        rv.showTable();
        graph.colorGroups(groupOf);
    }

    private JPanel degreesPage() {
        JPanel p = page();
        UserPicker from = userBox(0), to = userBox(svc.userCount() - 1);
        JButton friendsBtn = primary("Find shortest path");
        JButton followBtn = ghost("Follow path (BFS)");
        JLabel summary = big();
        ChipPanel chips = new ChipPanel();
        p.add(label("From"));
        p.add(from);
        p.add(label("To"));
        p.add(to);
        p.add(friendsBtn, "gaptop 6");
        p.add(followBtn);
        p.add(summary, "gaptop 14");
        p.add(chips, "grow, push");
        friendsBtn.addActionListener(e -> {
            if (from.selectedId() < 0 || to.selectedId() < 0) {
                toast(Toast.Type.ERROR, "Pick both users from the list");
                return;
            }
            showPath(svc.friendPath(from.selectedId(), to.selectedId()), summary, chips, "friendships");
        });
        followBtn.addActionListener(e -> {
            if (from.selectedId() < 0 || to.selectedId() < 0) {
                toast(Toast.Type.ERROR, "Pick both users from the list");
                return;
            }
            showPath(svc.followPath(from.selectedId(), to.selectedId()), summary, chips, "follows");
        });
        return p;
    }

    private void showPath(int[] path, JLabel summary, ChipPanel chips, String kind) {
        if (path == null || path.length == 0) {
            summary.setText("Not connected");
            chips.setItems(null, true);
            graph.clearHighlight();
            toast(Toast.Type.WARNING, "No path through " + kind);
            return;
        }
        int steps = path.length - 1;
        summary.setText(steps + (steps == 1 ? " step" : " steps"));
        chips.setItems(labels(path), true);
        graph.highlight(path, true);
        toast(Toast.Type.SUCCESS, steps + " step(s) through " + kind);
    }

    private JPanel strongestPage() {
        JPanel p = page();
        UserPicker from = userBox(0), to = userBox(svc.userCount() - 1);
        JButton go = primary("Find strongest path");
        JLabel summary = big();
        JLabel detail = new JLabel(" ");
        detail.putClientProperty(FlatClientProperties.STYLE, "foreground:$App.muted");
        ChipPanel chips = new ChipPanel();
        p.add(label("From (follower)"));
        p.add(from);
        p.add(label("To"));
        p.add(to);
        p.add(go, "gaptop 6");
        p.add(summary, "gaptop 14");
        p.add(detail);
        p.add(chips, "grow, push");
        go.addActionListener(e -> {
            if (from.selectedId() < 0 || to.selectedId() < 0) {
                toast(Toast.Type.ERROR, "Pick both users from the list");
                return;
            }
            NetworkService.StrongPath sp = svc.strongestFollowPath(from.selectedId(), to.selectedId());
            if (sp == null || !sp.found) {
                summary.setText("No path");
                detail.setText(" ");
                chips.setItems(null, true);
                graph.clearHighlight();
                toast(Toast.Type.WARNING, "No follow path between them");
                return;
            }
            summary.setText(sp.hops + (sp.hops == 1 ? " hop" : " hops"));
            detail.setText(String.format("Total cost %.3f  (lower = stronger)", sp.totalCost));
            chips.setItems(labels(sp.users), true);
            graph.highlight(sp.users, true);
            toast(Toast.Type.SUCCESS, "Strongest path: " + sp.hops + " hop(s)");
        });
        return p;
    }

    private JPanel reachPage() {
        JPanel p = page();
        reachUser = userBox(0);
        reachGo = primary("Show reachable users");
        ResultView rv = new ResultView("Pick a user and press <b>Show reachable users</b>", "#", "Name");
        rv.rank(0);
        p.add(label("User"));
        p.add(reachUser);
        p.add(reachGo);
        p.add(rv, "grow, push");
        reachGo.addActionListener(e -> {
            int uid = reachUser.selectedId();
            if (uid < 0) {
                toast(Toast.Type.ERROR, "Pick a user from the list");
                return;
            }
            String name = svc.label(uid);
            int[] res = svc.reachableUsers(uid);
            if (res == null) {
                toast(Toast.Type.ERROR, "Unknown user: " + name);
                return;
            }
            rv.model.setRowCount(0);
            for (int i = 0; i < res.length; i++)
                rv.model.addRow(new Object[] { i + 1, svc.label(res[i]) });
            rv.showTable();
            int[] hl = new int[res.length + 1];
            hl[0] = uid;
            for (int i = 0; i < res.length; i++)
                hl[i + 1] = res[i];
            graph.highlight(hl, false);
            toast(res.length == 0 ? Toast.Type.WARNING : Toast.Type.SUCCESS,
                    name + " can reach " + res.length + " user(s)");
        });
        return p;
    }

    // ------------------------------------------------------- user modal

    void openUserModal(int id) {
        if (ModalDialog.isIdExist("user"))
            return;
        String name = svc.nameOf(id);
        int[] fr = svc.friendsOf(id);

        JPanel body = new JPanel(
                new MigLayout("wrap 3, insets 10 16 16 16, gap 16 4", "[grow,fill][grow,fill][grow,fill]"));
        body.setOpaque(false);
        JPanel head = new JPanel(new MigLayout("insets 0, gap 14", "[][grow]"));
        head.setOpaque(false);
        head.add(new Avatar(name));
        JPanel who = new JPanel(new MigLayout("insets 0, wrap, gap 0"));
        who.setOpaque(false);
        JLabel nm = new JLabel(name);
        nm.putClientProperty(FlatClientProperties.STYLE, "font:bold +8");
        JLabel idl = new JLabel("ID: " + id);
        idl.putClientProperty(FlatClientProperties.STYLE, "foreground:$App.muted");
        who.add(nm);
        who.add(idl);
        head.add(who);
        body.add(head, "span 3, gapbottom 8");
        body.add(bigNumber(svc.friendCount(id), "Friends"));
        body.add(bigNumber(svc.followerCount(id), "Followers"));
        body.add(bigNumber(svc.followingCount(id), "Following"));
        body.add(label("Friends"), "span 3, gaptop 10");
        ChipPanel chips = new ChipPanel();
        chips.setItems(fr == null ? new String[0] : labels(fr), false);
        chips.setPreferredSize(new Dimension(380, fr == null || fr.length < 4 ? 36 : 80));
        body.add(chips, "span 3, growx");
        JButton sug = primary("Suggest friends");
        JButton rch = ghost("Who can they reach");
        sug.addActionListener(e -> {
            ModalDialog.closeModal("user");
            showPage(PAGES[4]);
            suggestUser.setSelected(id);
            suggestGo.doClick();
        });
        rch.addActionListener(e -> {
            ModalDialog.closeModal("user");
            showPage(PAGES[9]);
            reachUser.setSelected(id);
            reachGo.doClick();
        });
        body.add(sug, "span 3, split 2, gaptop 12");
        body.add(rch);

        ModalDialog.showModal(this, new SimpleModalBorder(body, "User details", SimpleModalBorder.DEFAULT_OPTION,
                (controller, action) -> {
                }), "user");
    }

    private JComponent bigNumber(int value, String caption) {
        JPanel p = new JPanel(new MigLayout("insets 10, wrap, gap 0", "[center,grow]"));
        p.setOpaque(false);
        JLabel v = new JLabel(String.valueOf(value));
        v.putClientProperty(FlatClientProperties.STYLE, "font:bold +12");
        JLabel c = new JLabel(caption);
        c.putClientProperty(FlatClientProperties.STYLE, "foreground:$App.muted");
        p.add(v);
        p.add(c);
        return p;
    }

    // ---------------------------------------------------------- helpers

    private void toast(Toast.Type type, String message) {
        Toast.show(this, type, message, ToastLocation.BOTTOM_TRAILING);
    }

    private JPanel page() {
        JPanel p = new JPanel(new MigLayout("insets 0, wrap, gap 8", "[grow,fill]"));
        p.setOpaque(false);
        return p;
    }

    private JLabel label(String s) {
        JLabel l = new JLabel(s);
        l.putClientProperty(FlatClientProperties.STYLE, "font:-1; foreground:$App.muted");
        return l;
    }

    private JLabel big() {
        JLabel l = new JLabel(" ");
        l.putClientProperty(FlatClientProperties.STYLE, "font:bold +5");
        return l;
    }

    private JButton primary(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, Theme.PRIMARY);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton ghost(String text) {
        JButton b = new JButton(text);
        b.putClientProperty(FlatClientProperties.STYLE, Theme.GHOST);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JSpinner spinner() {
        return new JSpinner(new SpinnerNumberModel(3, 1, Math.max(1, svc.userCount()), 1));
    }

    private UserPicker userBox(int initial) {
        return new UserPicker(svc, initial);
    }

    private void fill(ResultView rv, Ranked[] list) {
        rv.model.setRowCount(0);
        for (int i = 0; i < list.length; i++)
            rv.model.addRow(new Object[] { i + 1, svc.label(list[i].id), list[i].count });
        rv.showTable();
    }

    private int[] ids(Ranked[] list) {
        int[] a = new int[list.length];
        for (int i = 0; i < list.length; i++)
            a[i] = list[i].id;
        return a;
    }

    private String[] labels(int[] ids) {
        String[] a = new String[ids.length];
        for (int i = 0; i < ids.length; i++)
            a[i] = svc.label(ids[i]);
        return a;
    }

    // ----------------------------------------------------------- drawer

    private static class AppDrawer extends SimpleDrawerBuilder {
        AppDrawer(App app) {
            super(menu(app));
        }

        private static MenuOption menu(App app) {
            MenuOption o = new MenuOption() {
                @Override
                public Icon buildMenuIcon(String path, float scale) {
                    return Icons.icon(path.startsWith("/") ? path.substring(1) : path, 18);
                }
            };
            o.setBaseIconPath("");
            o.setMenus(new raven.modal.drawer.item.MenuItem[] {
                    new Item.Label("NETWORK"),
                    new Item(PAGES[0], ICONS[0]),
                    new Item(PAGES[1], ICONS[1]),
                    new Item.Label("ANALYTICS"),
                    new Item(PAGES[2], ICONS[2]),
                    new Item(PAGES[3], ICONS[3]),
                    new Item(PAGES[4], ICONS[4]),
                    new Item(PAGES[5], ICONS[5]),
                    new Item(PAGES[6], ICONS[6]),
                    new Item.Label("PATHS"),
                    new Item(PAGES[7], ICONS[7]),
                    new Item(PAGES[8], ICONS[8]),
                    new Item(PAGES[9], ICONS[9]),
            });
            o.addMenuEvent((action, index) -> {
                String n = action.getItem().getName();
                for (String page : PAGES)
                    if (page.equals(n))
                        app.showPage(n);
            });
            return o;
        }

        @Override
        public int getOpenDrawerAt() {
            return 700;
        }

        @Override
        public boolean openDrawerAtScale() {
            return false;
        }

        @Override
        public AbstractMenuElement createFooter() {
            return new SimpleFooter(getSimpleFooterData());
        }

        @Override
        public SimpleHeaderData getSimpleHeaderData() {
            return new SimpleHeaderData().setTitle("SocialNet").setDescription("Network Analyzer");
        }

        @Override
        public SimpleFooterData getSimpleFooterData() {
            return new SimpleFooterData().setTitle("ELE331 · Team 1").setDescription("Social Network Analyzer");
        }
    }

    // ------------------------------------------------------------- main

    /** run: java -cp "bin;lib/*" UI.App [data folder] (default folder: Data) */
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : "Data";
        NetworkService svc = new NetworkService(Model.NetworkDataLoader.load(dir));
        Theme.install();
        EventQueue.invokeLater(() -> new App(svc).setVisible(true));
    }
}