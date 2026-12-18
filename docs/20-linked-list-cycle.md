# 20 · Linked List Cycle: slow / fast pointers (meri implementation)

> Code: [`LinkedListCycle.java`](../src/main/java/com/practice/linkedlist/LinkedListCycle.java)
> Animation: [linked-list-cycle.html](animations/linked-list-cycle.html) (browser mein kholo, step by step chalao)
> Related: [19-reverse-linked-list-ii.md](19-reverse-linked-list-ii.md) (`ListNode` / `fromArray` wahin [`ReverseLinkedList.java`](../src/main/java/com/practice/linkedlist/ReverseLinkedList.java) se aate hain)

---

## 1. Ek line mein

Do pointer chalao: `slowPtr` 1 step, `fastPtr` 2 step. Cycle hai to fast ghoom ke slow ko **pakad lega** (`slowPtr == fastPtr`). Cycle nahi hai to fast list ke end (`null`) pe pahunch jayega.

Isko **Floyd's Tortoise & Hare** (kachhua aur khargosh) kehte hain.

---

## 2. Picture se samjho

Example: `3 -> 2 -> 0 -> -4`, aur `-4` wapas `2` ko point karta hai (`pos = 1`).

```
┌───┐   ┌───┐   ┌───┐   ┌────┐
│ 3 │ ─►│ 2 │ ─►│ 0 │ ─►│ -4 │ ─┐
└───┘   └───┘   └───┘   └────┘  │
          ▲                     │
          └─────────────────────┘
```

Bina cycle: `1 -> 2 -> 3 -> 4 -> ✗`

```
┌───┐   ┌───┐   ┌───┐   ┌───┐
│ 1 │ ─►│ 2 │ ─►│ 3 │ ─►│ 4 │ ─► ✗
└───┘   └───┘   └───┘   └───┘
```

Dhyan do:
- Cycle wali list ka **koi end nahi**. Normal `while (curr != null)` loop kabhi khatam nahi hoga. Isliye ise print bhi nahi kar sakte.
- Cycle nahi to list `null` pe khatam hoti hai. Fast pointer wahan sabse pehle pahunchega.

---

## 3. Algo

```
1. slowPtr = head, fastPtr = head
2. Jab tak fastPtr != null && fastPtr.next != null:
       slowPtr = slowPtr.next          (1 step)
       fastPtr = fastPtr.next.next     (2 step)
       slowPtr == fastPtr → return true
3. Loop khatam → fast end pe pahuncha → return false
```

---

## 4. Code, step by step

### 4.1 `hasCycle(ListNode head)`: O(n)

```java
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
```

#### Dry run: cycle wali list (`3 -> 2 -> 0 -> -4 -> wapas 2`)

| Step | slowPtr (1 step) | fastPtr (2 step) | Mile? |
|---|---|---|---|
| start | 3 | 3 | (check nahi hota) |
| 1 | 2 | 0 | ❌ |
| 2 | 0 | 2 (−4 → 2, cycle se wapas) | ❌ |
| 3 | −4 | −4 | ✅ return true |

#### Dry run: bina cycle (`1 -> 2 -> 3 -> 4`)

| Step | slowPtr | fastPtr | Loop condition agli baar |
|---|---|---|---|
| start | 1 | 1 | fast = 1, fast.next = 2 ✅ |
| 1 | 2 | 3 | fast = 3, fast.next = 4 ✅ |
| 2 | 3 | null (4.next) | fast = null ❌ → return false |

#### ⭐ Check move ke **baad** kyun?

Start mein dono `head` pe hain, to `slowPtr == fastPtr` pehle se true hai. Agar check move se pehle hota, to har list pe (bina cycle ke bhi) turant `true` aa jata. Isliye pehle chalo, phir compare karo. ✅ Mera code yahi karta hai.

#### ⭐ Condition mein `fastPtr.next != null` kyun?

`fastPtr.next.next` mein do jump hain. Agar `fastPtr` last node pe hai, to `fastPtr.next = null` aur `null.next` → `NullPointerException`.

```
❌ while (fastPtr != null)                          → last node pe fastPtr.next.next = null.next → NPE
✅ while (fastPtr != null && fastPtr.next != null)  → dono jump safe
```

- Odd length (`1,2,3`): fast last node pe rukta hai → `fastPtr.next == null` pakdata hai.
- Even length (`1,2,3,4`): fast `null` pe pahunchta hai → `fastPtr == null` pakdata hai.

#### ⭐ Values nahi, nodes compare karo

`slowPtr == fastPtr` (same **object**) sahi hai. `slowPtr.val == fastPtr.val` galat hai: `1 -> 1 -> 2` mein do alag nodes ki value same hai, bina cycle ke `true` aa jayega.

#### ⭐ Fast slow ko "kood ke" nikal kyun nahi jata?

Dono cycle mein aa gaye to har step pe fast slow ke **1 node aur paas** aata hai (fast +2, slow +1 → gap −1). Gap 3 → 2 → 1 → 0. Gap ek-ek karke ghatta hai, to 0 pe pahunchna hi padega. Jump karke nikalne ka chance nahi.

### 4.2 `withCycle(int pos, int... values)`: test helper

```java
ListNode head = ReverseLinkedList.fromArray(values);
...
tail.next = cycleStart;   // tail ko index `pos` wale node se jod do
```

List banata hai, phir tail ko `pos` (0-indexed) wale node se jodta hai. `pos = -1` → cycle nahi. LeetCode ka input format bhi yahi hai.

### 4.3 `main(String[] args)`

| List | pos | Output | Kya test hua |
|---|---|---|---|
| `3 2 0 -4` | 1 | `true` | LeetCode example, tail → beech ka node |
| `1 2` | 0 | `true` | tail → head |
| `1` | -1 | `false` | single node, no cycle |
| `1` | 0 | `true` | single node khud ko point kare |
| `1 2 3 4` | -1 | `false` | normal list |
| `null` | – | `false` | empty list |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/linkedlist/LinkedListCycle.java
```

---

## 5. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| `HashSet<ListNode>` mein visited nodes, dobara mila → cycle | O(n) | O(n) | samajhna aasaan, par extra memory |
| **Slow / fast pointers (mera code)** | **O(n)** | **O(1)** | default / interview answer |

**Time O(n) kyun:** bina cycle, fast n/2 steps mein end pe. Cycle ho to slow max n steps mein cycle mein ghusta hai, aur phir fast use cycle length (≤ n) steps ke andar pakad leta hai.

**Space O(1):** sirf do pointers.

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **`slowPtr != null` check zaroori nahi hai.** Slow hamesha fast ke **peeche** chalta hai, to agar `fastPtr` aur `fastPtr.next` null nahi hain, `slowPtr` bhi null nahi ho sakta. Rakhne se kuch tootta nahi, bas extra check hai. Simple version:
   ```java
   while (fastPtr != null && fastPtr.next != null) { ... }
   ```
2. **Check move ke baad hi rakhna.** Pehle rakha to start mein hi `head == head` → hamesha `true`.
3. **`==` (reference) use karo, `.val` nahi.** Duplicate values pe galat `true`.
4. **Cycle wali list ko print mat karo.** `ReverseLinkedList.toString` kabhi `null` tak nahi pahunchega → infinite loop. (`main` mein isliye sirf `true/false` print hota hai.)
5. **Ye sirf batata hai cycle hai ya nahi.** Cycle **kahan se shuru** hoti hai, woh LeetCode 142 (Linked List Cycle II) hai: milne ke baad ek pointer ko `head` pe le jao, dono 1-1 step chalao, jahan milein wahi start hai.

---

## 7. Quick revision ✅

- [ ] Slow 1 step, fast 2 step. Mile → cycle.
- [ ] Loop condition: `fastPtr != null && fastPtr.next != null` (NPE se bachne ke liye dono).
- [ ] Pehle move, phir compare (start mein dono head pe hain).
- [ ] Compare **nodes** (`==`), values nahi.
- [ ] Gap har step 1 ghatta hai, isliye fast kood ke nahi nikal sakta.
- [ ] Time O(n), Space O(1). HashSet wala O(n) space.
- [ ] Cycle ka start chahiye → LeetCode 142.

