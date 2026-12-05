# 11 · Top K Frequent Elements: Bucket sort se (meri implementation)

> Code: [`TopKFrequent.java`](../src/main/java/com/practice/array/TopKFrequent.java)
> Related: [`FrequencyCount.java`](../src/main/java/com/practice/array/FrequencyCount.java) (step 1 wahi hai), [10-group-anagrams.md](10-group-anagrams.md) (`List<List<...>>` aur `Map` ka same pattern)

---

## 1. Ek line mein

Array mein sabse zyada baar aane wale `k` numbers return karo. Trick: pehle har number ki frequency gino, phir **frequency ko hi index bana do** (bucket), aur peeche se padho. Sorting ki zaroorat hi nahi → O(n).

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Problem ko todo
"Top k frequent" = do kaam:
1. Har number **kitni baar** aaya → frequency map (ye `FrequencyCount` mein kar chuke ho).
2. Frequency ke hisaab se **sabse bade k** nikaalo.

Pehla kaam O(n) hai, asli sawaal doosra hai.

### Step 2: Seedha tareeka: sort
Map ki entries ko frequency ke hisaab se descending sort karo, pehle k le lo.
→ O(n log n). Kaam karta hai, par problem bolta hai "better than O(n log n)".

### Step 3: Poora sort kyun? Sirf top k chahiye → Heap
Size `k` ka **min-heap** rakho. Har entry daalo; size `k` se bada ho to sabse chhoti frequency nikaal do. End mein heap mein top k bachte hain.
→ O(n log k). Better, par abhi bhi log hai.

### Step 4: Observation jo O(n) deta hai ⭐
**Frequency ki range chhoti aur fixed hai**: koi bhi number kam se kam 1 baar aur zyada se zyada `n` baar aa sakta hai.

Jab values ki range `0..n` ho, to unhe **compare karke sort karne** ki zaroorat nahi: seedha **index** bana do (counting sort / bucket sort jaisa).

```
buckets[f] = un numbers ki list jo exactly f baar aaye
```

### Step 5: Ek bucket mein ek se zyada number?
Ho sakta hai do numbers ki frequency same ho (5 aur 9 dono 2 baar). Isliye har bucket ek **List** hai, single int nahi → `List<List<Integer>>`.

### Step 6: Top k kaise nikaalein?
Index jitna bada, frequency utni zyada. To **peeche se** (`f = n` se 1 tak) padho, numbers uthao, `k` hote hi ruk jao.

---

## 3. Picture se samjho

Example: `nums = [1, 1, 1, 2, 2, 3]`, `k = 2`, `n = 6`

**Step A: frequency map**

```
nums:  [ 1 | 1 | 1 | 2 | 2 | 3 ]

freq:  1 → 3
       2 → 2
       3 → 1
```

**Step B: buckets (index = frequency)**

```
index (f):    0      1      2      3      4      5      6
            ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐ ┌────┐
buckets:    │ [] │ │[3] │ │[2] │ │[1] │ │ [] │ │ [] │ │ [] │
            └────┘ └────┘ └────┘ └────┘ └────┘ └────┘ └────┘
                                                        ◄── yahan se padhna shuru
```

**Step C: peeche se padho, k = 2 hote hi ruk jao**

```
f=6 []  → skip
f=5 []  → skip
f=4 []  → skip
f=3 [1] → result = [1, _]
f=2 [2] → result = [1, 2]   ← index == k, return ✅
f=1 [3] → kabhi padha hi nahi
```

Dhyan do:
- Buckets apne aap **frequency ke order** mein hain, kyunki index hi frequency hai. Koi compare/sort nahi hua.
- Zyadatar buckets khaali hote hain. Isliye ye O(n) space leta hai, par time phir bhi O(n) hai.

---

## 4. Algo

```
1. freq = HashMap<number, count>
   har num ke liye: freq[num] = freq[num] + 1 (default 0)

2. buckets = n + 1 khaali lists (index 0..n)
   har (num, count) entry ke liye: buckets[count].add(num)

3. result = int[k], index = 0
   f = n se 1 tak (aur jab tak index < k):
       buckets[f] ke har num ke liye:
           result[index++] = num
           index == k → return result

4. return result
```

---

## 5. Code, step by step

### 5.1 Frequency gino: O(n)

```java
Map<Integer, Integer> freq = new HashMap<>();
for(int num : nums){
    freq.put(num, freq.getOrDefault(num, 0) +1);
}
```

`getOrDefault(num, 0)`: pehli baar number aaye to map mein kuch nahi hai, `null + 1` pe NPE aata. Default 0 se bach jaate hain. Har element ek baar → O(n).

### 5.2 Buckets banao: O(n)

```java
List<List<Integer>> buckets = new ArrayList<>();
for(int i=0;i<=nums.length;i++){
    buckets.add(new ArrayList<>());
}
```

#### ⭐ Size `n + 1` kyun (`<=` kyun, `<` kyun nahi)?

Frequency `1..n` ho sakti hai. Agar saare elements same hain (`[7,7,7]`), to frequency = `n` = 3, aur `buckets.get(3)` chahiye.

```
n = 3
❌ i < n   → index 0, 1, 2       → buckets.get(3) → IndexOutOfBoundsException
✅ i <= n  → index 0, 1, 2, 3    → buckets.get(3) chalega
```

Index 0 kabhi use nahi hota (koi number 0 baar map mein nahi hota), bas index ko frequency ke barabar rakhne ke liye hai.

#### ⭐ `List<List<Integer>>` kyun, `List<Integer>[]` kyun nahi?

Java mein generic array (`new List<Integer>[n]`) seedha nahi bana sakte (generic array creation error / unchecked cast warning). `List<List<Integer>>` saaf aur safe hai.

### 5.3 Numbers ko bucket mein daalo: O(distinct)

```java
for(Map.Entry<Integer, Integer> entry : freq.entrySet()){
    //array se list us freq ki us position ke list nikali
    List<Integer> list = buckets.get(entry.getValue());
    //fir us position pe key daal di
    // jaise 1 3 baar hai to buckets[3] = [1, ...]
    list.add(entry.getKey());
}
```

- `entry.getKey()` = **number**
- `entry.getValue()` = **frequency** → yahi bucket ka index

| entry | getValue() (freq) | getKey() (num) | Kya hua |
|---|---|---|---|
| 1=3 | 3 | 1 | `buckets[3].add(1)` |
| 2=2 | 2 | 2 | `buckets[2].add(2)` |
| 3=1 | 1 | 3 | `buckets[1].add(3)` |

`list` wahi object hai jo `buckets` ke andar hai (reference), isliye `list.add` seedha bucket badal deta hai. Wapas `set` karne ki zaroorat nahi ([10-group-anagrams.md](10-group-anagrams.md) wala same point).

Pehle / baad mein:

```
Pehle:   [ [] , [] , [] , [] , [] , [] , [] ]
           0    1    2    3    4    5    6

Baad mein:
         [ [] , [3], [2], [1], [] , [] , [] ]
                 ▲    ▲    ▲
                 │    │    └─ 1 teen baar
                 │    └────── 2 do baar
                 └─────────── 3 ek baar
```

### 5.4 Peeche se padho, k nikaalo: O(n)

```java
int[] result = new int[k];
int index = 0;
for(int f = nums.length; f > 0 && index < k; f--){
    for(int num : buckets.get(f)){
        result[index++] = num;
        if(index == k){
            return result;
        }
    }
}
return result;
```

**Outer loop** (kaunsa bucket):
- `f = nums.length` → sabse badi possible frequency se shuru.
- `f > 0` → bucket 0 skip (hamesha khaali).
- `index < k` → k mil gaye to aage mat jao.

**Inner loop** (us bucket ke numbers):
- `result[index++] = num` → pehle `result[index] = num`, phir `index + 1`.
- Khaali bucket pe inner loop chalta hi nahi.

#### ⭐ Inner `if(index == k)` kyun, jab outer mein `index < k` hai?

Outer condition sirf **bucket badalte waqt** check hoti hai. Ek bucket mein kai numbers ho sakte hain:

```
buckets[3] = [5, 9, 4],  k = 2

Bina inner check:
  result[0] = 5
  result[1] = 9
  result[2] = 4   ← ❌ ArrayIndexOutOfBoundsException (size sirf 2)

Inner check ke saath:
  result[0] = 5
  result[1] = 9 → index == 2 == k → return ✅
```

#### Dry run: `nums = [5,5,6,6,6,7,7,7,7]`, `k = 3`

freq = `{5=2, 6=3, 7=4}`, n = 9 → `buckets[2]=[5]`, `buckets[3]=[6]`, `buckets[4]=[7]`

| f | buckets[f] | Kya hua | result | index |
|---|---|---|---|---|
| 9..5 | [] | skip | [_, _, _] | 0 |
| 4 | [7] | add 7 | [7, _, _] | 1 |
| 3 | [6] | add 6 | [7, 6, _] | 2 |
| 2 | [5] | add 5, index == k → return | [7, 6, 5] | 3 |

### 5.5 `main(String[] args)`

| nums | k | Output | Kyun |
|---|---|---|---|
| `[1,1,1,2,2,3]` | 2 | `[1, 2]` | 1 (3 baar), 2 (2 baar) |
| `[1]` | 1 | `[1]` | akela element, freq = n = 1 (size n+1 yahan kaam aaya) |
| `[4,4,-1,-1,-1,7]` | 1 | `[-1]` | negatives bhi chalte hain (number key hai, index nahi) |
| `[5,5,6,6,6,7,7,7,7]` | 3 | `[7, 6, 5]` | output frequency ke descending order mein |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/TopKFrequent.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Buckets ka size `n + 1`**: `<` likha to saare-same-elements wale case (`[7,7,7]`) pe `IndexOutOfBoundsException`.
2. **Inner `index == k` check zaroori**: ek bucket mein k se zyada numbers hon to bina iske `ArrayIndexOutOfBoundsException`.
3. **`k` > distinct numbers**: `result` ke bache khane **`0`** reh jaayenge, koi error nahi. `0` asli number bhi ho sakta hai, to galat answer jaisa dikhega. (LeetCode guarantee karta hai `k <= distinct`, isliye wahan chalta hai.)
4. **`k` negative → `NegativeArraySizeException`** (`new int[k]` pe). `nums` null → NPE.
5. **Tie ka order fixed nahi**: same frequency wale numbers ek bucket mein `HashMap` ke iteration order mein aate hain. Agar 2 aur 3 dono 2 baar aaye aur sirf ek chahiye, to koi bhi aa sakta hai.
6. **Negative numbers safe hain**: number map ki **key** hai, bucket ka index frequency hai. Number kabhi index nahi banta. (Valid Anagram ke `- 'a'` jaisa crash yahan nahi.)

---

## 7. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| Map + poora sort | O(n log n) | O(n) | simple, jab performance matter na kare |
| Map + min-heap (size k) | O(n log k) | O(n + k) | k bahut chhota ho, ya data stream ho (n pata na ho) |
| **Map + bucket sort (mera code)** | **O(n)** | **O(n)** | default / "better than n log n" wala answer |

O(n) kyun:
- Frequency map: n elements → O(n)
- Buckets banana: n + 1 lists → O(n)
- Buckets bharna: har distinct number ek baar → O(n)
- Padhna: outer max n + 1, inner total max distinct numbers → O(n)

Space O(n): map (distinct ≤ n) + n + 1 buckets + result k.

---

## 8. Quick revision ✅

- [ ] Do kaam: frequency gino (HashMap), phir top k nikaalo.
- [ ] Frequency ki range `1..n` hai → **frequency ko index bana do** (bucket sort), sort nahi.
- [ ] `buckets[f]` = un numbers ki list jo f baar aaye; size **n + 1** (`<=`).
- [ ] `buckets.get(entry.getValue()).add(entry.getKey())`: value = freq = index, key = number.
- [ ] Peeche se padho (`f = n` → 1), `index == k` pe turant return.
- [ ] Inner check zaroori: ek bucket mein kai numbers ho sakte hain.
- [ ] Time O(n), Space O(n). Heap: O(n log k), Sort: O(n log n).
