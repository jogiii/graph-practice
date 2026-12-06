package com.practice.array;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class LongestConsecutiveSequence {

    // Algo (HashSet + sirf sequence ke start se ginti):
    // 1. Saare numbers HashSet mein daalo (O(1) lookup + duplicates hat jaate hain)
    // 2. Set ke har num ke liye:
    //      num - 1 set mein hai -> num kisi sequence ke beech mein hai, skip
    //      nahi hai -> num ek sequence ka START hai
    // 3. START se aage gino: num + 1, num + 2, ... jab tak set mein milte rahein
    // 4. Sabse lambi ginti = answer
    // Time: O(n) (har number max 2 baar chhua jaata hai), Space: O(n)
    public int longestConsecutive(int[] nums) {
        Set<Integer> set = new HashSet<>();
        for (int num : nums) {
            set.add(num);
        }

        int longest = 0;
        for (int num : set) {
            if (set.contains(num - 1)) {
                continue;                       // start nahi hai
            }
            int current = num;
            int length = 1;
            while (set.contains(current + 1)) {
                current++;
                length++;
            }
            longest = Math.max(longest, length);
        }
        return longest;
    }

    // Algo (explored map, dono direction mein phailo):
    // 1. Saare numbers map mein FALSE (abhi tak explore nahi hue)
    // 2. Har num ke liye currentLength = 1
    //    aage badho (num + 1, num + 2, ...) jab tak number map mein ho aur FALSE ho:
    //        length++, use TRUE mark karo
    //    peeche jao (num - 1, num - 2, ...) same tarah
    // 3. Sabse bada currentLength = answer
    // TRUE mark hua number dobara kabhi gina nahi jaata -> saare while loops milake <= n
    // Time: O(n), Space: O(n)
    public int longestConsecutiveExplored(int[] nums) {
        int longestLength = 0;
        Map<Integer, Boolean> exploredMap = new HashMap<>();
        for (int num : nums) {
            exploredMap.put(num, Boolean.FALSE);
        }

        for (int num : nums) {
            int currentLength = 1;

            // Check in forward direction
            int nextNum = num + 1;
            while (exploredMap.containsKey(nextNum) && exploredMap.get(nextNum) == false) {

                currentLength++;
                exploredMap.put(nextNum, Boolean.TRUE);

                // Move to the next number
                nextNum++;
            }

            // Check in reverse direction
            int prevNum = num - 1;
            while (exploredMap.containsKey(prevNum) && !exploredMap.get(prevNum)) {
                currentLength++;
                exploredMap.put(prevNum, Boolean.TRUE);
                prevNum--;
            }

            longestLength = Math.max(longestLength, currentLength);
        }

        return longestLength;
    }

    public static void main(String[] args) {
        LongestConsecutiveSequence solution = new LongestConsecutiveSequence();

        int[][] inputs = {
                {2, 20, 4, 10, 3, 4, 5},          // expected: 4 (2,3,4,5)
                {0, 3, 2, 5, 4, 6, 1, 1},         // expected: 7 (0..6)
                {100, 4, 200, 1, 3, 2},           // expected: 4 (1,2,3,4)
                {0, 3, 7, 2, 5, 8, 4, 6, 0, 1},   // expected: 9 (0..8)
                {1, 2, 0, 1},                     // expected: 3 (duplicate 1)
                {-3, -1, -2, 5},                  // expected: 3 (-3,-2,-1)
                {10},                             // expected: 1
                {}                                // expected: 0
        };
        int[] expected = {4, 7, 4, 9, 3, 3, 1, 0};

        for (int t = 0; t < inputs.length; t++) {
            int startOnly = solution.longestConsecutive(inputs[t]);
            int explored = solution.longestConsecutiveExplored(inputs[t]);
            IO.println(Arrays.toString(inputs[t]) + " -> start-only: " + startOnly
                    + ", explored: " + explored + ", expected: " + expected[t]
                    + (startOnly == expected[t] && explored == expected[t] ? "  ✅" : "  ❌"));
        }
    }
}
