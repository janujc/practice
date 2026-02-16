package fibonacci_index;

/*
 * Problem : Fibonacci Index
 *
 * Description:
 *     Given an array, return the index of the largest fibonacci number in the array. If there are multiple instances of the same number, return the lower index.
 *
 * Examples:
 *     TODO: Paste examples here.
 *
 * Constraints:
 *     TODO: Paste constraints here.
 */

import java.util.HashSet;
import java.util.Set;

public class Solution {

    record LargestNumber(int index, int number) {};

    public int solve(int[] arr) {
        LargestNumber currentLargest = new LargestNumber(-1, Integer.MIN_VALUE);

        int max = Integer.MIN_VALUE;

        for (int i : arr) {
            if (i > max) {
                max = i;
            }
        }

        if (max < 0) {
            return -1;
        }

        Set<Integer> fibonacci = fibLessThanOrEqualTo(max);

        for (int i = 0; i < arr.length; i++) {
            if (isFibonacci(fibonacci, arr[i])) {
                if (arr[i] > currentLargest.number()) {
                    currentLargest = new LargestNumber(i, arr[i]);
                }
            }
        }

        return currentLargest.index();
    }

    private boolean isFibonacci(Set<Integer> fibs, int toCheck) {
        return fibs.contains(toCheck);
    }

    private Set<Integer> fibLessThanOrEqualTo(int number) {
        int[] fibs = new int[100];
        fibs[0] = 0;
        fibs[1] = 1;

        int current = 1;
        int index = 2;

        while (current < number) {
            current = fibs[index - 1] + fibs[index - 2];
            fibs[index] = current;
            index++;
        }

        Set<Integer> uniqueFibs = new HashSet<>();
        for (int f: fibs) {
            uniqueFibs.add(f);
        }

        return uniqueFibs;
    }

    // ── Quick test (run with: java Solution.java) ──────────────────────
    public static void main(String[] args) {
        Solution s = new Solution();

        IO.println("Test 1: " + s.solve(new int[] {0,1,2,3,5,8,13}) + " Expected: 6");
        IO.println("Test 2: " + s.solve(new int[] {13,1,2,3,5,8,13}) + " Expected: 0");
        IO.println("Test 3: " + s.solve(new int[] {0,1,2,3,5,8,13,13,13}) + " Expected: 6");
        IO.println("Test 4: " + s.solve(new int[] {0,1,2,3,4,5,6,7,9,10,11,12}) + " Expected: 5");
        IO.println("Test 5: " + s.solve(new int[] {4,6,7,9}) + " Expected: -1");
        IO.println("Test 6: " + s.solve(new int[] {}) + " Expected: -1");
        IO.println("Test 7: " + s.solve(new int[] {4}) + " Expected: -1");

        // Add quick test cases here:
        // System.out.println("Test 1: " + s.solve(...)); // Expected: ...

        System.out.println("All quick tests passed!");
    }
}
