package com.practice.linkedlist;

import com.practice.linkedlist.ReverseLinkedList.ListNode;

// LeetCode 143: Reorder List
// L0 -> L1 -> ... -> Ln-1 -> Ln  ko  L0 -> Ln -> L1 -> Ln-1 -> L2 -> Ln-2 -> ...  banao
// (values nahi badalni, sirf nodes ke links badlo; method kuch return nahi karta, list in-place badalti hai)
// Example: 1 -> 2 -> 3 -> 4 -> 5  =>  1 -> 5 -> 2 -> 4 -> 3
public class ReorderList {

    // Algo (3 steps, teeno pehle kar chuke ho):
    // 1. Middle dhoondho (slow/fast, jaise LinkedListCycle mein):
    //    slow = head, fast = head
    //    jab tak fast.next != null && fast.next.next != null: slow 1 step, fast 2 step
    //    -> slow = pehle half ka last node
    // 2. Second half ko alag karo aur reverse karo (jaise ReverseLinkedList.reverse):
    //    second = slow.next, slow.next = null   (IMPORTANT: pehla half yahan khatam, warna cycle)
    //    second = reverse(second)
    // 3. Dono halves ko baari-baari jodo (jaise MergeTwoSortedLists, par compare nahi, bas alternate):
    //    first = head
    //    jab tak second != null:
    //       next1 = first.next, next2 = second.next   (aage ke links bachao)
    //       first.next = second
    //       second.next = next1
    //       first = next1, second = next2
    // Time: O(n), Space: O(1)
    public void reorderList(ListNode head) {
        if(head == null || head.next==null){
            return;
        }
        //find the middle node
        ListNode p1 = head;
        ListNode p2 = head;
        while(p2.next != null && p2.next.next != null){
            p1 = p1.next;
            p2 = p2.next.next;
        }

        //reverse the second half
        ListNode preMiddle = p1;
        ListNode preCurrent = p1.next;
        while (preCurrent.next != null) {

            ListNode current = preCurrent.next;
            preCurrent.next = current.next;
            current.next = preMiddle.next;
            preMiddle.next = current;
        }

        //start joining



        p1 = head;
        p2 = preMiddle.next;
        while(p1 != preMiddle){
            preMiddle.next = p2.next;
            p2.next = p1.next;
            p1.next = p2;

            p1 = p2.next;
            p2 = preMiddle.next;

        }
    }

    public static void main(String[] args) {
        ReorderList solution = new ReorderList();

        int[][] inputs = {
                {1, 2, 3, 4},       // expected: 1 -> 4 -> 2 -> 3 -> null (even length)
                {1, 2, 3, 4, 5},    // expected: 1 -> 5 -> 2 -> 4 -> 3 -> null (odd length)
                {1},                // expected: 1 -> null (single node)
                {1, 2},             // expected: 1 -> 2 -> null (2 nodes, kuch nahi badalta)
                {1, 2, 3},          // expected: 1 -> 3 -> 2 -> null
                {}                  // expected: null (empty list)
        };

        for (int[] input : inputs) {
            ListNode head = ReverseLinkedList.fromArray(input);
            solution.reorderList(head);   // void hai: list in-place badalti hai, isliye head hi print karo
            IO.println(ReverseLinkedList.toString(head));
        }
    }
}

