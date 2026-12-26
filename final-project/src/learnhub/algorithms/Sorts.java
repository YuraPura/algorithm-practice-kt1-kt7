package learnhub.algorithms;

import java.util.Comparator;

/** Собственные сортировки для небольших и больших массивов. */
public class Sorts {
    /** Устойчивая сортировка вставками: O(n²), почти отсортированный массив - O(n + I). */
    public static <T> void insertion(T[] array, Comparator<T> comparator) {
        for (int i = 1; i < array.length; i++) {
            T value = array[i];
            int j = i - 1;
            while (j >= 0 && comparator.compare(array[j], value) > 0) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = value;
        }
    }

    /** Устойчивая сортировка слиянием: O(n log n), O(n) памяти. */
    public static <T> void merge(T[] array, Comparator<T> comparator) {
        merge(array, array.clone(), 0, array.length, comparator);
    }

    private static <T> void merge(T[] a, T[] temp, int left, int right,
                                  Comparator<T> comparator) {
        if (right - left <= 1) {
            return;
        }
        int middle = left + (right - left) / 2;
        merge(a, temp, left, middle, comparator);
        merge(a, temp, middle, right, comparator);
        int i = left;
        int j = middle;
        for (int k = left; k < right; k++) {
            if (j == right || (i < middle && comparator.compare(a[i], a[j]) <= 0)) {
                temp[k] = a[i++];
            } else {
                temp[k] = a[j++];
            }
        }
        System.arraycopy(temp, left, a, left, right - left);
    }
}
