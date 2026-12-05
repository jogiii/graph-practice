package com.practice.array;

import java.util.*;

public class GroupAnagram {

    // Algo:
    // 1. HashMap banao: sorted string (key) -> us key ke saare original strings
    // 2. Har str ke liye: chars sort karo -> key (anagrams ki key same hoti hai)
    // 3. Key nahi hai to khaali list daalo, phir str us list mein add karo
    // 4. map.values() hi groups hain -> list bana ke return
    // Time: O(n * k log k), Space: O(n * k)   (n = strings, k = max length)
    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> map = new HashMap<>();
        for(String str : strs){
            char[] chars = str.toCharArray();
            Arrays.sort(chars);
            String key = new String(chars);
            map.putIfAbsent(key, new ArrayList<>());
           List<String> temp = map.get(key);
           temp.add(str);
           map.put(key, temp);
        }
        return new ArrayList<>(map.values());
    }

    public static void main(String[] args) {
        GroupAnagram solution = new GroupAnagram();

        // Groups ka order HashMap pe depend karta hai, isliye output order alag ho sakta hai
        IO.println(solution.groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "nat", "bat"}));
        // expected (kisi bhi order mein): [[eat, tea, ate], [tan, nat], [bat]]

        IO.println(solution.groupAnagrams(new String[]{""}));          // expected: [[]]  (ek group, usmein "")
        IO.println(solution.groupAnagrams(new String[]{"a"}));         // expected: [[a]]
        IO.println(solution.groupAnagrams(new String[]{"abc", "def"})); // expected: [[abc], [def]] (koi anagram nahi)
    }
}
