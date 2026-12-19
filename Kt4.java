import java.util.*;

public class Kt4 {
    public record Edge(int to, int weight) {}
    private record Entry(int vertex, long distance) {}
    public static class Graph {
        private final Map<Integer,List<Edge>> adjacency = new LinkedHashMap<>();
        private final Map<Integer,List<Integer>> connections = new HashMap<>();

        public void addVertex(int v) {
            adjacency.computeIfAbsent(v, key -> new ArrayList<>());
            connections.computeIfAbsent(v, key -> new ArrayList<>());
        }

        public void addEdge(int from, int to, int weight) {
            if (weight < 0) throw new IllegalArgumentException("Negative weight");
            addVertex(from);
            addVertex(to);
            adjacency.get(from).add(new Edge(to, weight));
            connections.get(from).add(to);
            connections.get(to).add(from);
        }
        public List<Edge> getNeighbors(int v) { return List.copyOf(adjacency.getOrDefault(v,List.of())); }
        private void require(int v) {
            if (!adjacency.containsKey(v)) throw new IllegalArgumentException("Unknown vertex");
        }
        public List<Integer> dfs(int start) {
            require(start);
            List<Integer> out = new ArrayList<>();
            dfs(start,new HashSet<>(),out);
            return out;
        }
        private void dfs(int v, Set<Integer> seen, List<Integer> out) {
            if (!seen.add(v)) return;
            out.add(v);
            for (Edge e : adjacency.get(v)) dfs(e.to(),seen,out);
        }
        public List<Integer> bfs(int start) {
            require(start);
            List<Integer> out = new ArrayList<>();
            Set<Integer> seen = new HashSet<>();
            Queue<Integer> q = new ArrayDeque<>();
            q.add(start); seen.add(start);
            while (!q.isEmpty()) {
                int v = q.remove(); out.add(v);
                for (Edge e : adjacency.get(v)) if (seen.add(e.to())) q.add(e.to());
            }
            return out;
        }
        public int countConnectedComponents() {
            Set<Integer> seen = new HashSet<>();
            int count = 0;
            for (int v : connections.keySet()) {
                if (!seen.add(v)) continue;
                count++;
                Queue<Integer> queue = new ArrayDeque<>();
                queue.add(v);
                while (!queue.isEmpty()) {
                    for (int neighbor : connections.get(queue.remove())) {
                        if (seen.add(neighbor)) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
            return count;
        }
        public boolean hasCycle() {
            Set<Integer> seen = new HashSet<>();
            Set<Integer> active = new HashSet<>();
            for (int v : adjacency.keySet()) {
                if (!seen.contains(v) && cycle(v, seen, active)) return true;
            }
            return false;
        }
        private boolean cycle(int v, Set<Integer> seen, Set<Integer> active) {
            seen.add(v);
            active.add(v);
            for (Edge e : adjacency.get(v)) {
                int u = e.to();
                if (active.contains(u)) return true;
                if (!seen.contains(u) && cycle(u, seen, active)) {
                    return true;
                }
            }
            active.remove(v);
            return false;
        }
        public Map<Integer,Long> dijkstra(int start) {
            require(start);
            Map<Integer,Long> distances = new LinkedHashMap<>();
            adjacency.keySet().forEach(v -> distances.put(v,Long.MAX_VALUE));
            distances.put(start,0L);
            PriorityQueue<Entry> q = new PriorityQueue<>(Comparator.comparingLong(Entry::distance));
            q.add(new Entry(start,0));
            while (!q.isEmpty()) {
                Entry entry = q.remove();
                if (entry.distance() != distances.get(entry.vertex())) continue;
                for (Edge e : adjacency.get(entry.vertex())) {
                    long candidate = entry.distance()+e.weight();
                    if (candidate < distances.get(e.to())) {
                        distances.put(e.to(),candidate);
                        q.add(new Entry(e.to(),candidate));
                    }
                }
            }
            return distances;
        }
    }
    public static void main(String[] args) {
        Graph g = new Graph();
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(2, 1, 2);
        g.addEdge(1, 3, 5);
        g.addEdge(3, 4, 1);
        g.addVertex(5);
        Kt1.check(new HashSet<>(g.dfs(0)).equals(Set.of(0,1,2,3,4)));
        Kt1.check(new HashSet<>(g.bfs(0)).equals(Set.of(0,1,2,3,4)));
        Kt1.check(g.countConnectedComponents() == 2 && !g.hasCycle());
        Kt1.check(g.dijkstra(0).equals(Map.of(0,0L,1,3L,2,1L,3,8L,4,9L,5,Long.MAX_VALUE)));
        g.addEdge(1, 0, 1);
        Kt1.check(g.hasCycle());
        System.out.println("KT4 tests passed");
    }
}
