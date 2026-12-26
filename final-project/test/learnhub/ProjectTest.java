package learnhub;

import learnhub.algorithms.*;
import learnhub.model.Student;
import learnhub.structure.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Самодостаточные тесты без внешних библиотек. */
public class ProjectTest {
    private static int passed;

    private static void check(boolean value, String name) {
        if (!value) {
            throw new AssertionError(name);
        }
        passed++;
    }

    private static void rejects(Runnable action, String name) {
        try {
            action.run();
            throw new AssertionError(name);
        } catch (IllegalArgumentException ex) {
            passed++;
        }
    }

    /** Проверяет основной сценарий, границы и случайные наборы. */
    public static void main(String[] args) {
        LessonHistory history = new LessonHistory();
        check(history.back() == null, "empty history");
        history.visit("A");
        history.visit("B");
        history.visit("C");
        check(history.back().equals("B") && history.back().equals("A"), "LIFO");
        check(history.back() == null && history.current().equals("A"), "oldest lesson");
        rejects(() -> history.visit(" "), "empty lesson");

        StudentCatalog catalog = new StudentCatalog();
        check(catalog.ordered().isEmpty() && catalog.find(99) == null, "empty tree");
        Student a = new Student(3, "A", 80);
        Student b = new Student(1, "B", 80);
        Student c = new Student(2, "C", 100);
        catalog.add(a);
        catalog.add(b);
        catalog.add(c);
        check(catalog.find(2).equals(c), "find");
        check(catalog.ordered().equals(List.of(b, c, a)), "in-order");
        rejects(() -> catalog.add(a), "duplicate ID");
        check(catalog.find(99) == null, "missing ID");
        Rating rating = new Rating(catalog.ordered());
        check(Arrays.equals(rating.ranked(), new Student[]{c, b, a}), "rating ties");
        check(rating.rank(b) == 2 && rating.rank(a) == 3 && rating.rank(null) == -1, "rank");
        check(rating.range(80, 80).length == 2, "inclusive range");
        check(rating.range(81, 99).length == 0, "missing range");
        check(rating.firstAtLeast(81).equals(c), "threshold");
        check(rating.firstAtLeast(101) == null, "unreachable threshold");
        check(new Rating(List.of()).firstAtLeast(0) == null, "empty rating");
        rejects(() -> rating.range(90, 50), "reversed bounds");

        CourseGraph graph = new CourseGraph(6);
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 2, 1);
        graph.addEdge(2, 1, 2);
        graph.addEdge(1, 3, 5);
        graph.addEdge(3, 4, 1);
        check(graph.bfs(0).equals(List.of(0, 1, 2, 3, 4)), "BFS");
        check(graph.dfs(0).equals(List.of(0, 1, 3, 4, 2)), "DFS");
        check(graph.components() == 2 && !graph.hasCycle(), "components and DAG");
        check(Arrays.equals(graph.shortestPaths(0),
                new long[]{0, 3, 1, 8, 9, Long.MAX_VALUE}), "Dijkstra");
        graph.addEdge(4, 0, 1);
        check(graph.hasCycle(), "cycle");
        rejects(() -> graph.addEdge(0, 1, -1), "negative edge");
        rejects(() -> graph.bfs(6), "bad start");
        CourseGraph single = new CourseGraph(1);
        check(single.components() == 1 && single.shortestPaths(0)[0] == 0, "single vertex");
        single.addEdge(0, 0, 0);
        check(single.hasCycle(), "self loop");
        check(new CourseGraph(0).components() == 0 && !new CourseGraph(0).hasCycle(),
                "empty graph");

        List<Semester.Course> courses = List.of(new Semester.Course("A", 6, 12),
                new Semester.Course("B", 5, 9), new Semester.Course("C", 5, 9));
        check(Semester.optimal(courses, 10).benefit() == 18, "DP optimum");
        check(Semester.greedy(courses, 10).benefit() == 12, "greedy counterexample");
        check(Semester.optimal(courses, 0).courses().isEmpty(), "zero capacity");
        check(Semester.optimal(List.of(), 10).benefit() == 0, "no courses");
        rejects(() -> Semester.optimal(courses, -1), "bad capacity");
        check(Semester.schedule(List.of(new Semester.Lecture("A", 0, 3),
                new Semester.Lecture("B", 1, 2), new Semester.Lecture("C", 2, 4),
                new Semester.Lecture("D", 4, 5))).size() == 3, "interval scheduling");

        check(ActivityAnalysis.peak(new int[]{2, 7, 4, 9, 1}, 2)
                .equals(new ActivityAnalysis.Window(2, 2, 13)), "window");
        check(ActivityAnalysis.peak(new int[]{-3, -1}, 1).sum() == -1, "negative activity");
        check(ActivityAnalysis.closest(new int[]{2, 9, 5, 6}, 8).sum() == 8, "pair");
        rejects(() -> ActivityAnalysis.closest(new int[]{1}, 2), "no pair");
        rejects(() -> ActivityAnalysis.peak(new int[0], 1), "empty window");
        check(ActivityAnalysis.closest(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE}, 0)
                .sum() == 4294967294L, "long pair sum");
        check(Trajectories.count(0) == 1 && Trajectories.count(1) == 1
                && Trajectories.count(5) == 8, "recursion base cases");
        check(Trajectories.count(80) == 37889062373143906L, "N=80");
        rejects(() -> Trajectories.count(81), "out of range");
        for (int i = 0; i <= 20; i++) {
            check(Trajectories.count(i) == Trajectories.naive(i), "memo consistency");
        }

        randomChecks();
        System.out.println("Все проверки пройдены: " + passed);
    }

    private static void randomChecks() {
        Random random = new Random(42);
        for (int trial = 0; trial < 200; trial++) {
            int n = 2 + random.nextInt(20);
            int[] values = new int[n];
            Integer[] data = new Integer[n];
            for (int i = 0; i < n; i++) {
                values[i] = random.nextInt(101) - 50;
                data[i] = values[i];
            }
            Integer[] expected = data.clone();
            Integer[] inserted = data.clone();
            Arrays.sort(expected);
            Sorts.merge(data, Comparator.naturalOrder());
            Sorts.insertion(inserted, Comparator.naturalOrder());
            check(Arrays.equals(data, expected) && Arrays.equals(inserted, expected), "sort");

            int target = random.nextInt(101) - 50;
            long min = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    min = Math.min(min, Math.abs((long) values[i] + values[j] - target));
                }
            }
            check(Math.abs(ActivityAnalysis.closest(values, target).sum() - target) == min,
                    "pair vs brute force");

            int k = 1 + random.nextInt(n);
            long best = Long.MIN_VALUE;
            for (int i = 0; i + k <= n; i++) {
                long sum = 0;
                for (int j = i; j < i + k; j++) {
                    sum += values[j];
                }
                best = Math.max(best, sum);
            }
            check(ActivityAnalysis.peak(values, k).sum() == best, "window vs brute force");

            List<Semester.Course> courses = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                courses.add(new Semester.Course("C" + i, 1 + random.nextInt(8),
                        random.nextInt(20)));
            }
            int limit = random.nextInt(20);
            long bestBenefit = 0;
            for (int mask = 0; mask < (1 << courses.size()); mask++) {
                int hours = 0;
                long benefit = 0;
                for (int i = 0; i < courses.size(); i++) {
                    if ((mask & (1 << i)) != 0) {
                        hours += courses.get(i).hours();
                        benefit += courses.get(i).benefit();
                    }
                }
                if (hours <= limit) {
                    bestBenefit = Math.max(bestBenefit, benefit);
                }
            }
            Semester.Plan plan = Semester.optimal(courses, limit);
            check(plan.benefit() == bestBenefit && plan.hours() <= limit, "DP vs brute force");
            check(plan.courses().stream().mapToLong(Semester.Course::benefit).sum()
                    == plan.benefit(), "DP reconstruction");
        }
    }
}
