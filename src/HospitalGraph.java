import java.util.*;

public class HospitalGraph {

    private static final java.util.Map<String, String> COORDS =
    new java.util.LinkedHashMap<>();

    static {

        COORDS.put("AIIMS Delhi",
            "77.21024086713135,28.56732478104681");

        COORDS.put("Apollo",
            "77.33203917866072,28.595607409532352");

        COORDS.put("Safdarjung",
            "77.20686240444665,28.569458216445852");

        COORDS.put("Max Hospital",
            "77.21194366529389,28.52743878644922");

        COORDS.put("Fortis",
            "77.07229352457145,28.457932153690713");

        COORDS.put("Sir Ganga Ram",
            "77.18955086059218,28.638877153842426");

        COORDS.put("RML Hospital",
            "77.20221046511665,28.625911951003673");

        COORDS.put("GTB Hospital",
            "77.3094550594754,28.684449276166703");
    }   

    public static final String[] HOSPITALS = {
        "AIIMS Delhi", "Apollo", "Safdarjung", "Max Hospital",
        "Fortis", "Sir Ganga Ram", "RML Hospital", "GTB Hospital"
    };

    public static final Map<String, List<int[]>> ADJ = new LinkedHashMap<>();
    
    public static final Map<String, Integer> INDEX = new LinkedHashMap<>();

    static {
        for (int i = 0; i < HOSPITALS.length; i++) INDEX.put(HOSPITALS[i], i);

        addEdge(
    "AIIMS Delhi",
    "Safdarjung",
    road("AIIMS Delhi", "Safdarjung", 4)
);

addEdge(
    "AIIMS Delhi",
    "Apollo",
    road("AIIMS Delhi", "Apollo", 8)
);

addEdge(
    "AIIMS Delhi",
    "Sir Ganga Ram",
    road("AIIMS Delhi", "Sir Ganga Ram", 6)
);

addEdge(
    "Apollo",
    "Max Hospital",
    road("Apollo", "Max Hospital", 3)
);

addEdge(
    "Apollo",
    "Fortis",
    road("Apollo", "Fortis", 5)
);

addEdge(
    "Safdarjung",
    "RML Hospital",
    road("Safdarjung", "RML Hospital", 7)
);

addEdge(
    "Safdarjung",
    "Sir Ganga Ram",
    road("Safdarjung", "Sir Ganga Ram", 9)
);

addEdge(
    "Max Hospital",
    "Fortis",
    road("Max Hospital", "Fortis", 2)
);

addEdge(
    "Max Hospital",
    "GTB Hospital",
    road("Max Hospital", "GTB Hospital", 11)
);

addEdge(
    "Fortis",
    "GTB Hospital",
    road("Fortis", "GTB Hospital", 6)
);

addEdge(
    "RML Hospital",
    "GTB Hospital",
    road("RML Hospital", "GTB Hospital", 8)
);
    }

    private static void addEdge(String u, String v, int w) {
        ADJ.computeIfAbsent(u, k -> new ArrayList<>()).add(new int[]{INDEX.get(v), w});
        ADJ.computeIfAbsent(v, k -> new ArrayList<>()).add(new int[]{INDEX.get(u), w});
        for (String h : HOSPITALS) ADJ.putIfAbsent(h, new ArrayList<>());
    }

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

    public static String compareAlgorithms(String src, String dest) {

        StringBuilder sb = new StringBuilder();

        DijkstraResult dijkstra = dijkstra(src, dest);
        List<String> bfsPath = bfs(src, dest);

        sb.append("⚡ DIJKSTRA\n");
        sb.append("Path: ");
        sb.append(String.join(" -> ", dijkstra.path));
        sb.append("\n");
        sb.append("Distance: ");
        sb.append(dijkstra.distance);
        sb.append(" km\n\n");

        sb.append("🔵 BFS\n");
        sb.append("Path: ");
        sb.append(String.join(" -> ", bfsPath));
        sb.append("\n");
        sb.append("Hops: ");
        sb.append(Math.max(0, bfsPath.size() - 1));
        sb.append("\n\n");

        sb.append("🔴 DFS Traversal From ");
        sb.append(src);
        sb.append("\n");
        sb.append(String.join(" -> ", dfs(src)));

        return sb.toString();
    }

    public static class DijkstraResult {
        public List<String> path;
        public int distance;
        public DijkstraResult(List<String> path, int distance) {
            this.path = path; this.distance = distance;
        }
    }

    private static int road(String from,String to,int fallback) {

        try {

            String src = COORDS.get(from);
            String dst = COORDS.get(to);

            if (src == null || dst == null)
                return fallback;

            int km = OSRMUtil.getDistanceKm(src, dst);
            System.out.println(from + " -> " + to + " = " + km + " km");

            if (km > 0)
                return km;

        }
        catch (Exception e)
        {
            System.out.println("OSRM failed for "+ from + " -> " + to);
        }

        return fallback;
    }

    public static int getLiveDistance(
        String from,
        String to) {

        String src = COORDS.get(from);
        String dst = COORDS.get(to);

        if (src == null || dst == null)
            return -1;

        return OSRMUtil.getDistanceKm(src, dst);
    }

    public static int getPathETA(List<String> path) {
        int totalETA = 0;

        for (int i = 0; i < path.size() - 1; i++) {

            String from = path.get(i);
            String to   = path.get(i + 1);
            String src = COORDS.get(from);
            String dst = COORDS.get(to);

            if (src == null || dst == null)
                continue;

            OSRMUtil.OSRMResult result =OSRMUtil.getDistanceAndETA(src,dst);

            if (result.durationMin > 0)
                totalETA += result.durationMin;
        }
        return totalETA;
    }

    public static int getLiveETA(String from,String to) {

        String src = COORDS.get(from);
        String dst = COORDS.get(to);

        if (src == null || dst == null)
            return -1;

        OSRMUtil.OSRMResult result =OSRMUtil.getDistanceAndETA(src,dst);
        return result.durationMin;
    }
}