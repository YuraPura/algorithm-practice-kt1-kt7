import java.util.Arrays;
import java.util.Random;

public class Kt2 {
    private static final Random RANDOM = new Random();
    public static void mergeSort(int[] arr, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }
    private static void merge(int[] arr, int left, int mid, int right) {
        int[] tmp = new int[right - left + 1];
        int i = left, j = mid + 1, k = 0;
        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) {
                tmp[k++] = arr[i++];
            } else {
                tmp[k++] = arr[j++];
            }
        }
        while (i <= mid) tmp[k++] = arr[i++];
        while (j <= right) tmp[k++] = arr[j++];
        System.arraycopy(tmp, 0, arr, left, tmp.length);
    }
    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
    public static void quickSort(int[] arr, int low, int high) {
        if (low >= high) {
            return;
        }
        int pivot = arr[low + RANDOM.nextInt(high - low + 1)];
        int left = low;
        int right = high;
        while (left <= right) {
            while (arr[left] < pivot) left++;
            while (arr[right] > pivot) right--;
            if (left <= right) {
                swap(arr, left, right);
                left++;
                right--;
            }
        }
        quickSort(arr, low, right);
        quickSort(arr, left, high);
    }
    public static int binarySearch(int[] arr, int target) {
        int l = 0, r = arr.length-1;
        while (l <= r) {
            int m = l+(r-l)/2;
            if (arr[m] == target) return m;
            if (arr[m] < target) l = m+1; else r = m-1;
        }
        return -1;
    }
    public static int lowerBound(int[] arr, int target) { return bound(arr, target, false); }
    public static int upperBound(int[] arr, int target) { return bound(arr, target, true); }
    private static int bound(int[] arr, int target, boolean upper) {
        int l = 0, r = arr.length;
        while (l < r) {
            int m = l+(r-l)/2;
            if (arr[m] < target || upper && arr[m] == target) l = m+1; else r = m;
        }
        return l;
    }
    static void verify(int[] data) {
        int[] a = data.clone(), b = data.clone(), expected = data.clone();
        Arrays.sort(expected);
        mergeSort(a, 0, a.length-1); quickSort(b, 0, b.length-1);
        Kt1.check(Arrays.equals(a, expected) && Arrays.equals(b, expected));
        for (int x = -6; x <= 10; x++) {
            int result = binarySearch(a, x), reference = Arrays.binarySearch(expected, x);
            Kt1.check((result < 0 && reference < 0) || result >= 0 && a[result] == x && reference >= 0);
            int less = 0, equal = 0;
            for (int v : a) { if (v < x) less++; if (v == x) equal++; }
            Kt1.check(lowerBound(a,x) == less && upperBound(a,x) == less+equal);
        }
    }
    public static void main(String[] args) {
        for (int[] arr : new int[][]{{},{5},{3,1,2},{5,4,3,2,1},{2,2,1,1,3},{1,2,3,4,5,6,7,8,9,10}}) verify(arr);
        verify(new int[]{3, 3, 3, 3, 3});
        System.out.println("KT2 tests passed");
    }
}
