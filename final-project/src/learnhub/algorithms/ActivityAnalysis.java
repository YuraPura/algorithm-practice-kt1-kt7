package learnhub.algorithms;

import java.util.Comparator;

/** Скользящее окно и два указателя для аналитики активности. */
public class ActivityAnalysis {
    /** Начало окна (с 0) и сумма. */
    public record Window(int start, int length, long sum) { }

    /** Два значения из разных позиций и их сумма. */
    public record Pair(int first, int second, long sum) { }

    /** Ищет k соседних дней с максимальной суммой за O(n). */
    public static Window peak(int[] values, int k) {
        if (k <= 0 || k > values.length) {
            throw new IllegalArgumentException("Размер окна должен быть от 1 до числа дней");
        }
        long sum = 0;
        for (int i = 0; i < k; i++) {
            sum += values[i];
        }
        long best = sum;
        int start = 0;
        for (int i = k; i < values.length; i++) {
            sum += (long) values[i] - values[i - k];
            if (sum > best) {
                best = sum;
                start = i - k + 1;
            }
        }
        return new Window(start, k, best);
    }

    /** Ищет ближайшую к цели сумму пары; O(n log n) с сортировкой, O(n) после неё. */
    public static Pair closest(int[] values, int target) {
        if (values.length < 2) {
            throw new IllegalArgumentException("Для пары нужны минимум два значения");
        }
        Integer[] sorted = new Integer[values.length];
        for (int i = 0; i < values.length; i++) {
            sorted[i] = values[i];
        }
        Sorts.merge(sorted, Comparator.naturalOrder());
        int left = 0;
        int right = sorted.length - 1;
        Pair best = null;
        while (left < right) {
            long sum = (long) sorted[left] + sorted[right];
            if (best == null || Math.abs(sum - target) < Math.abs(best.sum - target)) {
                best = new Pair(sorted[left], sorted[right], sum);
            }
            if (sum == target) {
                break;
            }
            if (sum < target) {
                left++;
            } else {
                right--;
            }
        }
        return best;
    }
}
