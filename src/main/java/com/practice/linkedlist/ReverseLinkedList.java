package com.practice.linkedlist;

import java.util.Stack;

public class ReverseLinkedList {

    // Singly linked list ka ek node: value + next pointer
    public static class ListNode {
        int val;
        ListNode next;

        ListNode(int val) {
            this.val = val;
        }

        ListNode(int val, ListNode next) {
            this.val = val;
            this.next = next;
        }
    }

    // Algo (Stack):
    // 1. Empty list (head == null) -> null return
    // 2. Saare nodes ko stack mein push karo (head se tail tak)
    // 3. newHead = stack.pop()  (last node = naya head), curr = newHead
    // 4. Jab tak stack khali nahi:
    //    a. curr.next = stack.pop()
    //    b. curr = curr.next
    // 5. curr.next = null   (IMPORTANT: purana head ab tail hai, warna cycle ban jayegi)
    // 6. newHead return
    // Time: O(n), Space: O(n) (stack)
    // Tip: java.util.Deque<ListNode> stack = new ArrayDeque<>(); (Stack class legacy hai)
    public ListNode reverseUsingStack(ListNode head) {
       Stack<Integer> stack = new Stack<>();

       while(head != null){
           stack.push(head.val);
           head = head.next;
       }

       ListNode reversedList = new ListNode(Integer.MIN_VALUE);
       ListNode ptr = reversedList;

       while(!stack.isEmpty()){
           ptr.next = new ListNode(stack.pop());
              ptr = ptr.next;
       }
        return reversedList.next;
    }

    // Algo (Iterative):
    // 1. prev = null, curr = head
    // 2. Jab tak curr != null:
    //    a. next = curr.next   (aage ka link save karo)
    //    b. curr.next = prev   (link ulta karo)
    //    c. prev = curr        (prev ek step aage)
    //    d. curr = next        (curr ek step aage)
    // 3. prev naya head hai -> return prev
    // Time: O(n), Space: O(1)
    public ListNode reverse(ListNode head) {
        if(head == null){
            return null;
        }
        if(head.next == null){
            return head;
        }
        ListNode prev = null;
        ListNode current = head;

        while(current != null){
            ListNode nextNode = current.next;
            current.next = prev;
            prev = current;
            current = nextNode;
        }
        head = prev;
        return head;
    }

    // ---------- Helpers ----------

    // Array se linked list banao: [1,2,3] -> 1 -> 2 -> 3 -> null
    static ListNode fromArray(int... values) {
        ListNode dummy = new ListNode(0);
        ListNode tail = dummy;
        for (int v : values) {
            tail.next = new ListNode(v);
            tail = tail.next;
        }
        return dummy.next;
    }

    // Linked list ko string mein print karo: "1 -> 2 -> 3 -> null"
    static String toString(ListNode head) {
        StringBuilder sb = new StringBuilder();
        ListNode curr = head;
        while (curr != null) {
            sb.append(curr.val).append(" -> ");
            curr = curr.next;
        }
        return sb.append("null").toString();
    }

    public static void main(String[] args) {
        ReverseLinkedList solution = new ReverseLinkedList();

        IO.println("--- Stack approach ---");
        IO.println(toString(solution.reverseUsingStack(fromArray(1, 2, 3, 4, 5)))); // expected: 5 -> 4 -> 3 -> 2 -> 1 -> null
        IO.println(toString(solution.reverseUsingStack(fromArray(1, 2))));          // expected: 2 -> 1 -> null
        IO.println(toString(solution.reverseUsingStack(fromArray(1))));             // expected: 1 -> null
        IO.println(toString(solution.reverseUsingStack(fromArray())));              // expected: null (empty list)

        IO.println("--- Iterative approach ---");
        IO.println(toString(solution.reverse(fromArray(1, 2, 3, 4, 5)))); // expected: 5 -> 4 -> 3 -> 2 -> 1 -> null
        IO.println(toString(solution.reverse(fromArray(1, 2))));          // expected: 2 -> 1 -> null
        IO.println(toString(solution.reverse(fromArray(1))));             // expected: 1 -> null
        IO.println(toString(solution.reverse(fromArray())));              // expected: null (empty list)
    }
}


