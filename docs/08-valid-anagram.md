# 08 · Valid Anagram: count array se (meri implementation)

> Code: [`ValidAnagram.java`](../src/main/java/com/practice/array/ValidAnagram.java)
> Animation: [valid-anagram.html](animations/valid-anagram.html) (browser mein kholo, step by step chalao)
> Related: [07-contains-duplicate.md](07-contains-duplicate.md) (wahan HashSet se "dekha hai kya?", yahan array se "kitni baar dekha?")

---

## 1. Ek line mein

Do strings **anagram** hain agar dono mein **same letters, same count** mein hon, order kuch bhi ho. `"anagram"` aur `"nagaram"` anagram hain; `"rat"` aur `"car"` nahi.

---

## 2. Soch kaise banti hai (thought process) ⭐

Interview mein seedha final code mat likho. Is ladder pe chadho:

### Step 1: Definition ko dhyan se padho
"Same letters, same count, order matter nahi karta."
→ Matlab order hata do, sirf **har letter ki ginti** compare karo. Yahi poora problem hai.

### Step 2: Brute force (sirf sochne ke liye)
`s` ke saare permutations banao, dekho koi `t` ke barabar hai kya.
→ O(n!) ❌. Bekaar, par isse samajh aata hai ki asli cheez "letters ka set + count" hai, order nahi.

### Step 3: Order hatane ka pehla tareeka: Sort
Dono ko sort karo: `"anagram"` → `"aaagmnr"`, `"nagaram"` → `"aaagmnr"`. Equal hain → anagram.
→ O(n log n). Theek hai, par sorting sirf ginti nikalne ke liye zyada kaam hai.

### Step 4: Seedha ginti karo: HashMap
`s` ke har letter ka count map mein, `t` ka alag map mein, dono maps compare karo.
→ O(n). Ab fast hai, par do maps aur boxing (`Character`, `Integer`).

### Step 5: Sirf 26 letters hain → Map ki jagah array
Problem bolta hai sirf lowercase `a-z`. To key ke liye hashing ki zaroorat nahi:
`letter - 'a'` seedha index de deta hai (`'a'→0 ... 'z'→25`).
→ `int[26]`. Space fixed, O(1).

### Step 6: Do arrays ki jagah ek: +1 / −1 trick
Do count arrays banake compare karne ki jagah:
- `s` ka letter aaye → **+1**
- `t` ka letter aaye → **−1**

Agar anagram hain to har letter jitni baar `+` hua utni baar `−` bhi hoga → **sab khane 0**.
Aur dono strings ki length same hai, to ek hi loop mein dono ko process kar sakte hain. ✅ Yahi mera code hai.

### Step 7: Sasta early check
Length alag hai to anagram ho hi nahi sakta. Ye check pehle lagao: O(1), aur loop ko safe bhi banata hai (section 6 dekho).

---

## 3. Picture se samjho

`count` array (26 khane), letter → index:

```
letter:   a   b   c   d   e  ...  m   n  ...  r  ...  z
index:    0   1   2   3   4  ...  12  13 ...  17 ...  25
        [ 0 | 0 | 0 | 0 | 0 | ... | 0 | 0 |...| 0 |...| 0 ]
```

`s = "rat"`, `t = "car"` ke baad:

```
            a    c    r    t
count:   [  0 | -1 |  0 | +1 ]     (baaki sab 0)
                 ↑         ↑
         c sirf t mein   t sirf s mein   → anagram nahi
```

`s = "anagram"`, `t = "nagaram"` ke baad:

```
            a    g    m    n    r
count:   [  0 |  0 |  0 |  0 |  0 ]   → sab 0 → anagram ✅
```

Dhyan do:
- `+` aur `−` ek doosre ko cancel karte hain. Jo letter dono mein barabar baar hai, woh 0 pe khatam hota hai.
- Non-zero khana batata hai **kaunsa letter** gadbad hai: `+` = `s` mein zyada, `−` = `t` mein zyada.

---

## 4. Algo

```
1. Agar s.length() != t.length() → return false
2. count = new int[26]
3. i = 0 se n-1 tak:
       count[s[i] - 'a']++     // s ka letter +1
       count[t[i] - 'a']--     // t ka letter -1
4. count ka har khana check karo:
       koi bhi != 0 → return false
5. return true
```

---

## 5. Code, step by step

### 5.1 Length check: O(1)

```java
if(s.length() != t.length()){
    return false;
}
```

Alag length → letters ki ginti kabhi match nahi hogi. Ye check **zaroori** bhi hai, sirf optimization nahi (gotcha #2).

### 5.2 Counting loop: O(n)

```java
int[] count = new int[26]; // Assuming only lowercase letters a-z
for(int i=0;i<s.length();i++){
    int sIndex = s.charAt(i) - 'a'; // 'a'->0, 'b'->1, ... 'z'->25
    int tIndex = t.charAt(i) - 'a';

    count[sIndex]++; // s ka letter: +1
    count[tIndex]--; // t ka letter: -1
}
```

#### ⭐ `s.charAt(i) - 'a'` kyun?

`char` andar se ek number hai: `'a' = 97`, `'b' = 98` ... `'z' = 122`.

```
'a' - 'a' = 97 - 97 = 0
'c' - 'a' = 99 - 97 = 2
'z' - 'a' = 122 - 97 = 25
```

To har letter ko seedha uska khana mil jaata hai. Hashing nahi, isliye ye HashMap se tez hai.

#### Dry run: `s = "rat"`, `t = "car"`

| i | s[i] | t[i] | Kya hua | count (sirf non-zero) |
|---|---|---|---|---|
| 0 | r | c | r +1, c −1 | {r:1, c:−1} |
| 1 | a | a | a +1, a −1 | {r:1, c:−1} |
| 2 | t | r | t +1, r −1 | {c:−1, t:1} |

Loop ke baad `c = −1`, `t = 1` → non-zero → `false`.

#### Dry run: `s = "anagram"`, `t = "nagaram"`

| i | s[i] | t[i] | count (sirf non-zero) |
|---|---|---|---|
| 0 | a | n | {a:1, n:−1} |
| 1 | n | a | {} |
| 2 | a | g | {a:1, g:−1} |
| 3 | g | a | {} |
| 4 | r | r | {} |
| 5 | a | a | {} |
| 6 | m | m | {} |

Sab 0 → `true`.

### 5.3 Final check: O(26) = O(1)

```java
for(int c : count){
    if(c !=0){
        return false;
    }
}
return true;
```

Koi bhi khana non-zero matlab kisi letter ki ginti `s` aur `t` mein alag hai.

#### ⭐ Sirf sum check kyun nahi chalega?

Sum hamesha 0 hi hoga (jitne `+` utne `−`, kyunki length same hai):

```
"rat" vs "car":  c:-1 + t:+1 = 0   ← sum 0, phir bhi anagram nahi ❌
```

Isliye **har khana** alag se 0 hona chahiye ✅.

### 5.4 `main(String[] args)`

| s | t | Output | Kyun |
|---|---|---|---|
| `"anagram"` | `"nagaram"` | `true` | same letters, same count |
| `"rat"` | `"car"` | `false` | c aur t mismatch |
| `"ab"` | `"abc"` | `false` | length alag, step 1 pe hi exit |
| `"aab"` | `"abb"` | `false` | letters same, **count** alag (a:+1, b:−1) |
| `""` | `""` | `true` | loop chala hi nahi, sab 0 |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/ValidAnagram.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Capital letters / digits / space → `ArrayIndexOutOfBoundsException`**:
   `'A' - 'a' = 65 - 97 = -32`, aur `-32` index nahi hota. `'{' - 'a' = 26` bhi bahar hai. Code sirf `a-z` ke liye safe hai.
   - Case ignore karna ho → `Character.toLowerCase(s.charAt(i)) - 'a'`
   - Case alag maana ho (ASCII) → `int[128]` aur `count[s.charAt(i)]++`
   - Unicode → `HashMap<Character, Integer>`
2. **Length check hata diya to?**
   - `t` chhota → `t.charAt(i)` pe `StringIndexOutOfBoundsException`.
   - `t` bada → loop `s.length()` tak hi chalega, `t` ke extra letters **dekhe hi nahi jaayenge**, galat `true` aa sakta hai. Jaise `"ab"` vs `"abc"`.
3. **`s` ya `t` null → `NullPointerException`** (`s.length()` pe).
4. **Sum check ka trap**: upar 5.3 dekho. Har khana check karo, sum nahi.

---

## 7. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| Permutations | O(n!) | O(n) | kabhi nahi |
| Sort + compare | O(n log n) | O(n) (char arrays) | jab character set bada/unknown ho aur map nahi chahiye |
| HashMap count | O(n) | O(k), k = distinct chars | Unicode / koi bhi character |
| **`int[26]` +1/−1 (mera code)** | **O(n)** | **O(1)** | sirf lowercase `a-z`: best |

Space O(1) kyun: array hamesha 26 ka hai, input kitna bhi bada ho.

---

## 8. Quick revision ✅

- [ ] Anagram = same letters + same count, order matter nahi.
- [ ] Pehle length check: alag → `false` (aur loop safe rehta hai).
- [ ] `c - 'a'` → letter ka index 0..25.
- [ ] Ek array, `s` pe `+1`, `t` pe `−1`; anagram ho to sab 0.
- [ ] Har khana check karo, sum nahi.
- [ ] Capital / non `a-z` → crash. Fix: `toLowerCase`, `int[128]`, ya HashMap.
- [ ] Time O(n), Space O(1).
