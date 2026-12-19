import java.util.Arrays;

public class Kt6 {
    public static int[] findPairWithSum(int[] sortedArr, int targetSum) {
        int left=0, right=sortedArr.length-1;
        while (left<right) {
            long sum=(long)sortedArr[left]+sortedArr[right];
            if (sum==targetSum) return new int[]{left,right};
            if (sum<targetSum) left++; else right--;
        }
        return null;
    }
    public static int minSubarrayLength(int[] arr, int minSum) {
        if (minSum<=0) throw new IllegalArgumentException("Target must be positive");
        for (int v:arr) if (v<=0) throw new IllegalArgumentException("Values must be positive");
        int left=0, best=Integer.MAX_VALUE;
        long sum=0;
        for (int right=0; right<arr.length; right++) {
            sum+=arr[right];
            while (sum>=minSum) {
                best=Math.min(best,right-left+1);
                sum-=arr[left++];
            }
        }
        return best==Integer.MAX_VALUE ? 0 : best;
    }
    public static void main(String[] args) {
        Kt1.check(Arrays.equals(findPairWithSum(new int[]{1,3,5,8},9),new int[]{0,3}));
        Kt1.check(findPairWithSum(new int[]{1,3,5,8},20)==null);
        Kt1.check(findPairWithSum(new int[]{3},6)==null);
        Kt1.check(minSubarrayLength(new int[]{2,3,1,2,4,3},7)==2);
        Kt1.check(minSubarrayLength(new int[]{1,10,2},10)==1);
        Kt1.check(minSubarrayLength(new int[]{1,2},4)==0);
        Kt1.check(minSubarrayLength(new int[]{},4)==0);
        System.out.println("KT6 tests passed");
    }
}
