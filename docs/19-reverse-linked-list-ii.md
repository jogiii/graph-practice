# 19 · Reverse Linked List II: hissa reverse karo, phir jodo (meri implementation)

> Code: [`ReverseLinkedListII.java`](../src/main/java/com/practice/linkedlist/ReverseLinkedListII.java)
> Animation: [reverse-linked-list-ii.html](animations/reverse-linked-list-ii.html) (browser mein kholo, step by step chalao)
> Related: [`ReverseLinkedList.java`](../src/main/java/com/practice/linkedlist/ReverseLinkedList.java) (poori list reverse: stack + iterative. Beech wala reverse loop wahi hai. `ListNode` / `fromArray` / `toString` bhi wahin se aate hain)

---

## 1. Ek line mein

List mein sirf position `left` se `right` tak (1-indexed, dono inclusive) ka hissa ulta karo, baaki list waise hi rahe. Trick: list ko **3 tukdon** mein socho, beech wala tukda **normal reverse** karo, phir **2 links** se wapas jodo.

Example: `1 -> 2 -> 3 -> 4 -> 5`, `left = 2`, `right = 4`  ⟹  `1 -> 4 -> 3 -> 2 -> 5`

---

## 2. Picture se samjho

```
Pehle:
┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
│ 1 │ ─►│ 2 │ ─►│ 3 │ ─►│ 4 │ ─►│ 5 │ ─► ✗
└───┘   └───┘   └───┘   └───┘   └───┘
          └───── ulta karo ─────┘
           (position 2 se 4)

Baad mein:
┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
│ 1 │ ─►│ 4 │ ─►│ 3 │ ─►│ 2 │ ─►│ 5 │ ─► ✗
└───┘   └───┘   └───┘   └───┘   └───┘
```

### 3 tukde

```
   [ aage ]        [ jo ulta karna hai ]        [ baaki ]
┌───┐          ┌───┐   ┌───┐   ┌───┐          ┌───┐
│ 1 │ ───────► │ 2 │ ─►│ 3 │ ─►│ 4 │ ───────► │ 5 │ ─► ✗
└───┘          └───┘   └───┘   └───┘          └───┘
  ↑              ↑
leftPre     subListHead
            (= currNode)
```

Dhyan do:
- `1` (hisse se pehle) aur `5` (hisse ke baad) apni jagah pe hain. Sirf 2 links badle: `1 → 4` aur `2 → 5`.
- `2` (hisse ka pehla node) reverse ke baad hisse ka **last** node ban jata hai.
- Naye node nahi bane (dummy ke alawa). Sirf `next` pointers badle → O(1) space.

---

## 3. Algo

```
1. dummy banao, dummy.next = head
2. leftPre = dummy, currNode = head
   (left - 1) baar dono ko ek step aage badhao
   → leftPre = hisse se just pehle, currNode = hisse ka pehla node
3. subListHead = currNode      (reverse ke baad ye hisse ka TAIL banega)
4. Normal reverse, (right - left + 1) nodes ke liye:
       nextNode = currNode.next
       currNode.next = preNode
       preNode = currNode
       currNode = nextNode
   → preNode = reversed hisse ka naya head, currNode = hisse ke baad wala node
5. Jodo:
       leftPre.next = preNode
       subListHead.next = currNode
6. return dummy.next
```

---

## 4. Code, step by step

### 4.1 Setup: dummy node

```java
ListNode dummy = new ListNode(0);
dummy.next = head;

ListNode leftPre = dummy;
ListNode currNode = head;
```

```
 dummy
┏━━━┓   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
┃ 0 ┃ ─►│ 1 │ ─►│ 2 │ ─►│ 3 │ ─►│ 4 │ ─►│ 5 │ ─► ✗
┗━━━┛   └───┘   └───┘   └───┘   └───┘   └───┘
  ↑       ↑
leftPre currNode
```

#### ⭐ Dummy kyun?

Join ke time `leftPre.next = preNode` likhna hai, yaani hisse se **pehle** ek node chahiye. Jab `left = 1` ho, to head se pehle koi node hi nahi hota. Dummy woh "pehle wala" node ban jata hai, to `left = 1` ke liye alag `if` nahi likhna padta.

### 4.2 `leftPre` aur `currNode` ko jagah pe lao: O(left)

```java
for (int i = 0; i < left - 1; i++) {
    leftPre = leftPre.next;
    currNode = currNode.next;
}
```

`left = 2` → loop 1 baar chalta hai:

```
 dummy
┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐   ┌───┐
│ 0 │ ─►│ 1 │ ─►│ 2 │ ─►│ 3 │ ─►│ 4 │ ─►│ 5 │ ─► ✗
└───┘   └───┘   └───┘   └───┘   └───┘   └───┘
          ↑       ↑
       leftPre  currNode
```

`currNode` hamesha `leftPre.next` hai, dono saath chalte hain. `left - 1` steps kyunki `leftPre` dummy se shuru hua (position 0), aur use position `left - 1` pe rukna hai.

### 4.3 `subListHead` save karo

```java
// Reverse ke baad ye hisse ka tail banega
ListNode subListHead = currNode;
```

#### ⭐ Kyun save kiya?

Reverse loop `currNode` ko aage le jata hai, to hisse ka pehla node (2) haath se nikal jata hai. Par reverse ke baad wahi node **tail** hai, aur use `5` se jodna hai. Isliye loop se pehle uska reference rakh liya.

### 4.4 Beech wala hissa reverse karo: O(right - left)

```java
// <= isliye: hisse mein (right - left + 1) nodes hain, sab ko reverse karna hai
ListNode preNode = null;
for (int i = 0; i <= right - left; i++) {
    ListNode nextNode = currNode.next;
    currNode.next = preNode;
    preNode = currNode;
    currNode = nextNode;
}
```

Ye bilkul wahi 4 lines hain jo `ReverseLinkedList.reverse` mein hain. Farak sirf itna: wahan loop `currNode != null` tak chalta hai, yahan **ginti** se (`right - left + 1` baar).

#### Dry run (`left = 2`, `right = 4`)

| i | nextNode | currNode.next = preNode | preNode | currNode |
|---|---|---|---|---|
| start | – | – | null | 2 |
| 0 | 3 | 2 → ✗ | 2 | 3 |
| 1 | 4 | 3 → 2 | 3 | 4 |
| 2 | 5 | 4 → 3 | 4 | 5 |

Loop khatam. Ab:
- `preNode = 4` → reversed hisse ka **naya head**
- `currNode = 5` → hisse ke **baad** wala node
- `subListHead = 2` → reversed hisse ka **tail** (abhi `2 → ✗`)

#### ⭐ `<=` kyun, `<` kyun nahi?

Hisse mein `right - left + 1` nodes hain (yahan 4 - 2 + 1 = 3: nodes 2, 3, 4). Har node ka link ulta karna hai, to loop `i = 0 … right - left` chalna chahiye.

```
❌ i < right - left   → sirf 2 aur 3 ulte, 4 chhoot gaya → 1 -> 3 -> 2 -> 4 -> 5
✅ i <= right - left  → 2, 3, 4 teeno ulte              → 1 -> 4 -> 3 -> 2 -> 5
```

#### ⭐ Loop ke baad `currNode` kahan hai?

Hisse ke **just baad** wale node pe (yahan 5). `right = n` ho (tail tak reverse), to `currNode = null`. Dono case mein `subListHead.next = currNode` sahi hai.

### 4.5 Teen tukde jodo

```java
// Teen tukde jodo: [aage] -> [reversed hissa] -> [baaki]
leftPre.next = preNode;
subListHead.next = currNode;
```

```
Loop ke baad (tukde alag-alag, 1 abhi bhi purane 2 ko point karta hai):
┌───┐
│ 1 │ ─► 2           ┌───┐   ┌───┐   ┌───┐          ┌───┐
└───┘                │ 4 │ ─►│ 3 │ ─►│ 2 │ ─► ✗     │ 5 │ ─► ✗
  ↑                  └───┘   └───┘   └───┘          └───┘
leftPre                ↑               ↑              ↑
                    preNode      subListHead       currNode

Baad mein:
┌───┐   ┏━━━┓   ┌───┐   ┏━━━┓   ┌───┐
│ 1 │ ─►┃ 4 ┃ ─►│ 3 │ ─►┃ 2 ┃ ─►│ 5 │ ─► ✗      ← 1→4 aur 2→5 naye links
└───┘   ┗━━━┛   └───┘   ┗━━━┛   └───┘
```

| Link | Kya jodta hai |
|---|---|
| `leftPre.next = preNode` | aage ka tukda → reversed hisse ka naya head |
| `subListHead.next = currNode` | reversed hisse ka tail → baaki list |

### 4.6 `return dummy.next`

```java
return dummy.next;
```

#### ⭐ `head` return kyun nahi?

`left = 1` pe head badal jata hai. Example: `1 -> 2 -> 3 -> 4 -> 5`, `left = 1`, `right = 3`:
- `leftPre = dummy`, `subListHead = 1`
- reverse ke baad `preNode = 3`, `currNode = 4`
- join: `dummy.next = 3`, `1.next = 4`

```
❌ return head;        // head abhi bhi node 1 hai → "1 -> 4 -> 5 -> null" (3 aur 2 kho gaye)
✅ return dummy.next;  // dummy.next = 3 → "3 -> 2 -> 1 -> 4 -> 5 -> null"
```

Dummy hamesha list ke asli start ko point karta hai, chahe head badle ya na badle.

### 4.7 `main(String[] args)`

| List | left, right | Output | Kya test hua |
|---|---|---|---|
| `1 2 3 4 5` | 2, 4 | `1 -> 4 -> 3 -> 2 -> 5 -> null` | beech ka hissa |
| `1 2 3 4 5` | 1, 5 | `5 -> 4 -> 3 -> 2 -> 1 -> null` | poori list |
| `1 2 3 4 5` | 1, 3 | `3 -> 2 -> 1 -> 4 -> 5 -> null` | head badla (dummy ka kaam) |
| `1 2 3 4 5` | 3, 5 | `1 -> 2 -> 5 -> 4 -> 3 -> null` | tail tak (`currNode` = null) |
| `5` | 1, 1 | `5 -> null` | single node |
| `3 5` | 1, 2 | `5 -> 3 -> null` | 2 nodes |
| `1 2 3` | 2, 2 | `1 -> 2 -> 3 -> null` | `left == right`, 1 node ka "reverse" |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/linkedlist/ReverseLinkedListII.java
```

---

## 5. Complexity summary

| Approach | Time | Space | Passes | Kab lo |
|---|---|---|---|---|
| Values array mein copy, ulta karke wapas likho | O(n) | O(n) | 2+ | jaldi likhna ho, par interviewer "links badlo" bolega |
| **Reverse + join (mera code)** | **O(n)** | **O(1)** | **1** | normal reverse yaad hai to sabse aasaan |
| Head insertion (`current` fix, nodes aage laao) | O(n) | O(1) | 1 | join step nahi chahiye, par 4 lines ka order tricky |

- **Time O(n):** pehla loop `left - 1` steps, reverse loop `right - left + 1` steps → total `right` ≤ n.
- **Space O(1):** sirf `dummy` + kuch pointers (`leftPre`, `currNode`, `subListHead`, `preNode`, `nextNode`).

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Input validation nahi hai.** Code maan ke chalta hai `1 ≤ left ≤ right ≤ n` (LeetCode guarantee).
   - `right > n` → reverse loop mein `currNode` null ho jayega → `currNode.next` pe `NullPointerException`.
   - `left > n` → pehle loop mein `currNode` null → NPE.
   - `left > right` → reverse loop 0 baar, `preNode = null` → `leftPre.next = null` se **list kat jaayegi**. Crash nahi, par galat answer.
2. **`<` mat likhna, `<=` chahiye.** Warna hisse ka last node reverse nahi hoga (upar 4.4).
3. **`subListHead` save karna mat bhoolna.** Uske bina reversed tail ko baaki list se nahi jod paoge, list wahin `✗` pe khatam ho jaayegi.
4. **Join ki dono lines zaroori hain.** Sirf `leftPre.next = preNode` likha to `2 → ✗` reh jayega aur `5` kho jaayega.
5. **`return head` mat likhna.** `left = 1` pe galat answer (upar 4.6).
6. **Original list badal jaati hai (in-place).** Caller ke paas purana `head` reference hai to woh ab beech ya end ke kisi node ko point karega.
7. **`ListNode` aur helpers `ReverseLinkedList` se aate hain.** Constructors aur `fromArray` / `toString` package-private hain, to ye class sirf `com.practice.linkedlist` package mein hi chalegi.

---

## 7. Quick revision ✅

- [ ] List = 3 tukde: [aage] → [ulta karna hai] → [baaki].
- [ ] Dummy node lagao, taaki `left = 1` alag case na bane.
- [ ] `leftPre` aur `currNode` ko `left - 1` steps chalao.
- [ ] `subListHead = currNode` save karo (ye reverse ke baad tail hai).
- [ ] Normal reverse, loop `i <= right - left` (`right - left + 1` nodes).
- [ ] Loop ke baad: `preNode` = naya head, `currNode` = hisse ke baad wala node.
- [ ] Jodo: `leftPre.next = preNode`, `subListHead.next = currNode`.
- [ ] `return dummy.next`. Time O(n), Space O(1).

