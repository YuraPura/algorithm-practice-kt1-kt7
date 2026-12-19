import java.util.*;

public class Kt7 {
    public record FlightEdge(int to,int cost,int batteryUsage) {
        public FlightEdge {
            if (cost<0 || batteryUsage<0) throw new IllegalArgumentException("Negative edge");
        }
    }
    public static class Graph {
        public final Map<Integer,List<FlightEdge>> adjacency=new HashMap<>();
        public final Set<Integer> chargingStations=new HashSet<>();
        public void addEdge(int from,int to,int cost,int usage) {
            adjacency.computeIfAbsent(from,k->new ArrayList<>()).add(new FlightEdge(to,cost,usage));
            adjacency.computeIfAbsent(to,k->new ArrayList<>());
        }
    }
    private record State(int station,int battery) {}
    private record Entry(State state,long cost) {}
    public static int minCostRoute(Graph graph,int start,int destination,int batteryCapacity) {
        if (batteryCapacity<0) throw new IllegalArgumentException("Negative capacity");
        Map<State,Long> best=new HashMap<>();
        PriorityQueue<Entry> q=new PriorityQueue<>(Comparator.comparingLong(Entry::cost));
        State initial=new State(start,batteryCapacity);
        best.put(initial,0L); q.add(new Entry(initial,0));
        while (!q.isEmpty()) {
            Entry entry=q.remove(); State state=entry.state();
            if (entry.cost()!=best.get(state)) continue;
            if (state.station()==destination) return Math.toIntExact(entry.cost());
            for (FlightEdge e:graph.adjacency.getOrDefault(state.station(),List.of())) {
                if (e.batteryUsage()>state.battery()) continue;
                int battery=graph.chargingStations.contains(e.to()) ? batteryCapacity : state.battery()-e.batteryUsage();
                State next=new State(e.to(),battery);
                long cost=entry.cost()+e.cost();
                if (cost<best.getOrDefault(next,Long.MAX_VALUE)) {
                    best.put(next,cost); q.add(new Entry(next,cost));
                }
            }
        }
        return -1;
    }
    public static void main(String[] args) {
        Graph g=new Graph();
        g.addEdge(0,1,1,4); g.addEdge(0,2,3,2); g.addEdge(2,1,1,1);
        g.addEdge(1,3,1,3); g.addEdge(0,3,9,5);
        g.chargingStations.add(2);
        Kt1.check(minCostRoute(g,0,3,5)==5);
        Kt1.check(minCostRoute(g,0,3,1)==-1);
        Kt1.check(minCostRoute(g,0,0,0)==0);
        g.chargingStations.clear();
        Kt1.check(minCostRoute(g,0,3,5)==9);
        System.out.println("KT7 tests passed");
    }
}
