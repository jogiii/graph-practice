# 09 · Two Sum: HashMap se (meri implementation)

> Code: [`TwoSum.java`](../src/main/java/com/practice/array/TwoSum.java)
> Related: [07-contains-duplicate.md](07-contains-duplicate.md) (wahan HashSet: "dekha hai kya?"; yahan HashMap: "dekha hai kya, aur **kahan** dekha?")

---

## 1. Ek line mein

Array mein do **alag index** dhoondho jinke numbers ka sum `target` ho, aur un dono ke **index** return karo. Har number ke liye socho: "mujhe `target - num` chahiye, kya woh pehle aa chuka hai?"

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Problem ko dhyan se padho
- Return **index** karna hai, value nahi → sort karke index kho dena mehenga padega.
- Same element do baar use nahi kar sakte → `i != j`.
- (LeetCode guarantee: exactly ek answer hai.)

### Step 2: Brute force
Har pair try karo:

```java
for (int i = 0; i < n; i++)
    for (int j = i + 1; j < n; j++)
        if (nums[i] + nums[j] == target) return new int[]{i, j};
```

→ O(n²). Kaam karta hai, par interviewer poochega "better?"

### Step 3: Inner loop asal mein kya kar raha hai?
`i` fix hai to inner loop sirf ek cheez dhoondh raha hai: **`target - nums[i]`** kahin hai kya?
Ye ek **search / lookup** problem ban gaya. Aur fast lookup = **HashMap** (O(1)).

`a + b = target` ⟹ `b = target - a`. Is `b` ko hi **complement** kehte hain.

### Step 4: Map mein kya rakhein?
Humein index return karna hai → `value → index` map. (Set kaafi nahi, kyunki set index nahi batata.)

### Step 5: Two-pass → One-pass
- **Two-pass**: pehle saare numbers map mein daalo, phir dobara loop karke complement dhoondho. Par dhyan rakhna padta hai ki complement ka index khud `i` na ho (`[3,2,4], 6` mein 3 apne aap se jodi bana lega).
- **One-pass** (mera code): ek hi loop mein pehle **check**, phir **put**. Map mein sirf **pichhle** numbers hote hain, to khud se jodi banne ka sawaal hi nahi. ✅

### Step 6: Answer na mile to?
Problem guarantee deta hai, par code ko kuch return/throw to karna padega → `IllegalArgumentException`.

---

## 3. Picture se samjho

Example: `nums = [2, 7, 11, 15]`, `target = 9`

```
index:   0    1    2    3
       [ 2 |  7 | 11 | 15 ]
         ↑    ↑
         2 +  7 = 9  → answer [0, 1]
```

Map ka haal (value → index):

```
i = 0, num = 2:  complement = 9 - 2 = 7   map = { }          7 nahi mila → put 2
                                           map = { 2→0 }

i = 1, num = 7:  complement = 9 - 7 = 2   map = { 2→0 }      2 mila! ✅
                                           return [ map.get(2), 1 ] = [0, 1]
```

Dhyan do:
- Map = "ab tak dekhe gaye numbers ki diary".
- Jodi ka **doosra** number milne pe answer milta hai, pehle pe nahi. Isliye return mein pehle `map.get(complement)` (purana index), phir `i` (naya).

---

## 4. Algo

```
1. map = new HashMap (value → index)
2. i = 0 se n-1 tak:
       complement = target - nums[i]
       agar map mein complement hai → return [map.get(complement), i]
       warna map.put(nums[i], i)
3. Loop khatam → throw IllegalArgumentException
```

---

## 5. Code, step by step

### 5.1 `twoSum(int[] nums, int target)`: O(n)

```java
Map<Integer, Integer> map = new HashMap<>();
for(int i=0;i<nums.length;i++){
    int complement = target -nums[i];
    if(map.containsKey(complement)){
        return new int[]{map.get(complement), i};
    }
    map.put(nums[i], i);
}
throw new IllegalArgumentException("No two sum solution");
```

Har element ek baar, `containsKey` / `put` / `get` average O(1) → total O(n).

#### ⭐ Pehle check, phir put. Kyun?

Example `nums = [3, 2, 4]`, `target = 6`. Sahi answer `[1, 2]` (2 + 4).

```java
// ❌ Pehle put, phir check
map.put(nums[i], i);                 // i=0: map = {3→0}
if (map.containsKey(target - nums[i]))  // 6-3 = 3 → mil gaya!
    return ...;                      // [0, 0] ← 3 ko khud se jod diya

// ✅ Pehle check, phir put (mera code)
if (map.containsKey(complement)) ... // i=0: map khaali, 3 nahi mila
map.put(nums[i], i);                 // ab daalo
```

Check pehle → map mein sirf `i` se **pehle** wale index hain → `j < i` hamesha, same element kabhi nahi.

#### Dry run: `nums = [3, 2, 4]`, `target = 6`

| i | nums[i] | complement | map (check ke waqt) | Mila? | Action |
|---|---|---|---|---|---|
| 0 | 3 | 3 | {} | ❌ | put 3→0 |
| 1 | 2 | 4 | {3→0} | ❌ | put 2→1 |
| 2 | 4 | 2 | {3→0, 2→1} | ✅ | return [1, 2] |

#### Dry run: `nums = [3, 3]`, `target = 6` (duplicate values)

| i | nums[i] | complement | map (check ke waqt) | Mila? | Action |
|---|---|---|---|---|---|
| 0 | 3 | 3 | {} | ❌ | put 3→0 |
| 1 | 3 | 3 | {3→0} | ✅ | return [0, 1] |

Same value, alag index → valid. One-pass yahan bhi sahi chalta hai.

### 5.2 `main(String[] args)`

| nums | target | Output | Kyun |
|---|---|---|---|
| `[2, 7, 11, 15]` | 9 | `[0, 1]` | 2 + 7 |
| `[3, 2, 4]` | 6 | `[1, 2]` | 3 + 3 nahi (same index), 2 + 4 |
| `[3, 3]` | 6 | `[0, 1]` | duplicate values, alag index |
| `[-1, -2, -3, -4]` | -6 | `[1, 3]` | negatives bhi chalte hain |
| `[1, 2, 3]` | 100 | `Exception: No two sum solution` | koi jodi nahi |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/TwoSum.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Put pehle kar diya to bug**: element khud se jodi bana lega (`[3,2,4], 6` → `[0,0]`). Upar 5.1 dekho.
2. **Duplicate values pe `put` overwrite karta hai**: `map.put(3, 1)` purana `3→0` mita deta hai. Is problem mein chalta hai, kyunki overwrite hone se pehle check ho chuka hota hai, aur koi bhi valid jodi chalegi. Par agar "sabse pehli jodi" ya "saari jodiyan" chahiye ho, to dhyan dena.
3. **Answer na mile to exception**: return `null` ya `new int[0]` nahi karta. Caller ko `try/catch` lagana padega (main mein dikhaya hai).
4. **Overflow**: `target - nums[i]` bahut bade/chhote `int` pe overflow kar sakta hai (jaise `target = Integer.MIN_VALUE`, `nums[i] = 1`). Normal LeetCode constraints mein nahi hota.
5. **`nums` null → `NullPointerException`** (`nums.length` pe).
6. **Sort + two pointers yahan direct nahi**: sort karne se original index kho jaate hain. Woh approach tab lo jab array pehle se sorted ho (Two Sum II).

---

## 7. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| Brute force (do loops) | O(n²) | O(1) | n chhota ho / memory bilkul nahi |
| Sort + two pointers (index saath rakh ke) | O(n log n) | O(n) | array already sorted ho (Two Sum II) |
| HashMap two-pass | O(n) | O(n) | chalta hai, par `j != i` check yaad rakhna |
| **HashMap one-pass (mera code)** | **O(n)** | **O(n)** | default / interview answer |

Space O(n) kyun: worst case (jodi last mein mile ya na mile) mein lagbhag saare numbers map mein chale jaate hain.

---

## 8. Quick revision ✅

- [ ] `a + b = target` ⟹ `b = target - a` (complement).
- [ ] Map: **value → index** (index return karna hai, isliye Set nahi).
- [ ] Pehle `containsKey(complement)`, phir `put(nums[i], i)`. Ulta kiya to khud se jodi.
- [ ] Return order: `[map.get(complement), i]` (purana, naya).
- [ ] Duplicates (`[3,3]`) sahi chalte hain kyunki check put se pehle hai.
- [ ] Time O(n), Space O(n). Brute force O(n²).
- [ ] Sorted array ho to two pointers (O(1) space).
