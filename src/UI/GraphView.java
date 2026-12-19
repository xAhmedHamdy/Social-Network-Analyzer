package UI;

import Service.NetworkService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.*;

/**
 * Full-window interactive graph: drag nodes, scroll to zoom, drag the
 * background,
 * minimap, animated intro / hover / paths. The layout is a small physics
 * simulation (only for the picture). It draws what the NetworkService gives
 * and computes nothing about the network.
 */
public final class GraphView extends JComponent {

    public interface NodeClick {
        void clicked(int id);
    }

    private final NetworkService svc;
    private final int n;
    private final int[][] friendEdges, followEdges;
    private final int[] friends, followers, following;

    // layout (world coordinates, centered on 0,0)
    private final double[] x, y, vx, vy;
    private double alpha = 1;
    private final Timer sim;
    private final Timer anim;

    // camera (screen = center + t + world * scale)
    private double scale = 1, tx = 0, ty = 0;
    private double tScale = 1, tTx = 0, tTy = 0;
    private boolean camTween = false, fitPending = true;
    private int padL = 0, padR = 0, padT = 70, padB = 40;

    // state
    private final boolean[] hi;
    private final double[] hoverAnim;
    private int[] hiPath = new int[0];
    private boolean chain, dim;
    private int[] group;
    private boolean singleCommunity;
    private final String[] shown; // name, or "name #id" when several users share the name
    private int[] baseGroup; // communities from the service, used as the default coloring
    private int selected = -1, hover = -1;
    private boolean showFollows, showWeights, showLabels = true;
    private double pathProgress = 1, phase = 0, intro = 0, flow = 0;
    private NodeClick listener;

    // mouse
    private int dragNode = -1, lastX, lastY, pressX, pressY;
    private boolean moved, miniDrag;

    // minimap geometry (filled while painting)
    private final Rectangle mini = new Rectangle();
    private double miniScale, miniOx, miniOy;

    static final double MIN_SCALE = 0.03, MAX_SCALE = 4;

    // what is visible right now (world coordinates) + level of detail
    private double vx0, vy0, vx1, vy1;
    private boolean lod; // many users and zoomed out: draw cheap dots and thin lines

    private boolean inView(double px, double py) {
        return px >= vx0 && px <= vx1 && py >= vy0 && py <= vy1;
    }

    private boolean segVisible(int a, int b) {
        return Math.max(x[a], x[b]) >= vx0 && Math.min(x[a], x[b]) <= vx1
                && Math.max(y[a], y[b]) >= vy0 && Math.min(y[a], y[b]) <= vy1;
    }

    private void updateView() {
        int w = getWidth(), h = getHeight();
        double m = 60 / scale;
        vx0 = (0 - w / 2.0 - tx) / scale - m;
        vx1 = (w - w / 2.0 - tx) / scale + m;
        vy0 = (0 - h / 2.0 - ty) / scale - m;
        vy1 = (h - h / 2.0 - ty) / scale + m;
        lod = n > 150 && scale < 0.55;
    }

    /**
     * zoom in (f > 1) or out (f < 1) around the middle of the free area, smoothly
     */
    public void zoomBy(double f) {
        double ns = Math.max(MIN_SCALE, Math.min(MAX_SCALE, (camTween ? tScale : scale) * f));
        double cx = padL + (getWidth() - padL - padR) / 2.0 - getWidth() / 2.0;
        double cy = padT + (getHeight() - padT - padB) / 2.0 - getHeight() / 2.0;
        double wx = (cx - tx) / scale, wy = (cy - ty) / scale;
        tScale = ns;
        tTx = cx - wx * ns;
        tTy = cy - wy * ns;
        camTween = true;
        kick();
    }

    int zoomPercent() {
        return (int) Math.round(scale * 100);
    }

    public GraphView(NetworkService svc) {
        this.svc = svc;
        this.n = svc.userCount();
        this.friendEdges = svc.friendEdges();
        this.followEdges = svc.followEdges();
        friends = new int[n];
        followers = new int[n];
        following = new int[n];
        for (int i = 0; i < n; i++) {
            friends[i] = svc.friendCount(i);
            followers[i] = svc.followerCount(i);
            following[i] = svc.followingCount(i);
        }
        baseGroup = new int[n];
        int[][] comps = svc.communities();
        for (int c = 0; c < comps.length; c++)
            for (int id : comps[c])
                if (id >= 0 && id < n)
                    baseGroup[id] = c;
        singleCommunity = comps.length <= 1;
        showFollows = n <= 60; // thousands of arrows hide everything: off by default for big networks
        shown = new String[n];
        java.util.HashMap<String, Integer> seen = new java.util.HashMap<>();
        for (int i = 0; i < n; i++)
            seen.merge(svc.nameOf(i).toLowerCase(), 1, Integer::sum);
        for (int i = 0; i < n; i++) {
            String nm = svc.nameOf(i);
            shown[i] = seen.get(nm.toLowerCase()) > 1 ? nm + " #" + i : nm; // same name -> show the id too
        }
        hi = new boolean[n];
        hoverAnim = new double[n];
        x = new double[n];
        y = new double[n];
        vx = new double[n];
        vy = new double[n];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / Math.max(1, n);
            double r = 60 + 22 * Math.sqrt(n);
            x[i] = r * Math.cos(a) + 25 * Math.sin(i * 7.3);
            y[i] = r * Math.sin(a) + 25 * Math.cos(i * 5.1);
        }
        sim = new Timer(16, e -> {
            tick();
            repaint();
            if (alpha < 0.015)
                ((Timer) e.getSource()).stop();
        });
        anim = new Timer(20, e -> animate());
        int settle = n <= 200 ? 400 : 450; // big graphs settle with fewer steps
        for (int i = 0; i < settle; i++)
            tick(); // settle before the first paint
        anim.start(); // intro animation

        MouseAdapter m = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pressX = lastX = e.getX();
                pressY = lastY = e.getY();
                moved = false;
                if (mini.contains(e.getPoint()) && n > 0) {
                    miniDrag = true;
                    centerOnMini(e.getX(), e.getY());
                    return;
                }
                dragNode = nodeAt(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (miniDrag) {
                    centerOnMini(e.getX(), e.getY());
                    return;
                }
                if (Math.hypot(e.getX() - pressX, e.getY() - pressY) > 4)
                    moved = true;
                if (!moved)
                    return;
                camTween = false;
                if (dragNode >= 0) {
                    x[dragNode] = (e.getX() - getWidth() / 2.0 - tx) / scale;
                    y[dragNode] = (e.getY() - getHeight() / 2.0 - ty) / scale;
                    vx[dragNode] = 0;
                    vy[dragNode] = 0;
                    alpha = Math.max(alpha, 0.35);
                    if (!sim.isRunning())
                        sim.start();
                } else {
                    tx += e.getX() - lastX;
                    ty += e.getY() - lastY;
                }
                lastX = e.getX();
                lastY = e.getY();
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!moved && !miniDrag) {
                    int i = nodeAt(e.getX(), e.getY());
                    if (i >= 0) {
                        selected = i;
                        repaint();
                        if (listener != null)
                            listener.clicked(i);
                    } else if (e.getClickCount() == 2) {
                        fit(true);
                    }
                }
                dragNode = -1;
                miniDrag = false;
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int i = mini.contains(e.getPoint()) ? -1 : nodeAt(e.getX(), e.getY());
                if (i != hover) {
                    hover = i;
                    setCursor(Cursor.getPredefinedCursor(i >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    kick();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = -1;
                kick();
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                camTween = false;
                double f = Math.pow(1.12, -e.getPreciseWheelRotation());
                double ns = Math.max(MIN_SCALE, Math.min(MAX_SCALE, scale * f));
                double wx = (e.getX() - getWidth() / 2.0 - tx) / scale;
                double wy = (e.getY() - getHeight() / 2.0 - ty) / scale;
                scale = ns;
                tx = e.getX() - getWidth() / 2.0 - wx * scale;
                ty = e.getY() - getHeight() / 2.0 - wy * scale;
                repaint();
            }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
        addMouseWheelListener(m);
    }

    // ----------------------------------------------------------------- API

    public void setNodeClickListener(NodeClick l) {
        listener = l;
    }

    public boolean isShowFollows() {
        return showFollows;
    }

    public void setShowFollows(boolean b) {
        showFollows = b;
        repaint();
    }

    public void setShowWeights(boolean b) {
        showWeights = b;
        repaint();
    }

    public void setShowLabels(boolean b) {
        showLabels = b;
        repaint();
    }

    void select(int id) {
        selected = id;
        repaint();
    }

    /** space covered by floating panels; the graph re-centers in the free area */
    public void setPadding(int left, int right) {
        padL = left;
        padR = right;
        fit(true);
    }

    public void shake() {
        alpha = 0.7;
        if (!sim.isRunning())
            sim.start();
    }

    /** smoothly centers the camera on a user */
    public void focus(int id) {
        if (id < 0 || id >= n)
            return;
        selected = id;
        tScale = Math.max(scale, 1.3);
        tTx = (padL + (getWidth() - padL - padR) / 2.0 - getWidth() / 2.0) - x[id] * tScale;
        tTy = (padT + (getHeight() - padT - padB) / 2.0 - getHeight() / 2.0) - y[id] * tScale;
        camTween = true;
        kick();
    }

    public void clearHighlight() {
        for (int i = 0; i < n; i++)
            hi[i] = false;
        hiPath = new int[0];
        chain = false;
        dim = false;
        group = null;
        repaint();
    }

    /** mark users (by id); if asPath, also draw the chain between them in order */
    public void highlight(int[] ids, boolean asPath) {
        clearHighlight();
        hiPath = new int[ids.length];
        for (int i = 0; i < ids.length; i++) {
            int id = ids[i];
            hiPath[i] = id;
            if (id >= 0 && id < n)
                hi[id] = true;
        }
        chain = asPath;
        dim = ids.length > 0;
        pathProgress = asPath ? 0 : 1;
        kick();
    }

    /** one color per group (communities / clusters) */
    public void colorGroups(int[] groupOf) {
        clearHighlight();
        group = groupOf;
        repaint();
    }

    public void fit(boolean animated) {
        if (n == 0 || getWidth() == 0) {
            fitPending = true;
            return;
        }
        double minX = 1e9, maxX = -1e9, minY = 1e9, maxY = -1e9;
        if (n > 100) { // ignore the few far-away stragglers so the crowd fills the screen
            double[] sx = x.clone(), sy = y.clone();
            java.util.Arrays.sort(sx);
            java.util.Arrays.sort(sy);
            int lo = (int) (n * 0.03), hi2 = n - 1 - lo;
            minX = sx[lo];
            maxX = sx[hi2];
            minY = sy[lo];
            maxY = sy[hi2];
        } else {
            for (int i = 0; i < n; i++) {
                minX = Math.min(minX, x[i]);
                maxX = Math.max(maxX, x[i]);
                minY = Math.min(minY, y[i]);
                maxY = Math.max(maxY, y[i]);
            }
        }
        double uw = getWidth() - padL - padR, uh = getHeight() - padT - padB;
        double w = maxX - minX + 150, h = maxY - minY + 150;
        double s = Math.max(MIN_SCALE, Math.min(2.0, Math.min(uw / w, uh / h)));
        double nTx = (padL + uw / 2.0 - getWidth() / 2.0) - (minX + maxX) / 2 * s;
        double nTy = (padT + uh / 2.0 - getHeight() / 2.0) - (minY + maxY) / 2 * s;
        fitPending = false;
        if (animated) {
            tScale = s;
            tTx = nTx;
            tTy = nTy;
            camTween = true;
            kick();
        } else {
            scale = s;
            tx = nTx;
            ty = nTy;
            camTween = false;
        }
        repaint();
    }

    // ------------------------------------------------------------ animation

    private void kick() {
        if (!anim.isRunning())
            anim.start();
    }

    private int maxFriendsCache = -1;

    private int maxFriends() {
        if (maxFriendsCache < 0) {
            int m = 1;
            for (int f : friends)
                m = Math.max(m, f);
            maxFriendsCache = m;
        }
        return maxFriendsCache;
    }

    private int maxStrengthCache = -1;

    private int maxStrength() {
        if (maxStrengthCache < 0) {
            int m = 1;
            for (int[] e : friendEdges)
                if (e.length > 2)
                    m = Math.max(m, e[2]);
            maxStrengthCache = m;
        }
        return maxStrengthCache;
    }

    private void animate() {
        boolean busy = false;
        if (intro < 1) {
            intro = Math.min(1, intro + 0.018);
            busy = true;
        }
        for (int i = 0; i < n; i++) {
            double target = i == hover ? 1 : 0;
            double d = target - hoverAnim[i];
            if (n > 300)
                hoverAnim[i] = target; // big graphs: no easing, one cheap repaint
            else if (Math.abs(d) > 0.01) {
                hoverAnim[i] += d * 0.28;
                busy = true;
            } else
                hoverAnim[i] = target;
        }
        if (camTween) {
            scale += (tScale - scale) * 0.16;
            tx += (tTx - tx) * 0.16;
            ty += (tTy - ty) * 0.16;
            if (Math.abs(tScale - scale) < 0.002 && Math.abs(tTx - tx) < 0.4 && Math.abs(tTy - ty) < 0.4)
                camTween = false;
            busy = true;
        }
        if (pathProgress < 1) {
            pathProgress = Math.min(1, pathProgress + 0.03);
            busy = true;
        }
        if (n <= 300 && !lod) {
            flow = (flow + 0.006) % 1000; // dots only move while something else animates
        }
        if (dim)
            phase += 0.018;
        repaint();
        if (!busy)
            anim.stop();
    }

    // -------------------------------------------------------------- layout

    private void repel(int i, int j, double[] fx, double[] fy) {
        double dx = x[i] - x[j], dy = y[i] - y[j];
        double d2 = dx * dx + dy * dy + 0.5;
        double d = Math.sqrt(d2);
        double f = 11000 / d2;
        fx[i] += dx / d * f;
        fy[i] += dy / d * f;
        fx[j] -= dx / d * f;
        fy[j] -= dy / d * f;
    }

    private void tick() {
        double[] fx = new double[n], fy = new double[n];
        if (n <= 200) {
            for (int i = 0; i < n; i++)
                for (int j = i + 1; j < n; j++)
                    repel(i, j, fx, fy);
        } else { // big network: only users in neighbouring grid cells push each other
            final double cell = 240;
            java.util.HashMap<Long, java.util.ArrayList<Integer>> grid = new java.util.HashMap<>();
            for (int i = 0; i < n; i++) {
                long key = (((long) Math.floor(x[i] / cell)) << 32) ^ (((long) Math.floor(y[i] / cell)) & 0xffffffffL);
                grid.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(i);
            }
            for (int i = 0; i < n; i++) {
                long cx = (long) Math.floor(x[i] / cell), cy = (long) Math.floor(y[i] / cell);
                for (long ox = -1; ox <= 1; ox++)
                    for (long oy = -1; oy <= 1; oy++) {
                        java.util.ArrayList<Integer> l = grid.get(((cx + ox) << 32) ^ ((cy + oy) & 0xffffffffL));
                        if (l == null)
                            continue;
                        for (int j : l)
                            if (j > i)
                                repel(i, j, fx, fy);
                    }
            }
        }
        for (int[] e : friendEdges) {
            int a = e[0], b = e[1];
            int s = e.length > 2 ? e[2] : 1;
            double len = 135 - Math.min(s, 20) * 3.0;
            double dx = x[b] - x[a], dy = y[b] - y[a];
            double d = Math.sqrt(dx * dx + dy * dy) + 0.01;
            double f = (d - len) * 0.035;
            fx[a] += dx / d * f;
            fy[a] += dy / d * f;
            fx[b] -= dx / d * f;
            fy[b] -= dy / d * f;
        }
        for (int i = 0; i < n; i++) {
            double grav = n > 200 ? 0.012 * 200.0 / n : 0.012; // big networks need more room
            fx[i] -= x[i] * grav;
            fy[i] -= y[i] * grav;
            if (i == dragNode)
                continue;
            vx[i] = (vx[i] + fx[i] * alpha) * 0.8;
            vy[i] = (vy[i] + fy[i] * alpha) * 0.8;
            x[i] += vx[i];
            y[i] += vy[i];
        }
        alpha *= 0.992;
    }

    private double radius(int i) {
        return (16 + Math.min(friends[i], 10) * 2.0) * (n > 200 ? 0.55 : 1);
    } // smaller nodes in big networks

    private Color nodeColor(int i) {
        return Theme.GROUPS[(group == null && singleCommunity ? i : cur()[i]) % Theme.GROUPS.length];
    }

    private int[] cur() {
        return group != null ? group : baseGroup;
    }

    private double introScale(int i) {
        double t = Math.max(0, Math.min(1, intro * 1.7 - Math.min(0.5, i * 0.07))); // the delay is capped so user 900
                                                                                    // still appears
        return 1 - Math.pow(1 - t, 3);
    }

    private int nodeAt(int mx, int my) {
        double wx = (mx - getWidth() / 2.0 - tx) / scale, wy = (my - getHeight() / 2.0 - ty) / scale;
        for (int i = n - 1; i >= 0; i--) {
            double ddx = x[i] - wx, ddy = y[i] - wy, rad = Math.max(radius(i) + 3, lod ? 6 / scale : 0);
            if (Math.abs(ddx) <= rad && Math.abs(ddy) <= rad && ddx * ddx + ddy * ddy <= rad * rad)
                return i;
        }
        return -1;
    }

    private void centerOnMini(int mx, int my) {
        double wx = (mx - miniOx) / miniScale, wy = (my - miniOy) / miniScale;
        tx = (padL + (getWidth() - padL - padR) / 2.0 - getWidth() / 2.0) - wx * scale;
        ty = (padT + (getHeight() - padT - padB) / 2.0 - getHeight() / 2.0) - wy * scale;
        camTween = false;
        repaint();
    }

    // ------------------------------------------------------------ painting

    @Override
    protected void paintComponent(Graphics g0) {
        if (fitPending && getWidth() > 0)
            fit(false);
        Graphics2D g = Widgets.quality(g0);
        int w = getWidth(), h = getHeight();
        paintBackground(g, w, h);

        updateView();
        AffineTransform screen = g.getTransform();
        if (n > 300 && pathProgress >= 1 && w > 0 && h > 0) {
            paintLayered(g, w, h, screen);
        } else {
            g.translate(w / 2.0 + tx, h / 2.0 + ty);
            g.scale(scale, scale);
            drawEdges(g);
            drawNodes(g);
            g.setTransform(screen);
        }

        drawOverlay(g, w, h);
        g.dispose();
    }

    // ---- big networks: the whole scene is drawn into an image; hover / zoom reuse
    // it
    private java.awt.image.BufferedImage layer;
    private double lScale, lTx, lTy;
    private long lSig;
    private boolean layerWant, renderingLayer, overlayMode;
    private final Timer layerTimer = new Timer(90, e -> {
        layerWant = true;
        repaint();
    });
    {
        layerTimer.setRepeats(false);
    }

    private long sceneSig(int w, int h) {
        long hs = w * 31L + h;
        hs = hs * 31 + Double.doubleToLongBits(intro);
        for (int i = 0; i < n; i++) {
            hs = hs * 31 + Double.doubleToLongBits(x[i]);
            hs = hs * 31 + Double.doubleToLongBits(y[i]);
            if (hi[i])
                hs = hs * 31 + i + 7;
        }
        hs = hs * 31 + selected;
        hs = hs * 31 + System.identityHashCode(cur());
        hs = hs * 31 + (dim ? 1 : 0) + (chain ? 2 : 0) + (Theme.dark ? 4 : 0) + (showLabels ? 8 : 0)
                + (showFollows ? 16 : 0) + (showWeights ? 32 : 0) + (singleCommunity ? 64 : 0);
        return hs;
    }

    private void paintLayered(Graphics2D g, int w, int h, AffineTransform screen) {
        long sig = sceneSig(w, h);
        boolean camSame = layer != null && scale == lScale && tx == lTx && ty == lTy;
        boolean needRender = layer == null || layer.getWidth() != w || layer.getHeight() != h || sig != lSig
                || (!camSame && layerWant);
        if (needRender) {
            if (layer == null || layer.getWidth() != w || layer.getHeight() != h)
                layer = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D lg = layer.createGraphics();
            lg.setComposite(AlphaComposite.Clear);
            lg.fillRect(0, 0, w, h);
            lg.setComposite(AlphaComposite.SrcOver);
            lg.setRenderingHints(g.getRenderingHints());
            lg.translate(w / 2.0 + tx, h / 2.0 + ty);
            lg.scale(scale, scale);
            renderingLayer = true;
            try {
                drawEdges(lg);
                drawNodes(lg);
            } finally {
                renderingLayer = false;
            }
            lg.dispose();
            lSig = sig;
            lScale = scale;
            lTx = tx;
            lTy = ty;
            layerWant = false;
            g.drawImage(layer, 0, 0, null);
        } else if (camSame) {
            g.drawImage(layer, 0, 0, null);
        } else { // camera moving: stretch the old picture, sharpen when it stops
            double f = scale / lScale;
            g.translate(w / 2.0 + tx, h / 2.0 + ty);
            g.scale(f, f);
            g.translate(-(w / 2.0 + lTx), -(h / 2.0 + lTy));
            g.drawImage(layer, 0, 0, null);
            g.setTransform(screen);
            layerTimer.restart();
        }
        if (hover >= 0 && (camSame || needRender)) { // hovered user + its friendships on top
            g.translate(w / 2.0 + tx, h / 2.0 + ty);
            g.scale(scale, scale);
            drawHoverEdges(g);
            overlayMode = true;
            try {
                drawNodes(g);
            } finally {
                overlayMode = false;
            }
            g.setTransform(screen);
        }
    }

    private void drawHoverEdges(Graphics2D g) {
        if (lod)
            return;
        int maxS = maxStrength();
        for (int[] e : friendEdges) {
            if (e[0] != hover && e[1] != hover)
                continue;
            int a = e[0], b = e[1], st = e.length > 2 ? e[2] : 1;
            if (!segVisible(a, b))
                continue;
            double dx = x[b] - x[a], dy = y[b] - y[a], d = Math.sqrt(dx * dx + dy * dy) + 0.001;
            double qx = (x[a] + x[b]) / 2 - dy / d * d * 0.12, qy = (y[a] + y[b]) / 2 + dx / d * d * 0.12;
            g.setStroke(
                    new BasicStroke((float) (1.4 + 2.2 * st / maxS), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Theme.alpha(Theme.accent(), 230));
            g.draw(new QuadCurve2D.Double(x[a], y[a], qx, qy, x[b], y[b]));
        }
    }

    private java.awt.image.BufferedImage bgImg;
    private String bgKey = "";

    /**
     * the radar background only changes with size / camera / theme, so it is drawn
     * into an image once
     */
    private void paintBackground(Graphics2D g, int w, int h) {
        String key = w + "x" + h + "|" + tx + "|" + ty + "|" + scale + "|" + Theme.dark;
        if (bgImg == null || bgImg.getWidth() != w || bgImg.getHeight() != h || !key.equals(bgKey)) {
            if (bgImg == null || bgImg.getWidth() != w || bgImg.getHeight() != h)
                bgImg = new java.awt.image.BufferedImage(Math.max(1, w), Math.max(1, h),
                        java.awt.image.BufferedImage.TYPE_INT_RGB);
            Graphics2D bg = bgImg.createGraphics();
            bg.setRenderingHints(g.getRenderingHints());
            drawBackground(bg, w, h);
            bg.dispose();
            bgKey = key;
        }
        g.drawImage(bgImg, 0, 0, null);
    }

    private void drawBackground(Graphics2D g, int w, int h) {
        g.setColor(Theme.dark ? new Color(0x0d1119) : new Color(0xf6f7fb));
        g.fillRect(0, 0, w, h);
        // radar rings around the middle of the network
        double cx = w / 2.0 + tx, cy = h / 2.0 + ty;
        g.setStroke(new BasicStroke(1f));
        for (int k = 1; k <= 9; k++) {
            double r = k * 95 * scale;
            g.setColor(Theme.alpha(Theme.muted(), Math.max(6, (Theme.dark ? 40 : 46) - k * 4)));
            g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        }
        g.setColor(Theme.alpha(Theme.muted(), Theme.dark ? 22 : 28));
        g.draw(new Line2D.Double(cx, 0, cx, h));
        g.draw(new Line2D.Double(0, cy, w, cy));
        g.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) (260 * scale),
                new float[] { 0f, 1f },
                new Color[] { Theme.alpha(Theme.accent(), Theme.dark ? 38 : 22), Theme.alpha(Theme.accent(), 0) }));
        g.fill(new Ellipse2D.Double(cx - 260 * scale, cy - 260 * scale, 520 * scale, 520 * scale));
    }

    /** soft bubble behind every group of users */
    private void drawBlobs(Graphics2D g) {
        if (lod || n > 300)
            return; // too many users for bubbles
        if (group == null && singleCommunity)
            return; // one big group = no bubbles needed
        int[] gr = cur();
        long sig = blobSignature(gr);
        if (sig != blobSig || blobAreas == null) {
            blobSig = sig;
            buildBlobs(gr);
        }
        g.setStroke(BLOB_STROKE);
        for (int k = 0; k < blobAreas.size(); k++) {
            Color c = blobColors.get(k);
            g.setColor(Theme.alpha(c, dim ? 10 : (Theme.dark ? 30 : 34)));
            g.fill(blobAreas.get(k));
            g.setColor(Theme.alpha(c, dim ? 30 : 110));
            g.draw(blobAreas.get(k));
        }
    }

    private static final BasicStroke BLOB_STROKE = new BasicStroke(1.4f, BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND, 1f, new float[] { 6f, 6f }, 0f);
    private java.util.ArrayList<java.awt.geom.Area> blobAreas;
    private java.util.ArrayList<Color> blobColors;
    private long blobSig = Long.MIN_VALUE;

    /** changes only when a user moved, the intro grew, or the grouping changed */
    private long blobSignature(int[] gr) {
        long h = System.identityHashCode(gr);
        h = h * 31 + Double.doubleToLongBits(intro);
        for (int i = 0; i < n; i++) {
            h = h * 31 + Double.doubleToLongBits(x[i]);
            h = h * 31 + Double.doubleToLongBits(y[i]);
            h = h * 31 + gr[i];
        }
        return h;
    }

    private void buildBlobs(int[] gr) {
        blobAreas = new java.util.ArrayList<>();
        blobColors = new java.util.ArrayList<>();
        int groups = 0;
        for (int v : gr)
            groups = Math.max(groups, v + 1);
        for (int k = 0; k < groups; k++) {
            java.awt.geom.Area area = new java.awt.geom.Area();
            int count = 0;
            for (int i = 0; i < n; i++)
                if (gr[i] == k) {
                    double rr = radius(i) + 40 * introScale(i);
                    area.add(new java.awt.geom.Area(new Ellipse2D.Double(x[i] - rr, y[i] - rr, 2 * rr, 2 * rr)));
                    count++;
                }
            if (count < 2)
                continue;
            blobAreas.add(area);
            blobColors.add(Theme.GROUPS[k % Theme.GROUPS.length]);
        }
    }

    private void drawEdges(Graphics2D g) {
        drawBlobs(g);
        int maxS = maxStrength();
        if (lod) { // zoomed out on a big network: thin straight lines only
            g.setStroke(new BasicStroke((float) (1.2 / scale)));
            g.setColor(Theme.alpha(Theme.muted(), dim ? 30 : 90));
            for (int[] e : friendEdges)
                if (segVisible(e[0], e[1]))
                    g.draw(new Line2D.Double(x[e[0]], y[e[0]], x[e[1]], y[e[1]]));
            drawChain(g);
            return;
        }
        for (int[] e : friendEdges) {
            int a = e[0], b = e[1], st = e.length > 2 ? e[2] : 1;
            if (!segVisible(a, b))
                continue;
            boolean lit = !renderingLayer && hover >= 0 && (a == hover || b == hover);
            boolean on = !dim || (hi[a] && hi[b]);
            double dx = x[b] - x[a], dy = y[b] - y[a], d = Math.sqrt(dx * dx + dy * dy) + 0.001;
            double qx = (x[a] + x[b]) / 2 - dy / d * d * 0.12, qy = (y[a] + y[b]) / 2 + dx / d * d * 0.12;
            Color c = lit ? Theme.accent()
                    : (cur()[a] == cur()[b] && !(group == null && singleCommunity) ? nodeColor(a)
                            : Theme.mix(Theme.muted(), Theme.surface(), 0.35));
            g.setStroke(
                    new BasicStroke((float) (1.4 + 2.2 * st / maxS), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Theme.alpha(c, lit ? 230 : (on ? 130 : 25)));
            QuadCurve2D q = new QuadCurve2D.Double(x[a], y[a], qx, qy, x[b], y[b]);
            g.draw(q);
            if (on) { // little packets flowing along strong friendships
                int dots = 1 + st * 3 / maxS;
                g.setColor(Theme.alpha(lit ? Theme.accent() : nodeColor(a), 235));
                for (int k = 0; k < dots; k++) {
                    double t = (flow * (0.25 + 0.5 * st / maxS) + (double) k / dots + a * 0.13) % 1.0;
                    double u = 1 - t;
                    double px = u * u * x[a] + 2 * u * t * qx + t * t * x[b],
                            py = u * u * y[a] + 2 * u * t * qy + t * t * y[b];
                    g.fill(new Ellipse2D.Double(px - 3, py - 3, 6, 6));
                }
            }
        }
        if (showFollows && !lod) {
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] { 7f, 5f },
                    (float) (12 - (flow * 600) % 12)));
            for (int[] e : followEdges) {
                if (!segVisible(e[0], e[1]))
                    continue;
                boolean on = !dim || (hi[e[0]] && hi[e[1]]);
                curvedArrow(g, e[0], e[1], Theme.alpha(Theme.cyan(), on ? 215 : 40));
            }
        }
        if (showWeights && !lod) {
            g.setFont(getFont().deriveFont(Font.BOLD, 10.5f));
            FontMetrics fm = g.getFontMetrics();
            for (int[] e : friendEdges) {
                if (e.length < 3 || !segVisible(e[0], e[1]))
                    continue;
                String s = String.valueOf(e[2]);
                double mx = (x[e[0]] + x[e[1]]) / 2, my = (y[e[0]] + y[e[1]]) / 2;
                int bw = fm.stringWidth(s) + 12;
                RoundRectangle2D r = new RoundRectangle2D.Double(mx - bw / 2.0, my - 9, bw, 18, 18, 18);
                g.setColor(Theme.surface());
                g.fill(r);
                g.setColor(Theme.border());
                g.setStroke(new BasicStroke(1f));
                g.draw(r);
                g.setColor(Theme.muted());
                g.drawString(s, (float) (mx - fm.stringWidth(s) / 2.0), (float) (my + fm.getAscent() / 2.0 - 1.5));
            }
        }
        drawChain(g);
    }

    private void drawChain(Graphics2D g) {
        if (chain && hiPath.length > 1) {
            int segs = hiPath.length - 1;
            double drawn = pathProgress * segs;
            for (int i = 0; i < segs; i++) {
                double f = Math.max(0, Math.min(1, drawn - i));
                int a = hiPath[i], b = hiPath[i + 1];
                if (f <= 0 || a < 0 || b < 0)
                    continue;
                double ex = x[a] + (x[b] - x[a]) * f, ey = y[a] + (y[b] - y[a]) * f;
                g.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Theme.alpha(Theme.pink(), 50));
                g.draw(new Line2D.Double(x[a], y[a], ex, ey));
                g.setStroke(new BasicStroke(3.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Theme.pink());
                g.draw(new Line2D.Double(x[a], y[a], ex, ey));
            }
            if (pathProgress >= 1) { // a glowing dot travels along the finished path
                double t = (phase % 1.0) * segs;
                int i = Math.min(segs - 1, (int) t);
                double f = t - i;
                int a = hiPath[i], b = hiPath[i + 1];
                if (a >= 0 && b >= 0) {
                    double px = x[a] + (x[b] - x[a]) * f, py = y[a] + (y[b] - y[a]) * f;
                    g.setColor(Theme.alpha(Color.WHITE, 90));
                    g.fill(new Ellipse2D.Double(px - 9, py - 9, 18, 18));
                    g.setColor(Color.WHITE);
                    g.fill(new Ellipse2D.Double(px - 4.5, py - 4.5, 9, 9));
                }
            }
        }
    }

    private void drawNodes(Graphics2D g) {
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        FontMetrics fm = g.getFontMetrics();
        Composite old = g.getComposite();
        boolean labelsOk = showLabels && (n <= 40 || scale >= (n > 200 ? 1.8 : 0.9)) && scale >= 0.45;
        for (int i = 0; i < n; i++) {
            if (overlayMode && i != hover)
                continue;
            double k = introScale(i) * (1 + 0.14 * (renderingLayer ? 0 : hoverAnim[i]));
            if (k <= 0.01)
                continue;
            if (!inView(x[i], y[i]))
                continue;
            double r = radius(i) * k;
            boolean faded = dim && !hi[i];
            if (lod) { // zoomed out: just a colored dot (ring if marked)
                double dr = Math.max(r * 0.5, 3.5 / scale);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, faded ? 0.25f : 1f));
                if (hi[i] || i == selected) {
                    g.setColor(Theme.alpha(hi[i] ? Theme.pink() : Theme.cyan(), 90));
                    g.fill(new Ellipse2D.Double(x[i] - dr * 2, y[i] - dr * 2, dr * 4, dr * 4));
                }
                g.setColor(nodeColor(i));
                g.fill(new Ellipse2D.Double(x[i] - dr, y[i] - dr, dr * 2, dr * 2));
                continue;
            }
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, faded ? 0.25f : 1f));

            Color base = nodeColor(i);
            Color ring = hi[i] ? Theme.pink() : (i == selected ? Theme.cyan() : null);
            if (ring != null) {
                double pulse = hi[i] ? 4 * Math.sin(phase * 2 * Math.PI) : 0;
                double gr = r + 10 + pulse;
                g.setColor(Theme.alpha(ring, 55));
                g.fill(new Ellipse2D.Double(x[i] - gr, y[i] - gr, 2 * gr, 2 * gr));
            }
            // soft drop shadow, white disc
            g.setColor(new Color(0, 0, 0, Theme.dark ? 70 : 28));
            g.fill(new Ellipse2D.Double(x[i] - r, y[i] - r + 4, 2 * r, 2 * r));
            g.setColor(Theme.dark ? new Color(0x1a2030) : Color.WHITE);
            g.fill(new Ellipse2D.Double(x[i] - r, y[i] - r, 2 * r, 2 * r));
            // donut: faint track + arc = how many friends (relative to the most connected
            // user)
            double rr = r - 3.5;
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Theme.alpha(base, 40));
            g.draw(new Ellipse2D.Double(x[i] - rr, y[i] - rr, 2 * rr, 2 * rr));
            int maxF = maxFriends();
            double sweep = 360.0 * Math.max(0.08, (double) friends[i] / maxF) * Math.min(1, introScale(i));
            g.setColor(base);
            g.draw(new Arc2D.Double(x[i] - rr, y[i] - rr, 2 * rr, 2 * rr, 90, -sweep, Arc2D.OPEN));

            String nm = shown[i];
            String ini = nm.isEmpty() ? "?" : nm.substring(0, 1).toUpperCase();
            g.setFont(getFont().deriveFont(Font.BOLD, (float) (r * 0.8)));
            FontMetrics ifm = g.getFontMetrics();
            g.setColor(base);
            g.drawString(ini, (float) (x[i] - ifm.stringWidth(ini) / 2.0), (float) (y[i] + ifm.getAscent() / 2.0 - 2));
            g.setFont(getFont().deriveFont(Font.BOLD, 13f));

            // friend-count badge
            double bx = x[i] + r * 0.72, by = y[i] - r * 0.72;
            g.setColor(base);
            g.fill(new Ellipse2D.Double(bx - 9, by - 9, 18, 18));
            g.setColor(Theme.dark ? new Color(0x1a2030) : Color.WHITE);
            g.setStroke(new BasicStroke(2f));
            g.draw(new Ellipse2D.Double(bx - 9, by - 9, 18, 18));
            g.setFont(getFont().deriveFont(Font.BOLD, 10.5f));
            String cnt = String.valueOf(friends[i]);
            g.setColor(Color.WHITE);
            g.drawString(cnt, (float) (bx - g.getFontMetrics().stringWidth(cnt) / 2.0), (float) (by + 3.8));
            g.setFont(getFont().deriveFont(Font.BOLD, 13f));

            if (labelsOk || (!renderingLayer && i == hover) || hi[i] || i == selected) { // plain label with a halo
                double tx0 = x[i] - fm.stringWidth(nm) / 2.0, ty0 = y[i] + r + 18;
                g.setColor(Theme.alpha(Theme.dark ? new Color(0x0d1119) : new Color(0xf6f7fb), 230));
                for (int ox = -2; ox <= 2; ox += 2)
                    for (int oy = -2; oy <= 2; oy += 2)
                        g.drawString(nm, (float) tx0 + ox, (float) ty0 + oy);
                g.setColor(i == hover || hi[i] || i == selected ? Theme.text() : Theme.muted());
                g.drawString(nm, (float) tx0, (float) ty0);
            }
        }
        g.setComposite(old);
    }

    private void drawOverlay(Graphics2D g, int w, int h) {
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Theme.muted());
        String hint = "Scroll to zoom  ·  drag to move  ·  click a user";
        String zp = zoomPercent() + "%";
        g.drawString(zp, w - padR - 18 - fm.stringWidth(zp), h - 16);
        g.drawString(hint, padL + (w - padL - padR - fm.stringWidth(hint)) / 2, h - 16);

        drawMinimap(g, h);

        { // key: what the picture means
            int groups = 0;
            for (int v : cur())
                groups = Math.max(groups, v + 1);
            int rows = 3 + Math.min(groups, 5);
            int bw = 168, bh = rows * 22 + 22, bx = 24, by = 80;
            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            g.setColor(Theme.alpha(Theme.surface(), 235));
            g.fillRoundRect(bx, by, bw, bh, 18, 18);
            g.setColor(Theme.border());
            g.drawRoundRect(bx, by, bw, bh, 18, 18);
            int yy = by + 24;
            g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Theme.muted());
            g.draw(new Line2D.Double(bx + 14, yy - 4, bx + 38, yy - 4));
            g.setColor(Theme.text());
            g.drawString("Friends", bx + 48, yy);
            yy += 22;
            g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[] { 5f, 3f },
                    0f));
            g.setColor(Theme.cyan());
            g.draw(new Line2D.Double(bx + 14, yy - 4, bx + 38, yy - 4));
            g.fill(new Polygon(new int[] { bx + 41, bx + 33, bx + 33 }, new int[] { yy - 4, yy - 8, yy }, 3));
            g.setColor(Theme.text());
            g.drawString("Follows", bx + 48, yy);
            yy += 22;
            g.setColor(Theme.muted());
            g.drawString("Ring = friend count", bx + 14, yy);
            yy += 22;
            for (int k = 0; k < Math.min(groups, 5); k++) {
                g.setColor(Theme.GROUPS[k % Theme.GROUPS.length]);
                g.fillOval(bx + 15, yy - 10, 10, 10);
                g.setColor(Theme.text());
                g.drawString((group != null ? "Group " : "Community ") + (k + 1), bx + 34, yy);
                yy += 22;
            }
        }

        if (hover >= 0) { // tooltip card
            double sx = w / 2.0 + tx + x[hover] * scale, sy = h / 2.0 + ty + y[hover] * scale;
            String l1 = svc.label(hover);
            String l2 = friends[hover] + " friends  ·  " + followers[hover] + " followers  ·  " + following[hover]
                    + " following";
            g.setFont(getFont().deriveFont(Font.BOLD, 13f));
            int w1 = g.getFontMetrics().stringWidth(l1);
            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            int tw = Math.max(w1, g.getFontMetrics().stringWidth(l2)) + 28, th = 52;
            double rr = radius(hover) * scale * 1.15;
            int tx0 = (int) Math.min(Math.max(sx - tw / 2.0, 8), w - tw - 8);
            int ty0 = (int) (sy - rr - th - 12);
            if (ty0 < 8)
                ty0 = (int) (sy + rr + 40);
            g.setColor(new Color(0, 0, 0, 40));
            g.fillRoundRect(tx0 + 2, ty0 + 4, tw, th, 16, 16);
            g.setColor(Theme.surface());
            g.fillRoundRect(tx0, ty0, tw, th, 16, 16);
            g.setColor(Theme.border());
            g.drawRoundRect(tx0, ty0, tw, th, 16, 16);
            g.setColor(Theme.text());
            g.setFont(getFont().deriveFont(Font.BOLD, 13f));
            g.drawString(l1, tx0 + 14, ty0 + 21);
            g.setColor(Theme.muted());
            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            g.drawString(l2, tx0 + 14, ty0 + 40);
        }
    }

    private void drawMinimap(Graphics2D g, int h) {
        if (n < 2) {
            mini.setBounds(0, 0, 0, 0);
            return;
        }
        int mw = 168, mh = 112, mx = 18 + padL, my = h - 18 - mh - 18;
        mini.setBounds(mx, my, mw, mh);
        double minX = 1e9, maxX = -1e9, minY = 1e9, maxY = -1e9;
        for (int i = 0; i < n; i++) {
            minX = Math.min(minX, x[i]);
            maxX = Math.max(maxX, x[i]);
            minY = Math.min(minY, y[i]);
            maxY = Math.max(maxY, y[i]);
        }
        double ww = Math.max(1, maxX - minX), wh = Math.max(1, maxY - minY);
        miniScale = Math.min((mw - 28) / ww, (mh - 28) / wh);
        miniOx = mx + mw / 2.0 - (minX + maxX) / 2 * miniScale;
        miniOy = my + mh / 2.0 - (minY + maxY) / 2 * miniScale;

        long key = miniOx * 31 > 0 ? 1 : 2;
        key = key * 31 + Double.doubleToLongBits(miniOx) * 17 + Double.doubleToLongBits(miniOy) + mx * 7 + my;
        key = key * 31 + Double.doubleToLongBits(miniScale) + System.identityHashCode(cur()) + (Theme.dark ? 5 : 0);
        for (int i = 0; i < n; i++) {
            key = key * 31 + Double.doubleToLongBits(x[i]);
            key = key * 31 + Double.doubleToLongBits(y[i]);
        }
        if (miniImg == null || miniKey != key || miniImg.getWidth() != mw || miniImg.getHeight() != mh) {
            if (miniImg == null || miniImg.getWidth() != mw || miniImg.getHeight() != mh)
                miniImg = new java.awt.image.BufferedImage(mw, mh, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D ig = miniImg.createGraphics();
            ig.setComposite(AlphaComposite.Clear);
            ig.fillRect(0, 0, mw, mh);
            ig.setComposite(AlphaComposite.SrcOver);
            ig.setRenderingHints(g.getRenderingHints());
            ig.translate(-mx, -my);
            drawMinimapBody(ig, mx, my, mw, mh);
            ig.dispose();
            miniKey = key;
        }
        g.drawImage(miniImg, mx, my, null);
        // the part of the world you are looking at
        int vw = getWidth() - padL - padR, vh = getHeight() - padT - padB;
        double cx = (padL + vw / 2.0 - getWidth() / 2.0 - tx) / scale,
                cy = (padT + vh / 2.0 - getHeight() / 2.0 - ty) / scale;
        double rw = vw / scale * miniScale, rh = vh / scale * miniScale;
        g.setColor(Theme.alpha(Theme.accent(), 40));
        Rectangle2D view = new Rectangle2D.Double(miniOx + cx * miniScale - rw / 2, miniOy + cy * miniScale - rh / 2,
                rw, rh);
        g.fill(view);
        g.setColor(Theme.accent());
        g.draw(view);
    }

    private java.awt.image.BufferedImage miniImg;
    private long miniKey;

    private void drawMinimapBody(Graphics2D g, int mx, int my, int mw, int mh) {
        g.setColor(Theme.alpha(Theme.surface(), 235));
        g.fillRoundRect(mx, my, mw, mh, 18, 18);
        g.setColor(Theme.border());
        g.drawRoundRect(mx, my, mw, mh, 18, 18);
        Shape oldClip = g.getClip();
        g.clip(new RoundRectangle2D.Double(mx, my, mw, mh, 18, 18));
        g.setStroke(new BasicStroke(1f));
        g.setColor(Theme.alpha(Theme.muted(), 90));
        if (friendEdges.length <= 600)
            for (int[] e : friendEdges)
                g.draw(new Line2D.Double(miniOx + x[e[0]] * miniScale, miniOy + y[e[0]] * miniScale,
                        miniOx + x[e[1]] * miniScale, miniOy + y[e[1]] * miniScale));
        for (int i = 0; i < n; i++) {
            g.setColor(nodeColor(i));
            g.fill(new Ellipse2D.Double(miniOx + x[i] * miniScale - 3, miniOy + y[i] * miniScale - 3, 6, 6));
        }
    }

    private void curvedArrow(Graphics2D g, int a, int b, Color c) {
        double dx = x[b] - x[a], dy = y[b] - y[a];
        double dist = Math.sqrt(dx * dx + dy * dy) + 0.001;
        double nx = -dy / dist, ny = dx / dist;
        double bend = 0.2 * dist * (a < b ? 1 : -1);
        double cx = (x[a] + x[b]) / 2 + nx * bend, cy = (y[a] + y[b]) / 2 + ny * bend;
        double ra = radius(a) + 3, rb = radius(b) + 6;
        double a0 = Math.atan2(cy - y[a], cx - x[a]), a1 = Math.atan2(y[b] - cy, x[b] - cx);
        double sx = x[a] + ra * Math.cos(a0), sy = y[a] + ra * Math.sin(a0);
        double ex = x[b] - rb * Math.cos(a1), ey = y[b] - rb * Math.sin(a1);
        g.setColor(c);
        g.draw(new QuadCurve2D.Double(sx, sy, cx, cy, ex, ey));
        Polygon p = new Polygon(
                new int[] { (int) ex, (int) (ex - 9 * Math.cos(a1 - .4)), (int) (ex - 9 * Math.cos(a1 + .4)) },
                new int[] { (int) ey, (int) (ey - 9 * Math.sin(a1 - .4)), (int) (ey - 9 * Math.sin(a1 + .4)) }, 3);
        g.fill(p);
    }

    @Override
    public void removeNotify() {
        layerTimer.stop();
        sim.stop();
        anim.stop();
        super.removeNotify();
    }
}
