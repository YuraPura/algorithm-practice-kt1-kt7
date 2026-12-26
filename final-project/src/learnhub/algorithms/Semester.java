package learnhub.algorithms;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

/** Планирование семестра и расписания аудитории. */
public class Semester {
    /** Курс с целой трудоёмкостью и пользой. */
    public record Course(String name, int hours, int benefit) {
        /** Проверяет параметры курса. */
        public Course {
            if (name == null || name.isBlank() || hours <= 0 || benefit < 0) {
                throw new IllegalArgumentException("Неверные параметры курса");
            }
        }
    }

    /** Итог выбора курсов. */
    public record Plan(List<Course> courses, int hours, long benefit) { }

    /** Занятие, интервал [start, end). */
    public record Lecture(String name, int start, int end) {
        /** Проверяет границы интервала. */
        public Lecture {
            if (name == null || name.isBlank() || start < 0 || end <= start) {
                throw new IllegalArgumentException("Неверный интервал");
            }
        }
    }

    private static void validate(List<Course> courses, int limit) {
        if (limit < 0 || limit > 10000 || courses.size() > 1000
                || (long) (courses.size() + 1) * (limit + 1) > 5_000_000) {
            throw new IllegalArgumentException("Слишком большой или отрицательный лимит");
        }
    }

    /** Точный 0/1 рюкзак: каждый курс можно взять только один раз. */
    public static Plan optimal(List<Course> courses, int limit) {
        validate(courses, limit);
        long[][] dp = new long[courses.size() + 1][limit + 1];
        for (int i = 1; i <= courses.size(); i++) {
            Course c = courses.get(i - 1);
            for (int h = 0; h <= limit; h++) {
                dp[i][h] = dp[i - 1][h];
                if (c.hours <= h) {
                    dp[i][h] = Math.max(dp[i][h], dp[i - 1][h - c.hours] + c.benefit);
                }
            }
        }
        List<Course> selected = new ArrayList<>();
        int remaining = limit;
        for (int i = courses.size(); i > 0; i--) {
            if (dp[i][remaining] != dp[i - 1][remaining]) {
                Course c = courses.get(i - 1);
                selected.add(c);
                remaining -= c.hours;
            }
        }
        return new Plan(List.copyOf(selected), limit - remaining, dp[courses.size()][limit]);
    }

    /** Быстрый режим: приоритет отношения пользы к часам, не всегда оптимален. */
    public static Plan greedy(List<Course> courses, int limit) {
        validate(courses, limit);
        Course[] sorted = courses.toArray(new Course[0]);
        Sorts.merge(sorted, (a, b) -> Long.compare(
                (long) b.benefit * a.hours, (long) a.benefit * b.hours));
        List<Course> selected = new ArrayList<>();
        int hours = 0;
        long benefit = 0;
        for (Course c : sorted) {
            if (c.benefit > 0 && c.hours <= limit - hours) {
                selected.add(c);
                hours += c.hours;
                benefit += c.benefit;
            }
        }
        return new Plan(List.copyOf(selected), hours, benefit);
    }

    /** Выбирает максимум непересекающихся занятий: сначала самое раннее окончание. */
    public static List<Lecture> schedule(List<Lecture> lectures) {
        Lecture[] sorted = lectures.toArray(new Lecture[0]);
        Sorts.merge(sorted, Comparator.comparingInt(Lecture::end));
        List<Lecture> result = new ArrayList<>();
        int end = 0;
        for (Lecture lecture : sorted) {
            if (lecture.start >= end) {
                result.add(lecture);
                end = lecture.end;
            }
        }
        return result;
    }
}
