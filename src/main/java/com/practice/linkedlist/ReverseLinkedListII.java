package com.practice.linkedlist;

import com.practice.linkedlist.ReverseLinkedList.ListNode;

// LeetCode 92: Reverse Linked List II
// Positions left se right tak (1-indexed, inclusive) ka hissa ulta karo, baaki list same rahe.
// Example: 1 -> 2 -> 3 -> 4 -> 5, left = 2, right = 4  =>  1 -> 4 -> 3 -> 2 -> 5
public class ReverseLinkedListII {

    // Algo (Reverse the part, then join):
    // 1. dummy node banao, dummy.next = head
    // 2. leftPre aur currNode ko (left - 1) steps chalao
    //    -> leftPre = hisse se just pehle, currNode = hisse ka pehla node
    // 3. subListHead = currNode   (yaad rakho: reverse ke baad ye hisse ka TAIL banega)
    // 4. Normal reverse (prev/curr/next), (right - left + 1) nodes ke liye:
    //    a. nextNode = currNode.next
    //    b. currNode.next = preNode
    //    c. preNode = currNode
    //    d. currNode = nextNode
    //    Loop ke baad: preNode = reversed hisse ka naya head, currNode = hisse ke baad wala node
    // 5. Jodo:
    //    leftPre.next = preNode        (aage ka tukda -> reversed hissa)
    //    subListHead.next = currNode   (reversed hisse ka tail -> baaki list)
    // 6. dummy.next return
    // Time: O(n), Space: O(1)
    public ListNode reverseBetween(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;

        ListNode leftPre = dummy;
        ListNode currNode = head;
        for (int i = 0; i < left - 1; i++) {
            leftPre = leftPre.next;
            currNode = currNode.next;
        }

        // Reverse ke baad ye hisse ka tail banega
        ListNode subListHead = currNode;

        // <= isliye: hisse mein (right - left + 1) nodes hain, sab ko reverse karna hai
        ListNode preNode = null;
        for (int i = 0; i <= right - left; i++) {
            ListNode nextNode = currNode.next;
            currNode.next = preNode;
            preNode = currNode;
            currNode = nextNode;
        }

        // Teen tukde jodo: [aage] -> [reversed hissa] -> [baaki]
        leftPre.next = preNode;
        subListHead.next = currNode;

        return dummy.next;
    }

    public static void main(String[] args) {
        ReverseLinkedListII solution = new ReverseLinkedListII();

        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(1, 2, 3, 4, 5), 2, 4))); // expected: 1 -> 4 -> 3 -> 2 -> 5 -> null
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(1, 2, 3, 4, 5), 1, 5))); // expected: 5 -> 4 -> 3 -> 2 -> 1 -> null (poori list)
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(1, 2, 3, 4, 5), 1, 3))); // expected: 3 -> 2 -> 1 -> 4 -> 5 -> null (head badla)
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(1, 2, 3, 4, 5), 3, 5))); // expected: 1 -> 2 -> 5 -> 4 -> 3 -> null (tail tak)
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(5), 1, 1)));             // expected: 5 -> null (single node)
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(3, 5), 1, 2)));          // expected: 5 -> 3 -> null
        IO.println(ReverseLinkedList.toString(solution.reverseBetween(ReverseLinkedList.fromArray(1, 2, 3), 2, 2)));       // expected: 1 -> 2 -> 3 -> null (left == right)
    }
}

