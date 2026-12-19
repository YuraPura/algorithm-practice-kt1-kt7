import java.util.*;

public class Kt5 {
    public static int maxSubarraySum(int[] arr) {
        if (arr.length == 0) throw new IllegalArgumentException("Empty array");
        long ending = arr[0], best = ending;
        for (int i = 1; i < arr.length; i++) {
            ending = Math.max(arr[i], ending + arr[i]);
            best = Math.max(best, ending);
        }
        return Math.toIntExact(best);
    }
    private static void validate(int target, int[] coins) {
        if (target < 0) throw new IllegalArgumentException("Negative sum");
        for (int c : coins) if (c <= 0) throw new IllegalArgumentException("Nonpositive denomination");
    }
    public static List<Integer> greedyMakeSum(int target, int[] denominations) {
        validate(target,denominations);
        int[] coins = denominations.clone();
        Kt2.mergeSort(coins,0,coins.length-1);
        List<Integer> result = new ArrayList<>();
        for (int i = coins.length-1; i >= 0; i--)
            while (target >= coins[i]) { target -= coins[i]; result.add(coins[i]); }
        return target == 0 ? result : null;
    }
    public static int minCountDP(int target, int[] denominations) {
        validate(target,denominations);
        int[] dp = new int[target+1];
        Arrays.fill(dp,Integer.MAX_VALUE); dp[0] = 0;
        for (int s = 1; s <= target; s++)
            for (int c : denominations)
                if (c <= s && dp[s-c] != Integer.MAX_VALUE) dp[s] = Math.min(dp[s],dp[s-c]+1);
        return dp[target] == Integer.MAX_VALUE ? -1 : dp[target];
    }
    public static void main(String[] args) {
        Kt1.check(maxSubarraySum(new int[]{-2,1,-3,4,-1,2,1,-5,4}) == 6);
        Kt1.check(maxSubarraySum(new int[]{1,2,3,4}) == 10);
        Kt1.check(maxSubarraySum(new int[]{-1,-2,-3}) == -1);
        Kt1.check(maxSubarraySum(new int[]{-5,8,-9}) == 8);
        int[] canonical = {1,5,10}, noncanonical = {1,4,6};
        for (int n=0; n<=100; n++) Kt1.check(greedyMakeSum(n,canonical).size()==minCountDP(n,canonical));
        Kt1.check(greedyMakeSum(8,noncanonical).equals(List.of(6,1,1)));
        Kt1.check(minCountDP(8,noncanonical)==2);
        Kt1.check(greedyMakeSum(3,new int[]{2,4})==null && minCountDP(3,new int[]{2,4})==-1);
        System.out.println("KT5: 18 with [1,5,10] = " + greedyMakeSum(18,canonical));
        System.out.println("8 with [1,4,6]: greedy " + greedyMakeSum(8,noncanonical) + ", DP 2");
    }
}
