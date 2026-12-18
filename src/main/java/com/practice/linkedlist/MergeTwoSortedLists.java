package com.practice.linkedlist;

import com.practice.linkedlist.ReverseLinkedList.ListNode;

// LeetCode 21: Merge Two Sorted Lists
// Do sorted linked lists ko jod ke ek sorted list banao (naye node nahi, existing nodes ke links badlo).
// Example: 1 -> 2 -> 4  +  1 -> 3 -> 4  =>  1 -> 1 -> 2 -> 3 -> 4 -> 4
public class MergeTwoSortedLists {

    // Algo (Iterative, dummy node):
    // 1. dummy node banao, tail = dummy   (tail = merged list ka last node)
    // 2. Jab tak list1 != null && list2 != null:
    //    a. list1.val <= list2.val -> tail.next = list1, list1 = list1.next
    //       warna                  -> tail.next = list2, list2 = list2.next
    //    b. tail = tail.next
    // 3. Jo list bachi hai use seedha jod do: tail.next = (list1 != null) ? list1 : list2
    // 4. dummy.next return
    // Time: O(n + m), Space: O(1)
    public ListNode mergeTwoLists(ListNode list1, ListNode list2) {
        ListNode returnNode = new ListNode(Integer.MIN_VALUE);
        ListNode head = returnNode;

        while(list1!= null && list2 != null){
            if(list1.val<list2.val){
                returnNode.next = list1;
                list1 = list1.next;

            }else{
                returnNode.next = list2;
                list2 = list2.next;
            }
            returnNode = returnNode.next;   // fix: tail aage badhao, warna har baar dummy.next overwrite hota hai
        }
        if(list1 == null){
            returnNode.next = list2;
        } else if (list2 == null) {
            returnNode.next = list1;

        }
        return head.next;
    }

    public static void main(String[] args) {
        MergeTwoSortedLists solution = new MergeTwoSortedLists();

        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(1, 2, 4), ReverseLinkedList.fromArray(1, 3, 4)))); // expected: 1 -> 1 -> 2 -> 3 -> 4 -> 4 -> null
        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(), ReverseLinkedList.fromArray())));               // expected: null (dono khaali)
        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(), ReverseLinkedList.fromArray(0))));              // expected: 0 -> null (ek khaali)
        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(1, 2, 3), ReverseLinkedList.fromArray(4, 5, 6)))); // expected: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> null (bina overlap)
        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(5), ReverseLinkedList.fromArray(1, 2, 3))));       // expected: 1 -> 2 -> 3 -> 5 -> null (alag length)
        IO.println(ReverseLinkedList.toString(solution.mergeTwoLists(ReverseLinkedList.fromArray(-3, 0, 7), ReverseLinkedList.fromArray(-5, 0, 10)))); // expected: -5 -> -3 -> 0 -> 0 -> 7 -> 10 -> null (negatives + duplicates)
    }
}

