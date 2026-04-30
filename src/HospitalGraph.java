import java.util.*;

public class HospitalGraph {

    public static final String[] HOSPITALS = {
        "AIIMS Delhi", "Apollo", "Safdarjung", "Max Hospital",
        "Fortis", "Sir Ganga Ram", "RML Hospital", "GTB Hospital"
    };

    // Adjacency list: hospital name → [(neighbor, weight)]
    public static final Map<String, List<int[]>> ADJ = new LinkedHashMap<>();
    
    public static final Map<String, Integer> INDEX = new LinkedHashMap<>();

    static {
        for (int i = 0; i < HOSPITALS.length; i++) INDEX.put(HOSPITALS[i], i);

        addEdge("AIIMS Delhi", "Safdarjung", 4);
        addEdge("AIIMS Delhi", "Apollo", 8);
        addEdge("AIIMS Delhi", "Sir Ganga Ram", 6);
        addEdge("Apollo", "Max Hospital", 3);
        addEdge("Apollo", "Fortis", 5);
        addEdge("Safdarjung", "RML Hospital", 7);
        addEdge("Safdarjung", "Sir Ganga Ram", 9);
        addEdge("Max Hospital", "Fortis", 2);
        addEdge("Max Hospital", "GTB Hospital", 11);
        addEdge("Fortis", "GTB Hospital", 6);
        addEdge("RML Hospital", "GTB Hospital", 8);
    }

    private static void addEdge(String u, String v, int w) {
        ADJ.computeIfAbsent(u, k -> new ArrayList<>()).add(new int[]{INDEX.get(v), w});
        ADJ.computeIfAbsent(v, k -> new ArrayList<>()).add(new int[]{INDEX.get(u), w});
        for (String h : HOSPITALS) ADJ.putIfAbsent(h, new ArrayList<>());
    }

    // ── Dijkstra → returns path as list of hospital names ───────────────────
    public static DijkstraResult dijkstra(String src, String dest) {
        int n = HOSPITALS.length;
        int s = INDEX.get(src), d = INDEX.get(dest);

        int[] dist = new int[n];
        int[] prev = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[s] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[]{s, 0});
        boolean[] visited = new boolean[n];

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0];
            if (visited[u]) continue;
            visited[u] = true;
            for (int[] edge : ADJ.getOrDefault(HOSPITALS[u], Collections.emptyList())) {
                int v = edge[0], w = edge[1];
                if (dist[u] + w < dist[v]) {
                    dist[v] = dist[u] + w;
                    prev[v] = u;
                    pq.add(new int[]{v, dist[v]});
                }
            }
        }

        List<String> path = new ArrayList<>();
        int cur = d;
        while (cur != -1) { path.add(0, HOSPITALS[cur]); cur = prev[cur]; }
        if (path.isEmpty() || !path.get(0).equals(src)) path.clear();

        return new DijkstraResult(path, dist[d] == Integer.MAX_VALUE ? -1 : dist[d]);
    }

    // ── BFS → returns path (min hops) ───────────────────────────────────────
    public static List<String> bfs(String src, String dest) {
        Map<String, String> parent = new LinkedHashMap<>();
        Queue<String> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(src); visited.add(src); parent.put(src, null);
        while (!queue.isEmpty()) {
            String node = queue.poll();
            if (node.equals(dest)) break;
            for (int[] edge : ADJ.getOrDefault(node, Collections.emptyList())) {
                String nb = HOSPITALS[edge[0]];
                if (!visited.contains(nb)) {
                    visited.add(nb); parent.put(nb, node); queue.add(nb);
                }
            }
        }
        List<String> path = new ArrayList<>();
        String cur = dest;
        while (cur != null) { path.add(0, cur); cur = parent.get(cur); }
        return path;
    }

    // ── DFS → traversal order ───────────────────────────────────────────────
    public static List<String> dfs(String src) {
        List<String> order = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        dfsHelper(src, visited, order);
        return order;
    }

    private static void dfsHelper(String node, Set<String> visited, List<String> order) {
        visited.add(node); order.add(node);
        for (int[] edge : ADJ.getOrDefault(node, Collections.emptyList())) {
            String nb = HOSPITALS[edge[0]];
            if (!visited.contains(nb)) dfsHelper(nb, visited, order);
        }
    }

    public static class DijkstraResult {
        public List<String> path;
        public int distance;
        public DijkstraResult(List<String> path, int distance) {
            this.path = path; this.distance = distance;
        }
    }
}