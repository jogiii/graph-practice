package com.practice.array;

public class ValidAnagram {

    // Algo:
    // 1. Length alag -> anagram ho hi nahi sakta, false
    // 2. 26 size ka count array (har letter ka ek khana)
    // 3. Ek hi loop mein: s ka letter +1, t ka letter -1
    // 4. Agar koi bhi count != 0 -> letters match nahi hue, false
    // 5. Sab 0 -> true
    // Time: O(n), Space: O(1) (array hamesha 26 ka)
    public boolean isAnagram(String s, String t){
        if(s.length() != t.length()){
            return false;
        }

        int[] count = new int[26]; // Assuming only lowercase letters a-z
        for(int i=0;i<s.length();i++){
            int sIndex = s.charAt(i) - 'a'; // 'a'->0, 'b'->1, ... 'z'->25
            int tIndex = t.charAt(i) - 'a';

            count[sIndex]++; // s ka letter: +1
            count[tIndex]--; // t ka letter: -1
        }

        for(int c : count){
            if(c !=0){
                return false;
            }
        }
        return true;

    }

    public static void main(String[] args) {
        ValidAnagram solution = new ValidAnagram();

        IO.println(solution.isAnagram("anagram", "nagaram")); // expected: true
        IO.println(solution.isAnagram("rat", "car"));         // expected: false
        IO.println(solution.isAnagram("ab", "abc"));          // expected: false (length alag)
        IO.println(solution.isAnagram("aab", "abb"));         // expected: false (same letters, count alag)
        IO.println(solution.isAnagram("", ""));               // expected: true
    }
}
