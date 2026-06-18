import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GraphPage extends JPanel {

    private JComboBox<String> fromCombo, toCombo;
    private GraphCanvas canvas;
    private JTextArea resultArea;

    public GraphPage() {
        setBackground(UITheme.CHARCOAL);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(buildTop(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);

        top.add(UITheme.titleLabel("Donor Network Graph", "DIJKSTRA · BFS · DFS"), BorderLayout.NORTH);

        JLabel desc = new JLabel("<html><font color='#888'>Hospitals are <b><font color='#F8F4F0'>nodes</font></b>. " +
            "Edges = transport distances (km). Dijkstra finds the " +
            "<b><font color='#E74C3C'>shortest delivery route</font></b> for blood units.</font></html>");
        desc.setFont(UITheme.FONT_BODY);
        top.add(desc, BorderLayout.CENTER);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
        controls.setOpaque(false);

        fromCombo = UITheme.styledCombo(HospitalGraph.HOSPITALS);
        toCombo   = UITheme.styledCombo(HospitalGraph.HOSPITALS);
        toCombo.setSelectedIndex(4);
        fromCombo.setPreferredSize(new Dimension(160, 34));
        toCombo.setPreferredSize(new Dimension(160, 34));

        JPanel fromGroup = labeledCombo("From Hospital", fromCombo);
        JPanel toGroup   = labeledCombo("To Hospital", toCombo);

        JButton dijkBtn  = UITheme.primaryButton("⚡ Dijkstra");
        JButton bfsBtn   = UITheme.secondaryButton("🔵 BFS");
        JButton dfsBtn   = UITheme.secondaryButton("🔴 DFS");
        JButton resetBtn = UITheme.outlineButton("Reset");
        JButton liveBtn =UITheme.primaryButton("Live Distance");
        JButton compareBtn =UITheme.primaryButton("Compare Algorithms");

        dijkBtn.addActionListener(e -> runDijkstra());
        bfsBtn.addActionListener(e -> runBFS());
        dfsBtn.addActionListener(e -> runDFS());
        resetBtn.addActionListener(e -> { canvas.reset(); resultArea.setText(""); });
        compareBtn.addActionListener(e -> {String src =(String) fromCombo.getSelectedItem();String dst =(String) toCombo.getSelectedItem();
        resultArea.setText(HospitalGraph.compareAlgorithms(src,dst));});

        controls.add(fromGroup);
        controls.add(toGroup);
        controls.add(dijkBtn);
        controls.add(bfsBtn);
        controls.add(dfsBtn);
        controls.add(compareBtn);
        controls.add(resetBtn);

        top.add(controls, BorderLayout.SOUTH);
        return top;
    }

    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);

        canvas = new GraphCanvas();
        canvas.setPreferredSize(new Dimension(0, 420));
        canvas.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));

        resultArea = UITheme.styledTextArea();
        resultArea.setRows(4);
        JScrollPane resultScroll = UITheme.darkScroll(resultArea);
        resultScroll.setPreferredSize(new Dimension(0, 90));

        p.add(canvas, BorderLayout.CENTER);
        p.add(resultScroll, BorderLayout.SOUTH);
        return p;
    }

    private JPanel labeledCombo(String lbl, JComboBox<String> cb) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(UITheme.label(lbl), BorderLayout.NORTH);
        p.add(cb, BorderLayout.CENTER);
        return p;
    }

    private void runDijkstra() {

    String src =
        (String) fromCombo.getSelectedItem();

    String dest =
        (String) toCombo.getSelectedItem();

    if (src.equals(dest)) {

        BloodLinkUI.showToast(
            "Source and destination are the same!",
            true
        );

        return;
    }

    HospitalGraph.DijkstraResult result =
        HospitalGraph.dijkstra(
            src,
            dest
        );

    canvas.highlight(
        result.path,
        Collections.emptyList(),
        Collections.emptyList(),
        "dijkstra"
    );

    if (result.distance == -1) {

        resultArea.setForeground(
            UITheme.CRIMSON_GLOW
        );

        resultArea.setText(
            "❌ No path found from "
            + src
            + " to "
            + dest
        );

        return;
    }

    int eta =
    HospitalGraph.getPathETA(
        result.path
    );

    resultArea.setForeground(
        UITheme.GREEN
    );

    resultArea.setText(

        "⚡ Dijkstra Shortest Path\n\n"

        + String.join(
            " → ",
            result.path
        )

        + "\n\nDistance: "
        + result.distance
        + " km"

        + "\nETA: "
        + eta
        + " min"

        + "\nSource: OpenStreetMap (OSRM)"

        + "\nAlgorithm: Min-Heap Dijkstra"
    );

    BloodLinkUI.showToast(
        "Distance: "
        + result.distance
        + " km | ETA: "
        + eta
        + " min"
    );
}

    private void runBFS() {
        String src  = (String) fromCombo.getSelectedItem();
        String dest = (String) toCombo.getSelectedItem();
        List<String> path = HospitalGraph.bfs(src, dest);
        canvas.highlight(Collections.emptyList(), path, Collections.emptyList(), "bfs");
        resultArea.setForeground(UITheme.BLUE);
        resultArea.setText("🔵 BFS Path (Min Hops)\n"
            + String.join(" → ", path) + "\n"
            + "Hops: " + (path.size()-1) + "   |   Algorithm: BFS Queue  O(V+E)");
        BloodLinkUI.showToast("BFS path: " + (path.size()-1) + " hops");
    }

    private void runDFS() {
        String src = (String) fromCombo.getSelectedItem();
        List<String> order = HospitalGraph.dfs(src);
        canvas.highlight(Collections.emptyList(), Collections.emptyList(), order, "dfs");
        resultArea.setForeground(new Color(0x8E44AD));
        resultArea.setText("🔴 DFS Traversal from " + src + "\n"
            + String.join(" → ", order) + "\n"
            + "Nodes reached: " + order.size() + "   |   Algorithm: Recursive DFS  O(V+E)");
        BloodLinkUI.showToast("DFS visited " + order.size() + " hospitals");
    }

    static class GraphCanvas extends JPanel {

        private static final Map<String, double[]> POS = new LinkedHashMap<>();
        static {
            POS.put("AIIMS Delhi",   new double[]{0.40, 0.36});
            POS.put("Apollo",        new double[]{0.65, 0.20});
            POS.put("Safdarjung",    new double[]{0.22, 0.52});
            POS.put("Max Hospital",  new double[]{0.79, 0.42});
            POS.put("Fortis",        new double[]{0.73, 0.60});
            POS.put("Sir Ganga Ram", new double[]{0.27, 0.24});
            POS.put("RML Hospital",  new double[]{0.14, 0.70});
            POS.put("GTB Hospital",  new double[]{0.85, 0.74});
        }

        private List<String> dijkPath = Collections.emptyList();
        private List<String> bfsPath  = Collections.emptyList();
        private List<String> dfsPath  = Collections.emptyList();
        private String mode = "";

        GraphCanvas() {
            setBackground(UITheme.GREY);
        }

        void highlight(List<String> d, List<String> b, List<String> df, String m) {
            dijkPath = d; bfsPath = b; dfsPath = df; mode = m;
            repaint();
        }

        void reset() { dijkPath = bfsPath = dfsPath = Collections.emptyList(); mode = ""; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int W = getWidth(), H = getHeight();

            for (Map.Entry<String, List<int[]>> entry : HospitalGraph.ADJ.entrySet()) {
                String from = entry.getKey();
                double[] fp = POS.get(from);
                if (fp == null) continue;
                int fx = (int)(fp[0]*W), fy = (int)(fp[1]*H);

                for (int[] edge : entry.getValue()) {
                    String to = HospitalGraph.HOSPITALS[edge[0]];
                    if (from.compareTo(to) > 0) continue; // draw once
                    double[] tp = POS.get(to);
                    if (tp == null) continue;
                    int tx = (int)(tp[0]*W), ty = (int)(tp[1]*H);

                    boolean isDijk = isEdgeInPath(dijkPath, from, to);
                    boolean isBFS  = isEdgeInPath(bfsPath, from, to);

                    if (isDijk) {
                        g2.setColor(UITheme.CRIMSON_GLOW); g2.setStroke(new BasicStroke(2.8f));
                    } else if (isBFS) {
                        g2.setColor(UITheme.BLUE); g2.setStroke(new BasicStroke(2.2f));
                    } else {
                        g2.setColor(new Color(0x444444)); g2.setStroke(new BasicStroke(1.4f));
                    }
                    g2.drawLine(fx, fy, tx, ty);

                    int mx = (fx+tx)/2, my = (fy+ty)/2;
                    g2.setFont(UITheme.FONT_MONO);
                    g2.setColor(isDijk ? new Color(0xFF8A8A) : isBFS ? new Color(0x5DADE2) : new Color(0x666666));
                    g2.drawString(edge[1] + "km", mx+4, my-4);
                }
            }

            g2.setStroke(new BasicStroke(2f));
            for (Map.Entry<String, double[]> entry : POS.entrySet()) {
                String h = entry.getKey();
                double[] pos = entry.getValue();
                int x = (int)(pos[0]*W), y = (int)(pos[1]*H);
                int r = 22;

                boolean isDijk = dijkPath.contains(h);
                boolean isBFS  = bfsPath.contains(h);
                boolean isDFS  = dfsPath.contains(h);

                Color fill = isDijk ? UITheme.CRIMSON
                           : isBFS  ? UITheme.BLUE
                           : isDFS  ? new Color(0x8E44AD)
                           : new Color(0x2D2D2D);
                Color stroke = isDijk ? new Color(0xFF6B6B)
                             : isBFS  ? new Color(0x5DADE2)
                             : new Color(0x555555);

                g2.setColor(fill);
                g2.fillOval(x-r, y-r, r*2, r*2);
                g2.setColor(stroke);
                g2.drawOval(x-r, y-r, r*2, r*2);

                String abbr = Arrays.stream(h.split(" ")).map(w -> String.valueOf(w.charAt(0))).reduce("", String::concat);
                abbr = abbr.substring(0, Math.min(3, abbr.length()));
                g2.setFont(new Font("Consolas", Font.BOLD, 11));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(abbr, x - fm.stringWidth(abbr)/2, y + fm.getAscent()/2 - 2);

                g2.setFont(UITheme.FONT_SMALL);
                g2.setColor(isDijk ? new Color(0xFF8A8A) : new Color(0xAAAAAA));
                String shortName = h.split(" ")[0];
                fm = g2.getFontMetrics();
                g2.drawString(shortName, x - fm.stringWidth(shortName)/2, y + r + 13);
            }

            g2.dispose();
        }

        private boolean isEdgeInPath(List<String> path, String from, String to) {
            for (int i = 0; i < path.size()-1; i++) {
                String a = path.get(i), b = path.get(i+1);
                if ((a.equals(from) && b.equals(to)) || (a.equals(to) && b.equals(from))) return true;
            }
            return false;
        }
    }
}