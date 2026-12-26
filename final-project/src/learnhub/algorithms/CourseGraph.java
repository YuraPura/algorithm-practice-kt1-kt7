package learnhub.algorithms;

import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/** Ориентированный граф курсов: ребро A -> B означает, что A открывает B. */
public class CourseGraph {
    private record Edge(int to, int hours) { }
    private record Distance(int vertex, long cost) { }

    private final List<List<Edge>> outgoing = new ArrayList<>();
    private final List<List<Integer>> incoming = new ArrayList<>();

    /** Создаёт граф для курсов с номерами от 0 до count-1. */
    public CourseGraph(int count) {
        if (count < 0 || count > 10000) {
            throw new IllegalArgumentException("Размер графа: 0..10000");
        }
        for (int i = 0; i < count; i++) {
            outgoing.add(new ArrayList<>());
            incoming.add(new ArrayList<>());
        }
    }

    private void check(int vertex) {
        if (vertex < 0 || vertex >= outgoing.size()) {
            throw new IllegalArgumentException("Курс не существует: " + vertex);
        }
    }

    /** Добавляет направленную зависимость с неотрицательной трудоёмкостью. */
    public void addEdge(int from, int to, int hours) {
        check(from);
        check(to);
        if (hours < 0) {
            throw new IllegalArgumentException("Отрицательная трудоёмкость");
        }
        outgoing.get(from).add(new Edge(to, hours));
        incoming.get(to).add(from);
    }

    /** Обход в ширину в порядке добавления зависимостей. */
    public List<Integer> bfs(int start) {
        check(start);
        List<Integer> result = new ArrayList<>();
        boolean[] seen = new boolean[outgoing.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        seen[start] = true;
        while (!queue.isEmpty()) {
            int v = queue.removeFirst();
            result.add(v);
            for (Edge e : outgoing.get(v)) {
                if (!seen[e.to]) {
                    seen[e.to] = true;
                    queue.addLast(e.to);
                }
            }
        }
        return result;
    }

    /** Итеративный DFS в глубину. */
    public List<Integer> dfs(int start) {
        check(start);
        List<Integer> result = new ArrayList<>();
        boolean[] seen = new boolean[outgoing.size()];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            int v = stack.pop();
            if (seen[v]) {
                continue;
            }
            seen[v] = true;
            result.add(v);
            List<Edge> edges = outgoing.get(v);
            for (int i = edges.size() - 1; i >= 0; i--) {
                int next = edges.get(i).to;
                if (!seen[next]) {
                    stack.push(next);
                }
            }
        }
        return result;
    }

    /** Считает слабые компоненты связности, игнорируя направление рёбер. */
    public int components() {
        int count = 0;
        boolean[] seen = new boolean[outgoing.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int start = 0; start < seen.length; start++) {
            if (seen[start]) {
                continue;
            }
            count++;
            seen[start] = true;
            queue.add(start);
            while (!queue.isEmpty()) {
                int v = queue.removeFirst();
                for (Edge e : outgoing.get(v)) {
                    if (!seen[e.to]) {
                        seen[e.to] = true;
                        queue.addLast(e.to);
                    }
                }
                for (int from : incoming.get(v)) {
                    if (!seen[from]) {
                        seen[from] = true;
                        queue.addLast(from);
                    }
                }
            }
        }
        return count;
    }

    /** Проверяет ориентированный цикл алгоритмом Кана (топологическая сортировка). */
    public boolean hasCycle() {
        int[] degree = new int[outgoing.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < degree.length; i++) {
            degree[i] = incoming.get(i).size();
            if (degree[i] == 0) {
                queue.add(i);
            }
        }
        int visited = 0;
        while (!queue.isEmpty()) {
            int v = queue.removeFirst();
            visited++;
            for (Edge e : outgoing.get(v)) {
                if (--degree[e.to] == 0) {
                    queue.addLast(e.to);
                }
            }
        }
        return visited != degree.length;
    }

    /** Дейкстра: расстояния от start; Long.MAX_VALUE означает недостижимость. */
    public long[] shortestPaths(int start) {
        check(start);
        long[] dist = new long[outgoing.size()];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[start] = 0;
        PriorityQueue<Distance> queue = new PriorityQueue<>(
                Comparator.comparingLong(Distance::cost));
        queue.add(new Distance(start, 0));
        while (!queue.isEmpty()) {
            Distance d = queue.poll();
            if (d.cost != dist[d.vertex]) {
                continue;
            }
            for (Edge e : outgoing.get(d.vertex)) {
                long next = d.cost + e.hours;
                if (next < dist[e.to]) {
                    dist[e.to] = next;
                    queue.add(new Distance(e.to, next));
                }
            }
        }
        return dist;
    }
}
