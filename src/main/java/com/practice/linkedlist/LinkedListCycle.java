package com.practice.linkedlist;

import com.practice.linkedlist.ReverseLinkedList.ListNode;

// LeetCode 141: Linked List Cycle
// Batao ki list mein cycle hai ya nahi (koi node wapas pichhle node ko point kare to list kabhi null pe khatam nahi hogi).
// Example: 3 -> 2 -> 0 -> -4 -> (wapas 2)  =>  true
public class LinkedListCycle {

    // Algo (Floyd's Tortoise & Hare, slow/fast pointers):
    // 1. slow = head, fast = head
    // 2. Jab tak fast != null && fast.next != null:
    //    a. slow = slow.next          (1 step)
    //    b. fast = fast.next.next     (2 step)
    //    c. slow == fast -> cycle hai, true return
    // 3. Loop khatam (fast null pe pahuncha) -> list ka end hai, cycle nahi, false return
    // Time: O(n), Space: O(1)
    // (Doosra tareeka: HashSet<ListNode> mein visited nodes rakho -> O(n) space)
    public boolean hasCycle(ListNode head) {
        ListNode slowPtr = head;
        ListNode fastPtr = head;
        while(slowPtr != null && fastPtr != null && fastPtr.next != null){
            slowPtr = slowPtr.next;
            fastPtr = fastPtr.next.next;
            if(slowPtr == fastPtr){
                return true;
            }
        }
        return false;
    }

    // Test helper: values se list banao, phir tail ko position `pos` (0-indexed) wale node se jod do.
    // pos = -1 -> koi cycle nahi
    static ListNode withCycle(int pos, int... values) {
        ListNode head = ReverseLinkedList.fromArray(values);
        if (head == null || pos < 0) {
            return head;
        }
        ListNode tail = head;
        ListNode cycleStart = null;
        int index = 0;
        while (true) {
            if (index == pos) {
                cycleStart = tail;
            }
            if (tail.next == null) {
                break;
            }
            tail = tail.next;
            index++;
        }
        tail.next = cycleStart;
        return head;
    }

    public static void main(String[] args) {
        LinkedListCycle solution = new LinkedListCycle();

        // Note: cycle wali list ko ReverseLinkedList.toString se print mat karna, infinite loop ho jayega
        IO.println(solution.hasCycle(withCycle(1, 3, 2, 0, -4)));  // expected: true  (tail -> index 1)
        IO.println(solution.hasCycle(withCycle(0, 1, 2)));         // expected: true  (tail -> head)
        IO.println(solution.hasCycle(withCycle(-1, 1)));           // expected: false (single node, no cycle)
        IO.println(solution.hasCycle(withCycle(0, 1)));            // expected: true  (single node khud ko point kare)
        IO.println(solution.hasCycle(withCycle(-1, 1, 2, 3, 4)));  // expected: false (normal list)
        IO.println(solution.hasCycle(null));                       // expected: false (empty list)
    }
}

