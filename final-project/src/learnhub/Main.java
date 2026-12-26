package learnhub;

import learnhub.algorithms.*;
import learnhub.model.Student;
import learnhub.structure.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/** Консольное приложение LearnHub. */
public class Main {
    private final Scanner input = new Scanner(System.in);
    private final LessonHistory history = new LessonHistory();
    private final StudentCatalog catalog = new StudentCatalog();

    /** Создаёт приложение с небольшим учебным каталогом. */
    public Main() {
        catalog.add(new Student(20, "Анна", 83));
        catalog.add(new Student(10, "Иван", 65));
        catalog.add(new Student(30, "Олег", 95));
        catalog.add(new Student(25, "Мария", 83));
    }

    /** Запуск меню или автоматической демонстрации. */
    public static void main(String[] args) {
        Main app = new Main();
        if (args.length == 1 && args[0].equals("--demo")) {
            app.demo();
        } else {
            app.menu();
        }
    }

    private String line(String prompt) {
        System.out.print(prompt + ": ");
        if (!input.hasNextLine()) {
            throw new java.util.NoSuchElementException("Ввод завершён");
        }
        return input.nextLine().trim();
    }

    private int number(String prompt) {
        try {
            return Integer.parseInt(line(prompt));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Введите целое число");
        }
    }

    private int[] numbers(String prompt) {
        String text = line(prompt);
        if (text.isEmpty()) {
            return new int[0];
        }
        String[] parts = text.split("\\s+");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                values[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Введите целые числа через пробел");
            }
        }
        return values;
    }

    private int size(String prompt, int max) {
        int count = number(prompt);
        if (count < 0 || count > max) {
            throw new IllegalArgumentException("Число должно быть от 0 до " + max);
        }
        return count;
    }

    private void menu() {
        while (true) {
            System.out.println("""

                    LearnHub | образовательная платформа
                    1. История уроков
                    2. Каталог студентов
                    3. Рейтинг и замеры сортировок
                    4. Граф курсов
                    5. План семестра и расписание
                    6. Аналитика активности
                    7. Траектории обучения
                    8. Сквозная демонстрация
                    0. Выход""");
            try {
                switch (number("Выбор")) {
                    case 0 -> { return; }
                    case 1 -> navigation();
                    case 2 -> students();
                    case 3 -> ratingMenu();
                    case 4 -> graphInput();
                    case 5 -> semesterInput();
                    case 6 -> activityInput();
                    case 7 -> trajectoryInput();
                    case 8 -> demo();
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Ошибка: " + ex.getMessage());
            } catch (java.util.NoSuchElementException ex) {
                System.out.println("Ввод завершён.");
                return;
            }
        }
    }

    private void navigation() {
        int choice = number("1 - открыть урок, 2 - назад, 3 - текущий урок");
        switch (choice) {
            case 1 -> {
                history.visit(line("Название урока"));
                System.out.println("Открыт: " + history.current());
            }
            case 2 -> {
                String lesson = history.back();
                System.out.println(lesson == null ? "История пуста" : "Возврат: " + lesson);
            }
            case 3 -> System.out.println("Текущий: " + history.current());
            default -> throw new IllegalArgumentException("Нет такого действия");
        }
    }

    private static void printStudents(Iterable<Student> list) {
        System.out.printf("%-6s %-16s %8s%n", "ID", "Имя", "Баллы");
        for (Student s : list) {
            System.out.printf("%-6d %-16s %8d%n", s.id(), s.name(), s.score());
        }
    }

    private void students() {
        int choice = number("1 - добавить, 2 - поиск, 3 - вывести по ID");
        switch (choice) {
            case 1 -> {
                Student s = new Student(number("ID"), line("Имя"), number("Баллы"));
                catalog.add(s);
                System.out.println("Студент добавлен.");
            }
            case 2 -> {
                Student s = catalog.find(number("ID"));
                System.out.println(s == null ? "Студент не найден" : s);
            }
            case 3 -> printStudents(catalog.ordered());
            default -> throw new IllegalArgumentException("Нет такого действия");
        }
    }

    private void ratingMenu() {
        int choice = number("1 - рейтинг, 2 - место по ID, 3 - диапазон, 4 - порог, 5 - замеры");
        Rating rating = new Rating(catalog.ordered());
        switch (choice) {
            case 1 -> printStudents(Arrays.asList(rating.ranked()));
            case 2 -> {
                int rank = rating.rank(catalog.find(number("ID")));
                System.out.println(rank < 0 ? "Студент не найден" : "Место: " + rank);
            }
            case 3 -> printStudents(Arrays.asList(rating.range(
                    number("От балла"), number("До балла"))));
            case 4 -> {
                Student s = rating.firstAtLeast(number("Порог"));
                System.out.println(s == null ? "Подходящих нет" : s);
            }
            case 5 -> Benchmark.run();
            default -> throw new IllegalArgumentException("Нет такого действия");
        }
    }

    private void graphInput() {
        CourseGraph graph = new CourseGraph(size("Число курсов", 10000));
        int edges = size("Число зависимостей", 50000);
        for (int i = 0; i < edges; i++) {
            int[] edge = numbers("Зависимость: от до часы");
            if (edge.length != 3) {
                throw new IllegalArgumentException("Нужно три числа");
            }
            graph.addEdge(edge[0], edge[1], edge[2]);
        }
        printGraph(graph, number("Начальный курс"));
    }

    private static void printGraph(CourseGraph graph, int start) {
        System.out.println("BFS: " + graph.bfs(start));
        System.out.println("DFS: " + graph.dfs(start));
        System.out.println("Независимые треки: " + graph.components());
        System.out.println("Цикл: " + (graph.hasCycle() ? "есть" : "нет"));
        long[] distance = graph.shortestPaths(start);
        System.out.printf("%-8s %-16s%n", "Курс", "Минимум часов");
        for (int i = 0; i < distance.length; i++) {
            System.out.printf("%-8d %-16s%n", i,
                    distance[i] == Long.MAX_VALUE ? "недостижим" : distance[i]);
        }
    }

    private void semesterInput() {
        int choice = number("1 - выбор курсов, 2 - расписание аудитории");
        if (choice == 1) {
            List<Semester.Course> courses = new ArrayList<>();
            int count = size("Число курсов", 1000);
            for (int i = 0; i < count; i++) {
                courses.add(new Semester.Course(line("Название"), number("Часы"),
                        number("Польза")));
            }
            printPlans(courses, number("Лимит часов"));
        } else if (choice == 2) {
            List<Semester.Lecture> lectures = new ArrayList<>();
            int count = size("Число занятий", 10000);
            for (int i = 0; i < count; i++) {
                lectures.add(new Semester.Lecture(line("Название"), number("Начало"),
                        number("Конец")));
            }
            System.out.println("Расписание: " + Semester.schedule(lectures));
        } else {
            throw new IllegalArgumentException("Нет такого действия");
        }
    }

    private static void printPlans(List<Semester.Course> courses, int limit) {
        Semester.Plan optimal = Semester.optimal(courses, limit);
        Semester.Plan greedy = Semester.greedy(courses, limit);
        System.out.printf("%-12s %8s %8s  %s%n", "Режим", "Часы", "Польза", "Курсы");
        printPlan("Точный", optimal);
        printPlan("Быстрый", greedy);
    }

    private static void printPlan(String label, Semester.Plan p) {
        List<String> names = new ArrayList<>();
        for (Semester.Course course : p.courses()) {
            names.add(course.name());
        }
        System.out.printf("%-12s %8d %8d  %s%n", label, p.hours(), p.benefit(), names);
    }

    private void activityInput() {
        int choice = number("1 - окно активности, 2 - пара студентов по баллам");
        if (choice == 1) {
            int[] data = numbers("Баллы по дням через пробел");
            int k = number("Размер окна");
            System.out.println(ActivityAnalysis.peak(data, k));
        } else if (choice == 2) {
            int[] scores = numbers("Баллы студентов через пробел");
            System.out.println(ActivityAnalysis.closest(scores, number("Целевая сумма")));
        } else {
            throw new IllegalArgumentException("Нет такого действия");
        }
    }

    private void trajectoryInput() {
        int n = number("Число модулей (0..80)");
        System.out.println("Число траекторий: " + Trajectories.count(n));
        if (n <= 35) {
            compareTrajectories(n);
        }
    }

    private static void compareTrajectories(int n) {
        long start = System.nanoTime();
        long slow = Trajectories.naive(n);
        double slowMs = (System.nanoTime() - start) / 1e6;
        start = System.nanoTime();
        long fast = Trajectories.count(n);
        double fastMs = (System.nanoTime() - start) / 1e6;
        System.out.printf("N=%d: наивный = %d (%.4f мс), мемоизация = %d (%.4f мс)%n",
                n, slow, slowMs, fast, fastMs);
    }

    private static CourseGraph exampleGraph() {
        CourseGraph graph = new CourseGraph(6);
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 2, 1);
        graph.addEdge(2, 1, 2);
        graph.addEdge(1, 3, 5);
        graph.addEdge(3, 4, 1);
        return graph;
    }

    private void demo() {
        System.out.println("\n=== LearnHub | демонстрация всех модулей ===");
        System.out.println("\nBR-1. История уроков");
        LessonHistory demoHistory = new LessonHistory();
        System.out.println("Пустая история: " + (demoHistory.back() == null ? "нет уроков" : "ошибка"));
        demoHistory.visit("Java");
        demoHistory.visit("Структуры данных");
        demoHistory.visit("Графы");
        System.out.println("Открыт: " + demoHistory.current());
        System.out.println("Назад: " + demoHistory.back());
        System.out.println("Назад: " + demoHistory.back());

        System.out.println("\nBR-2. Каталог студентов (сортировка по ID без TreeMap)");
        printStudents(catalog.ordered());
        System.out.println("Поиск 20: " + catalog.find(20));
        System.out.println("Поиск 999: " + (catalog.find(999) == null ? "не найден" : "найден"));

        System.out.println("\nBR-3. Рейтинг из каталога");
        Rating rating = new Rating(catalog.ordered());
        printStudents(Arrays.asList(rating.ranked()));
        System.out.println("Место студента 20: " + rating.rank(catalog.find(20)));
        System.out.println("Диапазон 70..90:");
        Student[] group = rating.range(70, 90);
        printStudents(Arrays.asList(group));
        System.out.println("Первый с баллом >= 90: " + rating.firstAtLeast(90));
        Benchmark.run();

        System.out.println("\nBR-4. Граф пререквизитов (курс 5 изолирован)");
        CourseGraph graph = exampleGraph();
        printGraph(graph, 0);
        graph.addEdge(4, 0, 1);
        System.out.println("После добавления 4 -> 0 цикл: " + graph.hasCycle());

        System.out.println("\nBR-5. План семестра, лимит 10 часов");
        List<Semester.Course> courses = List.of(
                new Semester.Course("Java", 6, 12),
                new Semester.Course("SQL", 5, 9),
                new Semester.Course("Алгоритмы", 5, 9));
        printPlans(courses, 10);
        System.out.println("Вторая выборка (лимит 5 часов):");
        printPlans(courses, 5);
        List<Semester.Lecture> lectures = List.of(new Semester.Lecture("A", 0, 3),
                new Semester.Lecture("B", 1, 2), new Semester.Lecture("C", 2, 4),
                new Semester.Lecture("D", 4, 5));
        System.out.println("Расписание без пересечений: " + Semester.schedule(lectures));

        System.out.println("\nBR-6. Аналитика активности");
        System.out.println("Окно [2, 7, 4, 9, 1], k=2: "
                + ActivityAnalysis.peak(new int[]{2, 7, 4, 9, 1}, 2));
        int[] scores = new int[group.length];
        for (int i = 0; i < scores.length; i++) {
            scores[i] = group[i].score();
        }
        if (scores.length >= 2) {
            System.out.println("Сквозной сценарий: каталог -> рейтинг 70..90 -> пара, цель 170");
            System.out.println(ActivityAnalysis.closest(scores, 170));
        } else {
            System.out.println("Для сквозного сценария нужно два студента в диапазоне.");
        }

        System.out.println("\nBR-7. Траектории");
        compareTrajectories(32);
        System.out.println("Для 80 модулей: " + Trajectories.count(80));
        System.out.println("Пограничный случай N=0: " + Trajectories.count(0));
        try {
            ActivityAnalysis.peak(new int[]{1, 2}, 3);
        } catch (IllegalArgumentException ex) {
            System.out.println("Некорректный ввод обработан: " + ex.getMessage());
        }
    }
}
