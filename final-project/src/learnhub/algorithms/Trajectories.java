package learnhub.algorithms;

/** Подсчёт способов завершить N модулей шагами по одному или два. */
public class Trajectories {
    /** Рекурсия с мемоизацией: O(n) времени и памяти, 0 <= n <= 80. */
    public static long count(int n) {
        if (n < 0 || n > 80) {
            throw new IllegalArgumentException("Число модулей: 0..80");
        }
        return memo(n, new long[n + 1]);
    }

    private static long memo(int n, long[] cache) {
        if (n <= 1) {
            return 1;
        }
        if (cache[n] == 0) {
            cache[n] = memo(n - 1, cache) + memo(n - 2, cache);
        }
        return cache[n];
    }

    /** Наивная рекурсия для сравнения; ограничена 35 модулями. */
    public static long naive(int n) {
        if (n < 0 || n > 35) {
            throw new IllegalArgumentException("Наивный расчёт: 0..35");
        }
        return slow(n);
    }

    private static long slow(int n) {
        if (n <= 1) {
            return 1;
        }
        return slow(n - 1) + slow(n - 2);
    }
}
