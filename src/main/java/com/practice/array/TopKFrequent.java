package com.practice.array;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TopKFrequent {

    // Algo (bucket sort):
    // 1. HashMap se har number ki frequency gino (FrequencyCount jaisa)
    // 2. buckets[f] = un numbers ki list jo exactly f baar aaye
    //    (frequency max n ho sakti hai, isliye size n + 1)
    // 3. buckets ko peeche se (sabse zyada frequency) aage ki taraf padho,
    //    numbers result mein daalo jab tak k na ho jaayein
    // Time: O(n), Space: O(n)
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for(int num : nums){
            freq.put(num, freq.getOrDefault(num, 0) +1);
        }
        List<List<Integer>> buckets = new ArrayList<>();
        for(int i=0;i<=nums.length;i++){
            buckets.add(new ArrayList<>());
        }

        for(Map.Entry<Integer, Integer> entry : freq.entrySet()){
            //array se list us freq ki us position ke list nikali
            List<Integer> list = buckets.get(entry.getValue());
            //fir us position pe key daal di
            // jaise 1 3 baar hai to buckets[3] = [1, ...]
            list.add(entry.getKey());
        }
        int[] result = new int[k];
        int index = 0;
        for(int f = nums.length; f > 0 && index < k; f--){
            for(int num : buckets.get(f)){
                result[index++] = num;
                if(index == k){
                    return result;
                }
            }
        }
        return result;
    }

    public static void main(String[] args) {
        TopKFrequent solution = new TopKFrequent();

        IO.println(Arrays.toString(solution.topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2))); // expected: [1, 2]
        IO.println(Arrays.toString(solution.topKFrequent(new int[]{1}, 1)));                // expected: [1]
        IO.println(Arrays.toString(solution.topKFrequent(new int[]{4, 4, -1, -1, -1, 7}, 1))); // expected: [-1]
        IO.println(Arrays.toString(solution.topKFrequent(new int[]{5, 5, 6, 6, 6, 7, 7, 7, 7}, 3))); // expected: [7, 6, 5]
    }
}
