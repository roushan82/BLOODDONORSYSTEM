import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class DSAPage extends JPanel {

    public DSAPage() {
        setBackground(UITheme.CHARCOAL);
        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(UITheme.titleLabel("Advanced DSA Used in BloodLink", ""), BorderLayout.NORTH);
        add(buildCards(), BorderLayout.CENTER);
    }

    private JScrollPane buildCards() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));

        grid.add(dsaCard("Binary Search Tree (BST)",
            "Donors inserted keyed by donor ID. In-order traversal gives sorted output. Search is O(log n) on average.",
            "insert(node, donor):\n  if node == null → new Node(donor)\n  if donor.id < node.id:\n    node.left = insert(node.left, donor)\n  else:\n    node.right = insert(node.right, donor)\n  return node\n\ninOrder(node):\n  inOrder(left) → visit → inOrder(right)",
            "Time: O(log n) avg", "Space: O(n)", UITheme.ACCENT));

        grid.add(dsaCard("Hash Map (Hash Table)",
            "Blood group → donor list mapping. O(1) average lookup enables instant filtering without scanning all donors.",
            "hashMap = {\n  \"A+\": [d1, d5, d9],\n  \"O-\": [d2, d7],\n  \"B+\": [d3, d8], ...\n}\n\ngetDonors(group):\n  return hashMap[group]  // O(1)",
            "Time: O(1) avg", "Space: O(n)", UITheme.ACCENT));

        grid.add(dsaCard("Graph + Adjacency List",
            "Hospitals are vertices. Blood transfer routes are weighted edges. Compatibility matrix defines connections.",
            "graph = {\n  \"AIIMS\": [(\"Safdarjung\",4),(\"Apollo\",8)],\n  \"Apollo\": [(\"Max\",3),(\"Fortis\",5)],\n  ...\n}\n\naddEdge(u, v, weight):\n  graph[u].push([v, weight])\n  graph[v].push([u, weight])",
            "Time: O(V+E)", "Space: O(V+E)", UITheme.GREEN));

        grid.add(dsaCard("Dijkstra's Algorithm",
            "Finds shortest blood delivery path between hospitals using a min-priority queue. Greedy — picks closest unvisited node.",
            "dijkstra(src):\n  dist[src]=0; pq=MinHeap()\n  pq.push([0, src])\n  while pq not empty:\n    [d,u] = pq.pop()\n    for [v,w] in graph[u]:\n      if dist[u]+w < dist[v]:\n        dist[v]=dist[u]+w\n        pq.push([dist[v],v])",
            "Time: O((V+E) log V)", "Space: O(V)", UITheme.CRIMSON_GLOW));

        grid.add(dsaCard("BFS — Breadth First Search",
            "Finds minimum-hop path between hospitals (ignores weights). Useful for connectivity checks.",
            "BFS(src, dest):\n  queue=[src]; visited={src}\n  while queue not empty:\n    node = queue.shift()\n    if node==dest: return path\n    for nb in graph[node]:\n      if not visited:\n        visited.add(nb)\n        queue.push(nb)",
            "Time: O(V+E)", "Space: O(V)", UITheme.BLUE));

        grid.add(dsaCard("DFS — Depth First Search",
            "Explores all possible delivery paths recursively. Finds all hospitals reachable from a source and detects cycles.",
            "DFS(node, visited):\n  visited.add(node)\n  path.push(node)\n  for nb in graph[node]:\n    if not visited[nb]:\n      DFS(nb, visited)\n  return path",
            "Time: O(V+E)", "Space: O(V)", UITheme.BLUE));

        grid.add(dsaCard("Min-Priority Queue (Binary Heap)",
            "Powers Dijkstra's algorithm. Extract-min is O(log n). Min-heap where each node stores [distance, hospital].",
            "push(item): heap.push(item); bubbleUp()\npop():  swap(0,last); pop; sinkDown()\nbubbleUp(i):\n  while i>0 && parent>heap[i]:\n    swap(i,parent); i=parent\nsinkDown(i):\n  smallest=min(i,left,right)\n  if smallest!=i: swap; recurse",
            "Time: O(log n) push/pop", "Space: O(n)", UITheme.YELLOW));

        grid.add(dsaCard("KMP String Search",
            "Used in donor name search. Pre-processes the pattern to avoid redundant comparisons — faster than brute-force O(n·m).",
            "KMP(text, pattern):\n  lps = buildLPS(pattern)\n  i=0; j=0\n  while i < text.length:\n    if text[i]==pattern[j]: i++; j++\n    if j==pattern.length: FOUND\n    elif text[i]!=pattern[j]:\n      if j!=0: j=lps[j-1]\n      else: i++",
            "Time: O(n+m)", "Space: O(m)", UITheme.YELLOW));

        JScrollPane sp = UITheme.darkScroll(grid);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
    }

    private JPanel dsaCard(String title, String desc, String code,
                            String timeComplex, String spaceComplex, Color titleColor) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(0, 8));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLbl.setForeground(titleColor);

        JLabel descLbl = new JLabel("<html><font color='#888'>" + desc + "</font></html>");
        descLbl.setFont(UITheme.FONT_SMALL);

        JTextArea codeArea = new JTextArea(code);
        codeArea.setEditable(false);
        codeArea.setFont(UITheme.FONT_MONO);
        codeArea.setBackground(UITheme.CHARCOAL);
        codeArea.setForeground(new Color(0xAAEEFF));
        codeArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        codeArea.setRows(8);

        // Complexity chips row
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.add(chip("⏱ " + timeComplex, UITheme.YELLOW));
        chips.add(chip("💾 " + spaceComplex, UITheme.BLUE));

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(descLbl, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout(0, 6));
        south.setOpaque(false);
        south.add(UITheme.darkScroll(codeArea), BorderLayout.CENTER);
        south.add(chips, BorderLayout.SOUTH);
        card.add(south, BorderLayout.SOUTH);

        return card;
    }

    private JLabel chip(String text, Color color) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 4, 4);
                g2.setColor(color);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(color);
        l.setOpaque(false);
        l.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        return l;
    }
}