# 15 · Longest Consecutive Sequence: HashSet + start se ginti (meri implementation)

> Code: [`LongestConsecutiveSequence.java`](../src/main/java/com/practice/array/LongestConsecutiveSequence.java)
> Related: [07-contains-duplicate.md](07-contains-duplicate.md) (HashSet basics), [11-top-k-frequent.md](11-top-k-frequent.md) (sort se bachne ka O(n) trick)

---

## 1. Ek line mein

Unsorted array mein sabse lambi **lagataar numbers** ki sequence (jaise `1, 2, 3, 4`) ki **length** batao, O(n) mein. Trick: sab numbers HashSet mein daalo, aur sirf un numbers se aage gino jo kisi sequence ke **start** hain (`num - 1` set mein nahi hai). Doosra tareeka (section 5.3): kisi bhi number se dono taraf phailo aur gine hue numbers ko **explored** mark karte jao.

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Problem samjho
- Array mein order matter nahi karta: `[100, 4, 200, 1, 3, 2]` mein `1, 2, 3, 4` hai → answer 4.
- Duplicates ginti mein ek hi baar: `[1, 2, 0, 1]` → `0, 1, 2` → 3.
- Return **length**, sequence nahi.

### Step 2: Sabse pehla idea: sort
Sort karo, phir ek loop mein dekho `nums[i] == nums[i-1] + 1` hai kya (duplicates skip).
→ O(n log n). Kaam karta hai, par problem bolta hai **O(n)**.

### Step 3: Sort kyun chahiye tha?
Sirf ye jaanne ke liye ki `x` ke baad `x + 1` hai kya. Ye ek **lookup** sawaal hai → HashSet, O(1).

### Step 4: Har number se aage gino?
Har `num` ke liye `num+1, num+2, ...` set mein dhoondo.
Par `[1, 2, 3, 4]` mein: 1 se 4 tak, 2 se 3 tak, 3 se 2 tak, 4 se 1 tak gina → same sequence baar baar → **O(n²)** ❌.

### Step 5: Sirf **start** se gino ⭐
Sequence `1, 2, 3, 4` ko sirf ek baar, **1** se ginna kaafi hai. 1 start kyun hai? Kyunki **0 set mein nahi hai**.

```
num - 1 set mein hai   → num beech mein hai, skip
num - 1 set mein nahi  → num START hai, yahan se gino
```

Ab har sequence sirf ek baar gini jaati hai → **O(n)**.

### Step 6: Duplicates?
Set mein daalte hi duplicates hat jaate hain. Aur loop **set pe** chalao, array pe nahi (gotcha #2).

---

## 3. Picture se samjho

Example: `nums = [100, 4, 200, 1, 3, 2]`

Number line pe set:

```
      1   2   3   4                 100           200
 ... ─●───●───●───●─── ... ─────────●───── ... ───●──── ...
      ▲                             ▲             ▲
    start                         start         start
   (0 nahi)                     (99 nahi)     (199 nahi)
      └──── length 4 ────┘        length 1      length 1
```

Har number ka faisla:

```
num   num-1 set mein?   Kya kiya
 1         0 ✗          START → 2 ✓ 3 ✓ 4 ✓ 5 ✗ → length 4
 2         1 ✓          skip
 3         2 ✓          skip
 4         3 ✓          skip
100       99 ✗          START → 101 ✗ → length 1
200      199 ✗          START → 201 ✗ → length 1
```

Dhyan do:
- `while` loop sirf **3 baar** chala (start 1, 100, 200 pe), 6 baar nahi.
- 2, 3, 4 ko `while` ne ek baar chhua (1 ki ginti mein), aur `for` ne ek baar (skip karte waqt). Har number max 2 baar → O(n).

---

## 4. Algo

```
1. set = HashSet(nums)
2. longest = 0
3. set ke har num ke liye:
       set mein num - 1 hai → skip
       current = num, length = 1
       jab tak set mein current + 1 hai:
           current++, length++
       longest = max(longest, length)
4. return longest
```

---

## 5. Code, step by step

### 5.1 Set banao: O(n)

```java
Set<Integer> set = new HashSet<>();
for (int num : nums) {
    set.add(num);
}
```

Do kaam: O(1) lookup, aur duplicates apne aap hat jaate hain (`[1, 2, 0, 1]` → `{0, 1, 2}`).

### 5.2 Start dhoondo aur gino: O(n)

```java
int longest = 0;
for (int num : set) {
    if (set.contains(num - 1)) {
        continue;                       // start nahi hai
    }
    int current = num;
    int length = 1;
    while (set.contains(current + 1)) {
        current++;
        length++;
    }
    longest = Math.max(longest, length);
}
return longest;
```

#### ⭐ Nested loop phir bhi O(n) kyun?

`for` ke andar `while` dekh ke lagta hai O(n²). Par:
- `while` sirf **start** pe chalta hai.
- Har number **ek hi sequence** ka hissa hai, aur har sequence ek hi baar gini jaati hai.
- To saare `while` milake **total** max n steps chalte hain.

```
for:    n iterations (har number ek baar)
while:  sab starts milake total ≤ n steps
───────────────────────────────────────
total:  ≤ 2n  → O(n)
```

Ye **amortized** O(n) hai: ek `while` lamba chal sakta hai, par total fixed hai.

#### ⭐ `longest = 0` se kyun, 1 se kyun nahi?

Empty array → set khaali → loop chala hi nahi → `0` return. 1 se shuru kiya to empty array pe galat `1`.

#### Dry run: `[0, 3, 7, 2, 5, 8, 4, 6, 0, 1]`

set = `{0, 1, 2, 3, 4, 5, 6, 7, 8}` (duplicate 0 hata)

| num | num-1 set mein? | Kya hua | length | longest |
|---|---|---|---|---|
| 0 | -1 ✗ | START → 1,2,...,8 ✓, 9 ✗ | 9 | 9 |
| 1 | 0 ✓ | skip | – | 9 |
| 2 | 1 ✓ | skip | – | 9 |
| ... | ✓ | skip | – | 9 |
| 8 | 7 ✓ | skip | – | 9 |

Sirf ek baar `while` chala, 8 steps. Answer **9**.

(HashSet ka iteration order fixed nahi hai, par answer pe farak nahi padta: start kabhi bhi aaye, woh poori sequence ginega, aur beech wale hamesha skip honge.)

### 5.3 Doosra tareeka: `longestConsecutiveExplored(int[] nums)`, explored map: O(n) ⭐

**Idea:** start dhoondhne ki jagah, **kisi bhi** number se shuru karo aur **dono taraf** phailo (aage `num+1, num+2, ...`, peeche `num-1, num-2, ...`). Jo number gin liya, use **TRUE (explored)** mark kar do, taaki woh dobara kabhi na gina jaaye. (Graph mein BFS/DFS ka `visited` jaisa: [06-bfs.md](06-bfs.md).)

```java
int longestLength = 0;
Map<Integer, Boolean> exploredMap = new HashMap<>();
for (int num : nums) {
    exploredMap.put(num, Boolean.FALSE);
}

for (int num : nums) {
    int currentLength = 1;

    // Check in forward direction
    int nextNum = num + 1;
    while (exploredMap.containsKey(nextNum) && exploredMap.get(nextNum) == false) {

        currentLength++;
        exploredMap.put(nextNum, Boolean.TRUE);

        // Move to the next number
        nextNum++;
    }

    // Check in reverse direction
    int prevNum = num - 1;
    while (exploredMap.containsKey(prevNum) && !exploredMap.get(prevNum)) {
        currentLength++;
        exploredMap.put(prevNum, Boolean.TRUE);
        prevNum--;
    }

    longestLength = Math.max(longestLength, currentLength);
}

return longestLength;
```

**Map ka matlab:**

| Map mein | Matlab |
|---|---|
| key nahi hai | number array mein hi nahi → sequence yahan toot-ti hai |
| `FALSE` | number hai, abhi kisi ne gina nahi → gin sakte hain |
| `TRUE` | number pehle hi kisi sequence mein gin liya → ruk jao |

#### Picture: `[2, 20, 4, 10, 3, 4, 5]`, `num = 2` pe

```
Pehle:   2:F   3:F   4:F   5:F       10:F   20:F

num = 2:     ──► aage:  3 ✓  4 ✓  5 ✓  6 ✗(key nahi)
          ◄── peeche:  1 ✗(key nahi)
          currentLength = 1 + 3 = 4

Baad mein: 2:F  ┏━━━┓┏━━━┓┏━━━┓  10:F  20:F
                ┃3:T┃┃4:T┃┃5:T┃              ← explored
                ┗━━━┛┗━━━┛┗━━━┛
```

#### Dry run: `[2, 20, 4, 10, 3, 4, 5]`

| num | Aage (forward) | Peeche (reverse) | currentLength | Naye TRUE | longestLength |
|---|---|---|---|---|---|
| 2 | 3 F✓, 4 F✓, 5 F✓, 6 ✗ | 1 ✗ | 4 | 3, 4, 5 | 4 |
| 20 | 21 ✗ | 19 ✗ | 1 | – | 4 |
| 4 | 5 **T** → ruko | 3 **T** → ruko | 1 | – | 4 |
| 10 | 11 ✗ | 9 ✗ | 1 | – | 4 |
| 3 | 4 **T** → ruko | 2 F✓, 1 ✗ | 2 | 2 | 4 |
| 4 (dup) | 5 T | 3 T | 1 | – | 4 |
| 5 | 6 ✗ | 4 T | 1 | – | 4 |

Answer **4** ✅

#### ⭐ Sahi answer kyun aata hai?
Kisi sequence ka **jo number sabse pehle** loop mein aaye, us waqt us sequence ka koi bhi number TRUE nahi hota (marking sirf usi sequence ke andar phailti hai). To woh number aage aur peeche dono taraf **poori sequence** gin leta hai. Baad wale numbers kam ginte hain, par `Math.max` sabse badi ginti rakh leta hai.

#### ⭐ Nested loops phir bhi O(n) kyun?
Har `while` step ek number ko **FALSE → TRUE** karta hai, aur TRUE kabhi wapas FALSE nahi hota. To saare `while` loops milake max **n** steps. `for` n baar → total O(n).

#### ⭐ Is method ki ek kami: `num` khud kabhi TRUE nahi hota
Dry run mein dekho: `num = 2` ne 3, 4, 5 ko mark kiya, par **2 ko nahi**. Baad mein `num = 3` peeche gaya aur 2 ko phir se gina (`currentLength = 2`). Answer pe farak nahi padta (max 4 hi rehta hai), aur O(n) bhi rehta hai, bas thoda faltu kaam hota hai. Fix chahiye ho to (logic same rakhte hue):

```java
if (exploredMap.get(num)) continue;   // pehle se gina hua, skip
exploredMap.put(num, Boolean.TRUE);   // khud ko bhi mark karo
```

#### Dono tareeke side by side

| | `longestConsecutive` (start-only) | `longestConsecutiveExplored` (explored map) |
|---|---|---|
| Structure | `HashSet<Integer>` | `HashMap<Integer, Boolean>` |
| Kahan se ginti | sirf start (`num - 1` nahi hai) | kisi bhi number se |
| Direction | sirf aage | aage + peeche |
| Repeat kaise roka | start check | TRUE marking (visited) |
| Loop kis pe | `set` (duplicates nahi) | `nums` (duplicates safe, kyunki marked numbers dobara nahi gine jaate) |
| Time / Space | O(n) / O(n) | O(n) / O(n) (Boolean values ki wajah se thodi zyada memory) |

### 5.4 `main(String[] args)`

Har input pe **dono methods** chalata hai aur expected se compare karta hai (`✅` / `❌`).

| nums | Output | Kyun |
|---|---|---|
| `[2, 20, 4, 10, 3, 4, 5]` | `4` | 2, 3, 4, 5 (duplicate 4 ek hi baar) |
| `[0, 3, 2, 5, 4, 6, 1, 1]` | `7` | 0..6 (duplicate 1 ek hi baar) |
| `[100, 4, 200, 1, 3, 2]` | `4` | 1, 2, 3, 4 |
| `[0, 3, 7, 2, 5, 8, 4, 6, 0, 1]` | `9` | 0..8, duplicate 0 ek hi baar |
| `[1, 2, 0, 1]` | `3` | 0, 1, 2 (duplicate 1 length nahi badhata) |
| `[-3, -1, -2, 5]` | `3` | negatives: -3, -2, -1 |
| `[10]` | `1` | akela number bhi length 1 ki sequence |
| `[]` | `0` | khaali |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/LongestConsecutiveSequence.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Start check (`num - 1`) hi asli trick hai**: hata diya to answer sahi aayega, par O(n²). `[1, 2, ..., 100000]` pe TLE.
2. **Loop `set` pe chalao, `nums` pe nahi**: `nums` pe chalaya to duplicate starts har baar poori sequence ginenge. Jaise `[1, 1, 1, ..., 1, 2, 3, ..., n]` (bahut saare 1) → har 1 pe n steps → O(n²). Set pe har start ek hi baar aata hai.
3. **Integer overflow (edge case)**: `num + 1` at `Integer.MAX_VALUE` wrap ho ke `Integer.MIN_VALUE` ban jaata hai. Agar set mein dono hon (`[MAX_VALUE, MIN_VALUE]`), code unhe consecutive maan ke `2` dega, jabki sahi `1` hai. Is problem ke constraints (`-10^9 <= nums[i] <= 10^9`) mein ye kabhi nahi hota, kyunki `10^9 + 1` bhi `int` mein fit hai.
4. **`nums` null → `NullPointerException`**.
5. **Space O(n)**: set saare distinct numbers rakhta hai. O(1) space chahiye to sort wala approach (input array badal jaata hai).
6. **Explored method: `num` khud mark nahi hota**: later koi neighbour use dobara gin leta hai. Answer sahi, O(n) bhi, bas extra kaam (5.3 dekho).
7. **Explored method: `exploredMap.get(x) == false`**: `Boolean` object ko unbox karke compare hota hai. Yahan safe hai kyunki `containsKey` pehle check hota hai; bina uske `get` `null` deta aur unboxing pe `NullPointerException`.

---

## 7. Complexity summary

| Approach | Time | Space | Note |
|---|---|---|---|
| Har num se aage gino (bina start check) | O(n²) | O(n) | same sequence baar baar |
| Sort + ek pass | O(n log n) | O(1) / O(log n) | duplicates skip karna yaad rakho; input badal jaata hai |
| **HashSet + sirf start se ginti (mera code)** | **O(n)** | **O(n)** | default / interview answer |
| **Explored map, dono direction (mera code, doosra method)** | **O(n)** | **O(n)** | visited-marking soch; graph BFS/DFS jaisa |

O(n) kyun: set banana n, `for` n, saare `while` total ≤ n → O(n). (HashSet ka O(1) average hai.)

---

## 8. Quick revision ✅

- [ ] Sort ki zaroorat sirf "`x + 1` hai kya?" ke liye thi → HashSet lookup.
- [ ] Start = jiska `num - 1` set mein **nahi** hai. Sirf start se gino.
- [ ] Start se `while (set.contains(current + 1))` aage badho.
- [ ] Nested loop phir bhi O(n): har number max 2 baar chhua jaata hai.
- [ ] Loop **set** pe, `nums` pe nahi (duplicate starts).
- [ ] `longest = 0` (empty array).
- [ ] Doosra tareeka: kisi bhi num se **aage + peeche** phailo, gine hue numbers TRUE mark karo (visited).
- [ ] TRUE kabhi FALSE nahi hota → saare while milake ≤ n → O(n).
- [ ] Time O(n), Space O(n). Sort: O(n log n).
