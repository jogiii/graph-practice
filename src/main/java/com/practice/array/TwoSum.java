package com.practice.array;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class TwoSum {

    // Algo:
    // 1. HashMap banao: number -> uska index ("ab tak dekhe gaye numbers")
    // 2. Har i ke liye complement = target - nums[i] nikalo
    // 3. complement map mein hai -> jodi mil gayi, [map.get(complement), i] return
    // 4. Nahi hai -> nums[i] ko map mein daalo (check ke BAAD, taaki khud se jodi na bane)
    // 5. Loop khatam, kuch nahi mila -> exception
    // Time: O(n), Space: O(n)
    public int[] twoSum(int[] nums, int target){

        Map<Integer, Integer> map = new HashMap<>();
        for(int i=0;i<nums.length;i++){
            int complement = target -nums[i];
            if(map.containsKey(complement)){
                return new int[]{map.get(complement), i};
            }
            map.put(nums[i], i);
        }
        throw new IllegalArgumentException("No two sum solution");

    }

    public static void main(String[] args) {
        TwoSum solution = new TwoSum();

        IO.println(Arrays.toString(solution.twoSum(new int[]{2, 7, 11, 15}, 9))); // expected: [0, 1]
        IO.println(Arrays.toString(solution.twoSum(new int[]{3, 2, 4}, 6)));      // expected: [1, 2] (3+3 nahi, same index)
        IO.println(Arrays.toString(solution.twoSum(new int[]{3, 3}, 6)));         // expected: [0, 1] (duplicate values)
        IO.println(Arrays.toString(solution.twoSum(new int[]{-1, -2, -3, -4}, -6))); // expected: [1, 3]

        try {
            solution.twoSum(new int[]{1, 2, 3}, 100);
        } catch (IllegalArgumentException e) {
            IO.println("Exception: " + e.getMessage()); // expected: No two sum solution
        }
    }
}
