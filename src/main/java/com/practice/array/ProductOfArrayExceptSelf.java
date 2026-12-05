package com.practice.array;

import java.util.Arrays;

public class ProductOfArrayExceptSelf {

    // Algo (left/right products):
    // 1. left[i]  = i ke LEFT wale saare numbers ka product  (left[0] = 1, left mein kuch nahi)
    //    left[i]  = left[i-1] * nums[i-1]
    // 2. right[i] = i ke RIGHT wale saare numbers ka product (right[n-1] = 1, right mein kuch nahi)
    //    right[i] = right[i+1] * nums[i+1]
    // 3. ans[i]   = left[i] * right[i]  -> nums[i] dono mein nahi hai
    // Time: O(n), Space: O(n) (left + right arrays)
    public int[] productExceptSelf(int[] nums) {
        int[] left = new int[nums.length];
        int[] right = new int[nums.length];
        left[0] = 1;
        for(int i=1;i<nums.length;i++){
            left[i] = left[i-1] * nums[i-1];
        }
        right[nums.length -1] = 1;
        for(int i=nums.length -2;i>=0;i--){
            right[i] = right[i+1] * nums[i+1];
        }
        int[] ans = new int[nums.length];
        for(int i=0;i<nums.length;i++){
            ans[i] = left[i] * right[i];
        }
        return ans;
    }

    public static void main(String[] args) {
        ProductOfArrayExceptSelf solution = new ProductOfArrayExceptSelf();

        IO.println(Arrays.toString(solution.productExceptSelf(new int[]{1, 2, 3, 4})));      // expected: [24, 12, 8, 6]
        IO.println(Arrays.toString(solution.productExceptSelf(new int[]{-1, 1, 0, -3, 3}))); // expected: [0, 0, 9, 0, 0]
        IO.println(Arrays.toString(solution.productExceptSelf(new int[]{0, 0, 2})));         // expected: [0, 0, 0]
        IO.println(Arrays.toString(solution.productExceptSelf(new int[]{2, 3})));            // expected: [3, 2]
    }
}
