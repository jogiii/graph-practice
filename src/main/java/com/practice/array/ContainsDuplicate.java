package com.practice.array;

import java.util.HashSet;
import java.util.Set;

public class ContainsDuplicate {

    // Algo:
    // 1. Ek khaali HashSet "seen" banao
    // 2. Har num ke liye seen.add(num) karo
    // 3. add() false de -> num pehle se tha -> duplicate mila, true return
    // 4. Loop poora ho gaya -> koi duplicate nahi, false return
    // Time: O(n), Space: O(n)
    public boolean containsDuplicate(int[] nums){
        Set<Integer> seen = new HashSet<>();
        for(int num : nums){
           if(!seen.add(num)){
                return true; // Agar add karte waqt false return hua, iska matlab duplicate hai
           }
        }
        return false;
    }

    public static void main(String[] args) {
        ContainsDuplicate solution = new ContainsDuplicate();

        IO.println(solution.containsDuplicate(new int[]{1, 2, 3, 1}));                 // expected: true
        IO.println(solution.containsDuplicate(new int[]{1, 2, 3, 4}));                 // expected: false
        IO.println(solution.containsDuplicate(new int[]{1, 1, 1, 3, 3, 4, 3, 2, 4, 2})); // expected: true
        IO.println(solution.containsDuplicate(new int[]{}));                           // expected: false
    }
}
