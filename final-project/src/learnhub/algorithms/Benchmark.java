package learnhub.algorithms;

import learnhub.model.Student;
import java.util.Random;

/** Воспроизводимые данные и замеры обеих сортировок. */
public class Benchmark {
    private static Student[] generate(int n, boolean nearlySorted) {
        Random random = new Random(42);
        Student[] data = new Student[n];
        for (int i = 0; i < n; i++) {
            data[i] = new Student(i + 1, "Student " + (i + 1),
                    nearlySorted ? i : random.nextInt(10001));
        }
        if (nearlySorted && n > 2) {
            Student tmp = data[n / 2];
            data[n / 2] = data[n / 2 + 1];
            data[n / 2 + 1] = tmp;
        }
        return data;
    }

    private static double measure(Student[] source, boolean merge) {
        long best = Long.MAX_VALUE;
        for (int repeat = 0; repeat < 5; repeat++) {
            Student[] data = source.clone();
            long start = System.nanoTime();
            if (merge) {
                Sorts.merge(data, Rating.order());
            } else {
                Sorts.insertion(data, Rating.order());
            }
            long elapsed = System.nanoTime() - start;
            if (repeat > 0) {
                best = Math.min(best, elapsed);
            }
            for (int i = 1; i < data.length; i++) {
                if (Rating.order().compare(data[i - 1], data[i]) > 0) {
                    throw new IllegalStateException("Ошибка сортировки");
                }
            }
        }
        return best / 1_000_000.0;
    }

    /** Печатает замеры на почти отсортированных 20 и случайных 10 000/50 000 элементах. */
    public static void run() {
        System.out.printf("%-24s %12s %12s%n", "Данные", "Вставки, мс", "Слияние, мс");
        Student[] small = generate(20, true);
        Student[] medium = generate(10000, false);
        Student[] large = generate(50000, false);
        System.out.printf("%-24s %12.4f %12.4f%n", "20, почти по порядку",
                measure(small, false), measure(small, true));
        System.out.printf("%-24s %12.4f %12.4f%n", "10 000, случайные",
                measure(medium, false), measure(medium, true));
        System.out.printf("%-24s %12s %12.4f%n", "50 000, случайные",
                "не запускали", measure(large, true));
    }
}
