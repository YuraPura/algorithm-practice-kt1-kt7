package learnhub.algorithms;

import learnhub.model.Student;
import java.util.Comparator;
import java.util.List;
import java.util.Arrays;

/** Индекс рейтинга: баллы по возрастанию, при равенстве ID по убыванию. */
public class Rating {
    private static final Comparator<Student> ORDER = Comparator
            .comparingInt(Student::score)
            .thenComparing(Comparator.comparingInt(Student::id).reversed());
    private final Student[] students;

    /** Строит отсортированный снимок каталога. */
    public Rating(List<Student> catalog) {
        students = catalog.toArray(new Student[0]);
        if (students.length <= 32) {
            Sorts.insertion(students, ORDER);
        } else {
            Sorts.merge(students, ORDER);
        }
    }

    /** Готовый компаратор для замера обеих сортировок. */
    public static Comparator<Student> order() {
        return ORDER;
    }

    /** Возвращает рейтинг от лучшего к худшему; при равенстве баллов меньший ID выше. */
    public Student[] ranked() {
        Student[] result = students.clone();
        for (int i = 0, j = result.length - 1; i < j; i++, j--) {
            Student tmp = result[i];
            result[i] = result[j];
            result[j] = tmp;
        }
        return result;
    }

    /** Находит место конкретного студента бинарным поиском; -1, если его нет. */
    public int rank(Student student) {
        if (student == null) {
            return -1;
        }
        int left = 0;
        int right = students.length - 1;
        while (left <= right) {
            int middle = left + (right - left) / 2;
            int comparison = ORDER.compare(students[middle], student);
            if (comparison == 0) {
                return students.length - middle;
            }
            if (comparison < 0) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }
        return -1;
    }

    private int boundary(int score, boolean upper) {
        int left = 0;
        int right = students.length;
        while (left < right) {
            int middle = left + (right - left) / 2;
            int value = students[middle].score();
            if (value < score || (upper && value == score)) {
                left = middle + 1;
            } else {
                right = middle;
            }
        }
        return left;
    }

    /** Выбирает диапазон баллов включительно, за O(log n + k). */
    public Student[] range(int low, int high) {
        if (low > high) {
            throw new IllegalArgumentException("Нижняя граница больше верхней");
        }
        return Arrays.copyOfRange(students, boundary(low, false), boundary(high, true));
    }

    /** Возвращает первого студента с баллом не ниже порога. */
    public Student firstAtLeast(int score) {
        int index = boundary(score, false);
        return index == students.length ? null : students[index];
    }
}
