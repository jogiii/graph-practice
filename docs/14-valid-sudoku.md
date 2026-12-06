# 14 · Valid Sudoku: rows / cols / boxes tracker (meri implementation)

> Code: [`ValidSudoku.java`](../src/main/java/com/practice/array/ValidSudoku.java)
> Related: [07-contains-duplicate.md](07-contains-duplicate.md) (same "pehle dekha hai kya?" idea, bas 27 alag groups mein), [08-valid-anagram.md](08-valid-anagram.md) (`ch - 'a'` jaisa `ch - '1'` index trick)

---

## 1. Ek line mein

9×9 board (kuch cells khaali `'.'`) **valid** hai agar bhare hue digits mein koi bhi digit **kisi row, kisi column, ya kisi 3×3 box** mein do baar na aaye. Board solve karna **nahi** hai, sirf duplicate check karna hai.

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Problem ko pehchano
Rules = "row mein duplicate nahi", "column mein duplicate nahi", "box mein duplicate nahi".
Ye teeno **Contains Duplicate** hi hain, bas 9 + 9 + 9 = **27 groups** pe.

Dhyan do: board solvable hai ya nahi, ye **nahi** poocha. Sirf jo digits bhare hain unke duplicates.

### Step 2: Seedha tareeka: teen alag pass
- 9 rows, har row ke liye ek naya `HashSet`.
- 9 columns, same.
- 9 boxes, same.
→ 3 × 81 cells. Kaam karta hai, par box ke cells nikaalne ke liye alag nested loops likhne padte hain (galti ka chance).

### Step 3: Ek hi pass mein teeno?
Har cell `(r, c)` teen groups ka hissa hai: row `r`, column `c`, aur ek box. Agar hum har group ka alag "seen" rakhein, to cell pe aate hi teeno check + mark kar sakte hain. **Ek hi double loop.**

### Step 4: Cell kaunse box mein hai? ⭐
Boxes ko 0 se 8 number do (left → right, upar → neeche):

```
box row = r / 3     (0, 1, 2)
box col = c / 3     (0, 1, 2)
box     = (r / 3) * 3 + c / 3
```

(2D ko 1D mein badalna: jaise matrix ka `row * width + col`.)

### Step 5: HashSet ki jagah boolean array
Digits sirf `'1'..'9'` hain → `ch - '1'` = `0..8` seedha index. (Valid Anagram ka `ch - 'a'` trick.)
`boolean[9][9]`: `rows[r][d] = true` matlab "row r mein digit d+1 aa chuka hai". Hashing nahi, boxing nahi, fast.

### Step 6: Board size fixed hai
9×9 hamesha → kaam hamesha 81 cells → **O(1)** time aur space. (General n×n pe O(n²).)

---

## 3. Picture se samjho

### Board aur boxes ka numbering

```
        c: 0 1 2   3 4 5   6 7 8
           ┌───────┬───────┬───────┐
   r: 0    │       │       │       │
      1    │ box 0 │ box 1 │ box 2 │
      2    │       │       │       │
           ├───────┼───────┼───────┤
      3    │       │       │       │
      4    │ box 3 │ box 4 │ box 5 │
      5    │       │       │       │
           ├───────┼───────┼───────┤
      6    │       │       │       │
      7    │ box 6 │ box 7 │ box 8 │
      8    │       │       │       │
           └───────┴───────┴───────┘
```

### Ek cell, teen group

Cell `(4, 7)`:

```
 row 4        → rows[4]
 col 7        → cols[7]
 box = (4/3)*3 + 7/3 = 1*3 + 2 = 5   → boxes[5]
```

### Tracker ka shape

```
rows[r][d]:   d →  0   1   2   3   4   5   6   7   8
                 '1' '2' '3' '4' '5' '6' '7' '8' '9'
         r=0  [  F   F   T   F   T   F   T   F   F ]   ← row 0 mein 3, 5, 7 aa chuke
         r=1  [ ...                                 ]
         ...
```

`cols` aur `boxes` ka bhi bilkul yahi shape hai, bas pehla index column / box number hai.

Dhyan do:
- Har cell sirf **3 khane** check karta hai aur **3 khane** mark karta hai.
- `'.'` ko poori tarah ignore karte hain.

---

## 4. Algo

```
1. rows, cols, boxes = boolean[9][9] (sab false)
2. r = 0..8, c = 0..8:
       ch = board[r][c]
       ch == '.' → skip
       d = ch - '1'                 // 0..8
       b = (r / 3) * 3 + c / 3      // 0..8
       rows[r][d] ya cols[c][d] ya boxes[b][d] true → return false
       rows[r][d] = cols[c][d] = boxes[b][d] = true
3. return true
```

---

## 5. Code, step by step

### 5.1 Trackers: O(1)

```java
boolean[][] rows = new boolean[9][9];
boolean[][] cols = new boolean[9][9];
boolean[][] boxes = new boolean[9][9];
```

| Tracker | Pehla index | Doosra index | `true` matlab |
|---|---|---|---|
| `rows` | row `r` (0..8) | digit `d` (0..8) | row r mein digit d+1 aa chuka |
| `cols` | column `c` | digit `d` | column c mein digit d+1 aa chuka |
| `boxes` | box `b` | digit `d` | box b mein digit d+1 aa chuka |

Java `boolean` arrays default `false` hote hain, alag se init ki zaroorat nahi.

### 5.2 Har cell: O(81)

```java
for (int r = 0; r < 9; r++) {
    for (int c = 0; c < 9; c++) {
        char ch = board[r][c];
        if (ch == '.') {
            continue;
        }
        int d = ch - '1';                 // '1' -> 0, '9' -> 8
        int b = (r / 3) * 3 + c / 3;      // kaunsa 3x3 box

        if (rows[r][d] || cols[c][d] || boxes[b][d]) {
            return false;
        }
        rows[r][d] = true;
        cols[c][d] = true;
        boxes[b][d] = true;
    }
}
return true;
```

#### ⭐ `ch - '1'` kyun, `ch - '0'` kyun nahi?

```
'1' - '0' = 1   ...   '9' - '0' = 9   → index 1..9 → array size 10 chahiye, index 0 bekaar
'1' - '1' = 0   ...   '9' - '1' = 8   → index 0..8 → array size 9, exact fit ✅
```

`ch - '0'` bhi chalega agar arrays `[9][10]` banao. Bas `[9][9]` ke saath `ch - '0'` likha to `'9'` pe `ArrayIndexOutOfBoundsException`.

#### ⭐ Box formula `(r / 3) * 3 + c / 3` kaise kaam karta hai?

Integer division `/ 3` batata hai cell kaunse **band** mein hai:

```
r or c:   0 1 2 | 3 4 5 | 6 7 8
   / 3:   0 0 0 | 1 1 1 | 2 2 2
```

Ab boxes ka ek **3×3 grid** hai (box row × box col). Use 0..8 mein flatten karo: `boxRow * 3 + boxCol`.

| (r, c) | r / 3 | c / 3 | b = (r/3)*3 + c/3 |
|---|---|---|---|
| (0, 0) | 0 | 0 | 0 |
| (1, 5) | 0 | 1 | 1 |
| (2, 8) | 0 | 2 | 2 |
| (4, 4) | 1 | 1 | 4 |
| (4, 7) | 1 | 2 | 5 |
| (8, 0) | 2 | 0 | 6 |
| (8, 8) | 2 | 2 | 8 |

```
❌ r / 3 + c / 3         → (0,1)-box aur (1,0)-box dono = 1, alag boxes same ban gaye
❌ (r * 3 + c) / 3       → ye to sirf r aur c ka mix hai, box nahi
✅ (r / 3) * 3 + c / 3   → har box ka unique number 0..8
```

#### ⭐ Pehle check, phir mark. Kyun?
Ulta kiya (pehle mark, phir check) to har digit **khud se** duplicate dikhega, aur har non-empty board `false` dega. (Two Sum ka same "check before put" point.)

#### Dry run: `colDuplicate` (top-left `'5'` → `'8'`)

Board ke pehle 3 rows (box 0 = columns 0..2 highlighted):

```
        c: 0   1   2
   r: 0 [ 8 | 3 | . ] 7 ...
      1 [ 6 | . | . ] 1 9 5 ...
      2 [ . | 9 | 8 ] ...  ← 8 dobara, box 0 mein
```

| (r, c) | ch | d | b | rows[r][d] | cols[c][d] | boxes[b][d] | Action |
|---|---|---|---|---|---|---|---|
| (0, 0) | 8 | 7 | 0 | F | F | F | mark |
| (0, 1) | 3 | 2 | 0 | F | F | F | mark |
| (0, 4) | 7 | 6 | 1 | F | F | F | mark |
| (1, 0) | 6 | 5 | 0 | F | F | F | mark |
| ... | | | | | | | |
| (2, 1) | 9 | 8 | 0 | F | F | F | mark |
| (2, 2) | 8 | 7 | 0 | F | F | **T** | **return false** |

Column 0 mein bhi do `8` hain (row 0 aur row 3), par box 0 wala duplicate **pehle** pakda gaya. Kaunsa rule pehle tootega, ye scan order pe depend karta hai. Answer `false` hi aata hai.

### 5.3 `main(String[] args)`

| Board | Kya badla | Output | Kaunsa rule toota |
|---|---|---|---|
| `valid` | – (LeetCode example 1) | `true` | – |
| `colDuplicate` | `(0,0)` `'5'` → `'8'` | `false` | box 0 (aur col 0) |
| `rowDuplicate` | `(0,6)` = `'5'` | `false` | row 0 (sirf row; col 6 aur box 2 mein 5 nahi) |
| `boxDuplicate` | `(0,2)` = `'9'` | `false` | box 0 (sirf box; `(2,1)` pe bhi 9, row/col alag) |
| `empty` | sab `'.'` | `true` | – |

`copy()` helper har test ke liye board ki alag copy banata hai (`clone()` har row ka), taaki ek test doosre ka board na bigaade.

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/ValidSudoku.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Valid ≠ solvable**: ye sirf bhare hue digits ke duplicates check karta hai. Koi board valid ho kar bhi unsolvable ho sakta hai. Problem yahi maangta hai.
2. **Box formula**: `(r / 3) * 3 + c / 3`. `r / 3 + c / 3` ya `r * 3 + c / 3` jaise galat formule alag boxes ko mila dete hain ya index 8 se bahar jaate hain.
3. **`ch - '1'` sirf `'1'..'9'` ke liye**: `'0'` ya koi aur character aaya to `d = -1` ya `> 8` → `ArrayIndexOutOfBoundsException`. Code maan ke chalta hai ki input mein sirf `'1'..'9'` aur `'.'` hain (LeetCode guarantee).
4. **Board 9×9 maana hai**: chhota/bada board (ya null row) → exception. Size hardcoded `9` hai.
5. **Pehle check, phir mark**: ulta kiya to har board `false`.
6. **`board` ko modify nahi karta**: sirf padhta hai. `main` mein `copy()` isliye hai kyunki tests board badalte hain.

---

## 7. Complexity summary

| Approach | Time | Space | Note |
|---|---|---|---|
| 3 alag pass (rows, cols, boxes), har group ka naya HashSet | O(81) | O(9) at a time | box loops likhne mein galti ka chance |
| 1 pass, `HashSet<String>` (`"5 in row 0"`, `"5 in col 3"`, `"5 in box 1"`) | O(81) | O(81 · 3) strings | short code, par string banana slow |
| **1 pass, 3 × `boolean[9][9]` (mera code)** | **O(81) = O(1)** | **O(243) = O(1)** | fastest, koi hashing nahi |
| Bitmask (`int[9]` har group ka, bit d = digit) | O(1) | O(27 ints) | aur compact, follow-up |

Board size fixed (9×9), isliye sab technically O(1). General `n×n` sudoku pe: time O(n²), space O(n²).

---

## 8. Quick revision ✅

- [ ] Valid = bhare hue digits mein row / col / box ka koi duplicate nahi. Solve nahi karna.
- [ ] Ye 27 groups pe **Contains Duplicate** hai.
- [ ] Ek pass: har cell pe teeno tracker check, phir mark.
- [ ] `d = ch - '1'` → 0..8; `'.'` skip.
- [ ] Box: `b = (r / 3) * 3 + c / 3`.
- [ ] Pehle check, phir mark.
- [ ] Time / Space O(1) (fixed 81 cells).
