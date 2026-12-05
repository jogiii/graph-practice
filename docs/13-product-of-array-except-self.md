# 13 · Product of Array Except Self: Left / Right products (meri implementation)

> Code: [`ProductOfArrayExceptSelf.java`](../src/main/java/com/practice/array/ProductOfArrayExceptSelf.java)
> Related: [11-top-k-frequent.md](11-top-k-frequent.md) (wahan bhi "index ka matlab" samajhna hi asli trick tha)

---

## 1. Ek line mein

Har index `i` ke liye `nums[i]` ko chhod ke baaki sabka product chahiye, **bina division** ke, O(n) mein. Trick: "sab except `i`" = **`i` ke left wale sabka product × `i` ke right wale sabka product**. Dono ko pehle se arrays mein bhar lo.

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Brute force
Har `i` ke liye baaki sab multiply karo → O(n²) ❌.

### Step 2: Division wala shortcut
Sabka total product nikaalo, phir `total / nums[i]`.
- Problem bolta hai **division allowed nahi**.
- Aur `0` aaya to `total = 0`, `0 / 0` pe crash ❌.

### Step 3: "Except self" ko todo ⭐
`nums = [a, b, c, d]`, `i = 2` (c) ke liye:

```
  a   b  [c]  d
 └─┬─┘       └┬┘
  left       right

answer[2] = (a × b) × (d)
```

`nums[i]` hamesha **beech mein** hai. To answer = **left side ka product × right side ka product**. `nums[i]` kisi side mein nahi aata, isliye apne aap chhoot jaata hai. Division ki zaroorat hi nahi.

### Step 4: Har `i` ke liye left product dobara mat gino
`left[3] = a × b × c` aur `left[2] = a × b`. Dekho:

```
left[3] = (a × b) × c = left[2] × nums[2]
```

Har left product **pichhle left product × ek naya number** hai. To ek hi loop mein, pichhle answer ko reuse karke, saare left products O(n) mein. (Running sum / prefix sum jaisa, bas `+` ki jagah `×`.)

### Step 5: Right ke liye bhi same, ulti direction mein
`right[i] = right[i+1] × nums[i+1]`, isliye loop **right se left** chalega.

### Step 6: Combine
`ans[i] = left[i] × right[i]`. Teen loops, har ek O(n). ✅

(Aage: `left` ko seedha `ans` mein bharo aur right ke liye sirf ek `suffix` variable rakho → extra space O(1). Section 7 dekho.)

---

## 3. Picture se samjho

Example: `nums = [1, 2, 3, 4]`

```
index:      0     1     2     3
nums:    [  1  |  2  |  3  |  4  ]
```

Har index ke liye left aur right mein kaun hai:

```
i = 0:   left = (kuch nahi)       right = 2 × 3 × 4      → 1  × 24 = 24
i = 1:   left = 1                 right = 3 × 4          → 1  × 12 = 12
i = 2:   left = 1 × 2             right = 4              → 2  × 4  = 8
i = 3:   left = 1 × 2 × 3         right = (kuch nahi)    → 6  × 1  = 6
```

Teeno arrays:

```
index:      0     1     2     3
nums:    [  1  |  2  |  3  |  4  ]
left:    [  1  |  1  |  2  |  6  ]    ──► left se right bhara
right:   [ 24  | 12  |  4  |  1  ]    ◄── right se left bhara
ans:     [ 24  | 12  |  8  |  6  ]    = left × right (column-wise)
```

Dhyan do:
- `left[0]` aur `right[n-1]` = **1**: wahan side mein koi number hi nahi hai.
- Kisi bhi column mein `nums[i]` na `left[i]` mein hai na `right[i]` mein.

---

## 4. Algo

```
1. left[0] = 1
   i = 1 se n-1:   left[i] = left[i-1] * nums[i-1]

2. right[n-1] = 1
   i = n-2 se 0:   right[i] = right[i+1] * nums[i+1]

3. i = 0 se n-1:   ans[i] = left[i] * right[i]

4. return ans
```

---

## 5. Code, step by step

### 5.1 `left` array bharna: O(n) ⭐

```java
int[] left = new int[nums.length];
left[0] = 1;
for(int i=1;i<nums.length;i++){
    left[i] = left[i-1] * nums[i-1];
}
```

**Matlab:** `left[i]` = index `0` se `i-1` tak sabka product (i **shaamil nahi**).

#### `left[0] = 1` kyun?
- Index 0 ke left mein **koi number nahi**.
- "Kuch nahi ka product" = **1**, kyunki 1 se multiply karne pe kuch nahi badalta (jaise sum mein 0).
- `0` rakha to aage ke saare `left[i]` 0 ho jaayenge (har ek pichhle se multiply hota hai) ❌.

#### Loop `i = 1` se kyun?
`left[0]` haath se set kar diya. Aur loop mein `left[i-1]`, `nums[i-1]` hai: `i = 0` se chalaya to `left[-1]` → `ArrayIndexOutOfBoundsException`.

#### `nums[i-1]` kyun, `nums[i]` kyun nahi? ⭐
`left[i]` mein `nums[i]` **nahi** hona chahiye (woh "self" hai). Naya number jo left side mein judta hai woh `i` ke **just pehle** wala hai, yaani `nums[i-1]`.

```
left[i-1] = nums[0] × ... × nums[i-2]
left[i]   = nums[0] × ... × nums[i-2] × nums[i-1]
          = left[i-1]                 × nums[i-1]    ✅

❌ left[i] = left[i-1] * nums[i]   → nums[i] (self) shaamil, aur nums[i-1] chhoot gaya
```

#### Dry run (`nums = [1, 2, 3, 4]`)

| i | left[i-1] | nums[i-1] | left[i] | Matlab |
|---|---|---|---|---|
| 0 | – | – | **1** | left mein kuch nahi |
| 1 | 1 | 1 | **1** | 1 |
| 2 | 1 | 2 | **2** | 1 × 2 |
| 3 | 2 | 3 | **6** | 1 × 2 × 3 |

Pehle / baad mein:

```
Pehle:  left = [ 0 | 0 | 0 | 0 ]     (Java default)
                 ┏━┓
left[0] = 1:   [ ┃1┃ | 0 | 0 | 0 ]
                 ┗━┛
Baad mein:     [ 1 | 1 | 2 | 6 ]
                 └──►──►──►┘  har khana = pichhla × nums[pichhla index]
```

### 5.2 `right` array bharna: O(n) ⭐

```java
int[] right = new int[nums.length];
right[nums.length -1] = 1;
for(int i=nums.length -2;i>=0;i--){
    right[i] = right[i+1] * nums[i+1];
}
```

**Matlab:** `right[i]` = index `i+1` se `n-1` tak sabka product (i **shaamil nahi**).

Bilkul `left` ka mirror:

| `left` | `right` |
|---|---|
| `left[0] = 1` (pehle ke left mein kuch nahi) | `right[n-1] = 1` (last ke right mein kuch nahi) |
| loop `1 → n-1` (aage badho) | loop `n-2 → 0` (peeche jao) |
| `left[i-1] * nums[i-1]` (just pehle wala) | `right[i+1] * nums[i+1]` (just baad wala) |

#### Loop right se left kyun?
`right[i]` ko `right[i+1]` chahiye. Woh tabhi ready hoga jab hum **pehle bade index** bhar chuke hon. Left se chalaya to `right[i+1]` abhi 0 hoga ❌.

#### `i = n-2` se kyun?
`right[n-1]` haath se set ho gaya. Aur `n-1` se chalaya to `right[n]` / `nums[n]` → out of bound.

#### Dry run (`nums = [1, 2, 3, 4]`, n = 4)

| i | right[i+1] | nums[i+1] | right[i] | Matlab |
|---|---|---|---|---|
| 3 | – | – | **1** | right mein kuch nahi |
| 2 | 1 | 4 | **4** | 4 |
| 1 | 4 | 3 | **12** | 3 × 4 |
| 0 | 12 | 2 | **24** | 2 × 3 × 4 |

```
Baad mein:  right = [ 24 | 12 | 4 | 1 ]
                      └◄──◄───◄──┘   har khana = agla × nums[agla index]
```

### 5.3 Combine: O(n)

```java
int[] ans = new int[nums.length];
for(int i=0;i<nums.length;i++){
    ans[i] = left[i] * right[i];
}
return ans;
```

| i | left[i] | right[i] | ans[i] | Check |
|---|---|---|---|---|
| 0 | 1 | 24 | **24** | 2·3·4 ✅ |
| 1 | 1 | 12 | **12** | 1·3·4 ✅ |
| 2 | 2 | 4 | **8** | 1·2·4 ✅ |
| 3 | 6 | 1 | **6** | 1·2·3 ✅ |

### 5.4 Zero wala case: `[-1, 1, 0, -3, 3]`

```
index:    0    1    2    3    4
nums:   [ -1 |  1 |  0 | -3 |  3 ]
left:   [  1 | -1 | -1 |  0 |  0 ]    ← index 2 ka 0 iske BAAD ke left mein ghusa
right:  [  0 |  0 | -9 |  3 |  1 ]    ← index 2 ka 0 iske PEHLE ke right mein ghusa
ans:    [  0 |  0 |  9 |  0 |  0 ]
```

Zero sirf **apne index** ke `left`/`right` mein nahi hota, isliye `ans[2] = -1 × -9 = 9` (baaki sabka product). Baaki har index ke kisi na kisi side mein 0 hai → 0. Division wala approach yahin toot-ta, ye nahi.

### 5.5 `main(String[] args)`

| nums | Output | Kyun |
|---|---|---|
| `[1, 2, 3, 4]` | `[24, 12, 8, 6]` | normal |
| `[-1, 1, 0, -3, 3]` | `[0, 0, 9, 0, 0]` | ek zero: sirf zero wale index pe non-zero |
| `[0, 0, 2]` | `[0, 0, 0]` | do zero: har index ke side mein kam se kam ek 0 |
| `[2, 3]` | `[3, 2]` | sabse chhota valid input |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/ProductOfArrayExceptSelf.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Empty array → `ArrayIndexOutOfBoundsException`** (`left[0] = 1` pe, kyunki `left` ka size 0 hai). LeetCode `n >= 2` guarantee karta hai, isliye wahan chalta hai.
2. **`left[0]` / `right[n-1]` ko 1 hi rakho**, 0 nahi. 0 rakha to poora array 0.
3. **`nums[i-1]` / `nums[i+1]`**, `nums[i]` nahi. Galti se `nums[i]` liya to self shaamil ho jaayega.
4. **`right` loop ulta chalna chahiye** (`i--`). Seedha chalaya to `right[i+1]` abhi bhara hi nahi hoga.
5. **Overflow**: product `int` mein fit hona chahiye. LeetCode guarantee karta hai ki answer 32-bit mein aata hai. Bade numbers pe `long` sochna.
6. **Extra space O(n)**: do arrays `left` + `right`. Interview mein follow-up aata hai "O(1) extra space mein karo" (section 7).

---

## 7. Complexity summary

| Approach | Time | Extra space | Note |
|---|---|---|---|
| Brute force | O(n²) | O(1) | slow |
| Total / nums[i] | O(n) | O(1) | division allowed nahi, zero pe toot-ta |
| **`left[]` + `right[]` (mera code)** | **O(n)** | **O(n)** | samajhne mein sabse saaf |
| `left` seedha `ans` mein + `suffix` variable | O(n) | O(1) | interview follow-up / best |

O(1) version ka idea (output array ko extra space nahi gina jaata):

```
ans[i] = left product   (pehla loop, ans mein hi bharo)
suffix = 1
i = n-1 → 0:
    ans[i] *= suffix     // left × right
    suffix *= nums[i]    // update BAAD mein (self shaamil na ho)
```

`right[]` array ki jagah ek running `suffix` variable, kyunki har `right[i]` sirf ek baar, usi waqt chahiye.

---

## 8. Quick revision ✅

- [ ] "Sab except self" = **left product × right product**.
- [ ] `left[i]` = `0..i-1` ka product; `right[i]` = `i+1..n-1` ka product.
- [ ] `left[0] = 1`, `right[n-1] = 1` (kuch nahi ka product = 1, 0 nahi).
- [ ] `left[i] = left[i-1] * nums[i-1]` (aage chalo); `right[i] = right[i+1] * nums[i+1]` (peeche chalo).
- [ ] `nums[i-1]` / `nums[i+1]`, kabhi `nums[i]` nahi.
- [ ] Zero safe hai, kyunki division nahi.
- [ ] Time O(n), Space O(n). Follow-up: `ans` + `suffix` variable → O(1).
