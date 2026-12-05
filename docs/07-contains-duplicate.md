# 07 · Contains Duplicate: HashSet se (meri implementation)

> Code: [`ContainsDuplicate.java`](../src/main/java/com/practice/array/ContainsDuplicate.java)
> Related: [06-bfs.md](06-bfs.md) (wahan bhi `visited` HashSet ka same "pehle dekha hai kya?" wala trick hai)

---

## 1. Ek line mein

Array mein koi number **do baar** aaya to `true`, warna `false`. Har number ko ek `HashSet` mein daalte jao; agar set bole "ye to pehle se hai", to duplicate mil gaya.

---

## 2. Picture se samjho

Example: `nums = [1, 2, 3, 1]`

```
index:   0   1   2   3
       [ 1 | 2 | 3 | 1 ]
                     ↑
                     ye 1 pehle (index 0 pe) aa chuka hai → duplicate!
```

`seen` set ka haal har step ke baad:

```
num = 1  →  seen = { 1 }            add() = true   (naya)
num = 2  →  seen = { 1, 2 }         add() = true   (naya)
num = 3  →  seen = { 1, 2, 3 }      add() = true   (naya)
num = 1  →  seen = { 1, 2, 3 }      add() = false  ← pehle se tha → return true
```

Dhyan do:
- Set mein **duplicate kabhi store nahi hota**. Yahi property hum use kar rahe hain.
- Jaise hi pehla duplicate mila, **turant return**. Baaki array dekhne ki zaroorat nahi (early exit).

---

## 3. Algo

```
1. Ek khaali HashSet "seen" banao
2. Har num ke liye:
      seen.add(num)
      agar add() ne false diya  → num pehle se tha → return true
3. Loop khatam, kuch nahi mila → return false
```

---

## 4. Method, step by step

### 4.1 `containsDuplicate(int[] nums)`: O(n)

```java
public boolean containsDuplicate(int[] nums){
    Set<Integer> seen = new HashSet<>();
    for(int num : nums){
       if(!seen.add(num)){
            return true; // Agar add karte waqt false return hua, iska matlab duplicate hai
       }
    }
    return false;
}
```

Har element ek baar dekha, aur `HashSet.add()` average O(1) hai. Isliye total O(n).

#### ⭐ `!seen.add(num)` kyun? (`contains` + `add` kyun nahi?)

`Set.add()` ek `boolean` return karta hai:
- `true` → element naya tha, add ho gaya
- `false` → element pehle se tha, kuch nahi badla

To ek hi call mein **check + insert** dono ho jaate hain.

```java
// ❌ Chalega, par do baar hashing (2 lookups)
if (seen.contains(num)) return true;
seen.add(num);

// ✅ Ek hi lookup, chhota code
if (!seen.add(num)) return true;
```

#### Dry run: `nums = [1, 2, 3, 4]` (no duplicate)

| Step | num | `seen.add(num)` | seen (baad mein) | Action |
|---|---|---|---|---|
| 1 | 1 | true | {1} | aage badho |
| 2 | 2 | true | {1, 2} | aage badho |
| 3 | 3 | true | {1, 2, 3} | aage badho |
| 4 | 4 | true | {1, 2, 3, 4} | aage badho |
| – | – | – | – | loop khatam → `return false` |

### 4.2 `main(String[] args)`

| Input | Output | Kyun |
|---|---|---|
| `[1, 2, 3, 1]` | `true` | 1 do baar |
| `[1, 2, 3, 4]` | `false` | sab unique |
| `[1, 1, 1, 3, 3, 4, 3, 2, 4, 2]` | `true` | index 1 pe hi 1 repeat, early exit |
| `[]` | `false` | loop chala hi nahi |

Run karne ke liye Java 25 chahiye (`IO.println` use hua hai):

```
java src/main/java/com/practice/array/ContainsDuplicate.java
```

---

## 5. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| Brute force (har pair compare) | O(n²) | O(1) | kabhi nahi, sirf samajhne ke liye |
| Sort karke neighbours compare | O(n log n) | O(1) / O(log n) | jab extra memory nahi deni ho (par input array badal jaata hai) |
| **HashSet (mera code)** | **O(n)** | **O(n)** | default / interview answer |

Space O(n) kyun: worst case (koi duplicate nahi) mein saare n elements set mein chale jaate hain.

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **`nums` null ho to `NullPointerException`**: `for(int num : nums)` null pe fail karega. Empty array `[]` theek hai (`false` aata hai).
2. **Autoboxing**: `Set<Integer>` mein har `int` ka `Integer` object banta hai. Bahut bade array pe memory zyada lagegi. Chalta hai, bas pata hona chahiye.
3. **`add()` ka return value ignore mat karna**: bahut log sirf `seen.add(num)` likhte hain aur alag se `contains` check karte hain. Return value hi asli trick hai.
4. **Sort wala approach input badal deta hai**: agar caller ko original order chahiye, to sort approach mein pehle copy banani padegi.

---

## 7. Quick revision ✅

- [ ] Har number `HashSet` mein daalo; set duplicate store nahi karta.
- [ ] `set.add(x)` → `false` matlab x pehle se tha.
- [ ] `!seen.add(num)` = check + insert ek hi call mein.
- [ ] Pehla duplicate milte hi `return true` (early exit).
- [ ] Time O(n), Space O(n). Sort approach: O(n log n), O(1) extra.
- [ ] Same "pehle dekha hai kya?" pattern BFS/DFS ke `visited` set mein bhi hai.
