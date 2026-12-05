package com.practice.array;

import java.util.HashMap;
import java.util.Map;

public class FrequencyCount {

    // Algo:
    // 1. HashMap banao: number -> kitni baar aaya
    // 2. Har num ke liye: purana count lo (nahi hai to 0), +1 karke wapas daalo
    // 3. Map return karo
    // Time: O(n), Space: O(k)   (k = distinct numbers)
    public Map<Integer, Integer> frequency(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int num : nums) {
            freq.put(num, freq.getOrDefault(num, 0) + 1);
            // Same kaam ek line mein: freq.merge(num, 1, Integer::sum);
        }
        return freq;
    }

    public static void main(String[] args) {
        FrequencyCount solution = new FrequencyCount();

        Map<Integer, Integer> freq = solution.frequency(new int[]{1, 1, 1, 2, 2, 3});
        IO.println(freq); // expected: {1=3, 2=2, 3=1}

        for (Map.Entry<Integer, Integer> entry : freq.entrySet()) {
            IO.println(entry.getKey() + " -> " + entry.getValue() + " baar");
        }

        IO.println(solution.frequency(new int[]{4, -1, 4, -1, 4})); // expected: {-1=2, 4=3}
        IO.println(solution.frequency(new int[]{}));                // expected: {}
    }
}
