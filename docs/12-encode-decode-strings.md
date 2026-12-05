# 12 · Encode and Decode Strings: Length prefix se (meri implementation)

> Code: [`EncodeDecodeStrings.java`](../src/main/java/com/practice/array/EncodeDecodeStrings.java)
> Related: [10-group-anagrams.md](10-group-anagrams.md) (wahan bhi `char[]`/`String` conversion ka khel tha)

---

## 1. Ek line mein

List of strings ko **ek string** mein badlo (encode) aur wapas **bilkul same list** banao (decode). Trick: har string ke aage uski **length + `#`** likho; decode karte waqt pehle length padho, phir **utne hi chars** utha lo. Content kabhi parse nahi hota, isliye koi bhi character safe hai.

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Asli dikkat samjho
Strings ko jodna aasaan hai. Mushkil hai **wapas todna**: receiver ko kaise pata chale ek string kahan khatam hui aur agli kahan shuru?

### Step 2: Pehla idea: separator (`,`)
```
["a", "b"]  → "a,b"   → split(",") → ["a", "b"]  ✅
["a,b"]     → "a,b"   → split(",") → ["a", "b"]  ❌  (ek string thi, do ban gayi)
```
String mein **koi bhi character** ho sakta hai, to koi bhi separator safe nahi. Kuch bhi chuno, kisi string mein woh aa sakta hai.

### Step 3: Escaping?
`,` ko `\,` likho, `\` ko `\\`. Kaam karta hai, par decode mein har char check karna padta hai, edge cases (`\\,`) bahut. Interview mein galti ka chance zyada.

### Step 4: Separator ki jagah **length** bhejo ⭐
Agar receiver ko pehle se pata ho ki agli string **kitni lambi** hai, to use content dekhne ki zaroorat hi nahi: bas utne chars utha lo.
```
"lint" → "4lint"
```

### Step 5: Par length kahan khatam hui?
`"12abc"`: length `1` hai (string `"2"`) ya `12`? Length kitne digit ki hai, pata nahi.
→ Length ke baad ek **marker** lagao: `"12#abc..."`. Length mein sirf digits hote hain, kabhi `#` nahi, to **pehla `#` hamesha length ka end** hai.

### Step 6: Aur agar string ke andar `#` ho?
Koi farak nahi. `#` ke baad hum content **padhte nahi**, seedha `length` chars kaat lete hain. String ke andar ka `#` us kaate hue hisse ka hissa ban jaata hai.

(Alternative: fixed-width length, jaise 4 digit `"0004lint"`. Phir marker ki zaroorat nahi, par max length 9999 tak limited.)

---

## 3. Picture se samjho

**Encode:** `["lint", "code", "love", "you"]`

```
  "lint"      "code"      "love"      "you"
    │           │           │           │
    ▼           ▼           ▼           ▼
┌─┬─┬────┐  ┌─┬─┬────┐  ┌─┬─┬────┐  ┌─┬─┬───┐
│4│#│lint│  │4│#│code│  │4│#│love│  │3│#│you│
└─┴─┴────┘  └─┴─┴────┘  └─┴─┴────┘  └─┴─┴───┘
 len  data

encoded = "4#lint4#code4#love3#you"
```

**Decode (tricky case):** `["a#b", "12#", "#"]` → `"3#a#b3#12#1##"`

```
index:   0  1  2  3  4  5  6  7  8  9 10 11 12
char:    3  #  a  #  b  3  #  1  2  #  1  #  #
         └┬┘└──┬──┘     └┬┘└──┬───┘  └┬┘└┬┘
         len  "a#b"     len  "12#"   len "#"
          3              3            1
```

Dhyan do:
- Data ke andar wale `#` (index 3, 9, 12) ko kabhi "dekha" hi nahi gaya. Woh length ke hisaab se kaate gaye hisse mein aa gaye.
- Har block ka pehla `#` hamesha **length ke turant baad** wala hai.

---

## 4. Algo

```
encode(strs):
    sb = StringBuilder
    har s ke liye: sb += s.length() + "#" + s
    return sb

decode(encoded):
    i = 0
    jab tak i < encoded.length():
        hash   = i se aage pehla '#'
        length = encoded[i .. hash)  ko int mein badlo
        start  = hash + 1
        result.add( encoded[start .. start + length) )
        i      = start + length          // agla block yahan se
    return result
```

---

## 5. Code, step by step

### 5.1 `encode(List<String> strs)`: O(total chars)

```java
StringBuilder sb = new StringBuilder();
for (String s : strs) {
    sb.append(s.length()).append('#').append(s);
}
return sb.toString();
```

Har string ke liye `"len#"` + string. Har char ek baar copy hota hai → O(total chars).

#### ⭐ `StringBuilder` kyun, `+=` kyun nahi?

`String` immutable hai. Loop mein `result += ...` har baar **nayi string** banata hai aur purana sab copy karta hai → O(n²). `StringBuilder` ek hi buffer mein append karta hai → O(n).

### 5.2 `decode(String encoded)`: O(total chars)

```java
List<String> result = new ArrayList<>();
int i = 0;
while (i < encoded.length()) {
    int hash = encoded.indexOf('#', i);           // length ke baad wala '#'
    int length = Integer.parseInt(encoded.substring(i, hash));
    int start = hash + 1;
    result.add(encoded.substring(start, start + length));
    i = start + length;                           // agli string ki length yahan se shuru
}
return result;
```

`i` hamesha kisi block ki **shuruaat** (length ka pehla digit) pe hota hai.

#### ⭐ `substring(begin, end)`: end **exclusive** hai

`substring(begin, end)` index `begin` se `end - 1` tak deta hai. `end` wala char **shaamil nahi**. Isliye:

```
encoded = "3#a#b..."
           0 1 2 3 4

substring(0, 1)  → "3"      (index 0 tak, '#' wala index 1 shaamil nahi) ✅ length
substring(2, 5)  → "a#b"    (index 2, 3, 4) → exactly length = 3 chars   ✅ data
```

- Length ke liye: `substring(i, hash)` → `#` se **pehle** tak. `#` khud nahi aata.
- Data ke liye: `substring(start, start + length)` → exactly `length` chars, kyunki `end - begin = length`.
- `end` exclusive hai, isliye `start + length` hi agle block ki shuruaat bhi hai → `i = start + length`.

#### ⭐ `indexOf('#', i)` mein `i` kyun?

`indexOf('#', i)` index `i` se aage pehla `#` dhoondhta hai.

```
❌ encoded.indexOf('#')     → hamesha poori string ka pehla '#' (index 1), har baar same → galat / infinite loop
✅ encoded.indexOf('#', i)  → current block ka '#'
```

Aur `i` se aage pehla `#` hamesha length wala hi hoga, kyunki `i` length ke digit pe hai, aur digits mein `#` nahi hota.

#### Dry run: `"3#a#b3#12#1##"`

| i | hash = indexOf('#', i) | substring(i, hash) → length | start | substring(start, start+length) | naya i |
|---|---|---|---|---|---|
| 0 | 1 | "3" → 3 | 2 | (2, 5) → `"a#b"` | 5 |
| 5 | 6 | "3" → 3 | 7 | (7, 10) → `"12#"` | 10 |
| 10 | 11 | "1" → 1 | 12 | (12, 13) → `"#"` | 13 |
| 13 | – | – | – | 13 == length → loop khatam | – |

Result: `["a#b", "12#", "#"]` ✅

#### Empty string ka case: `["", "", "x"]` → `"0#0#1#x"`

| i | hash | length | start | data | naya i |
|---|---|---|---|---|---|
| 0 | 1 | 0 | 2 | (2, 2) → `""` | 2 |
| 2 | 3 | 0 | 4 | (4, 4) → `""` | 4 |
| 4 | 5 | 1 | 6 | (6, 7) → `"x"` | 7 |

`substring(k, k)` = `""`. Length 0 bhi sahi chalta hai.

### 5.3 `main(String[] args)`

Har test pe `decode(encode(list))` karke original se compare karta hai.

| Input | Encoded | Kyun test kiya |
|---|---|---|
| `[lint, code, love, you]` | `4#lint4#code4#love3#you` | normal |
| `[we, say, :, yes]` | `2#we3#say1#:3#yes` | special char |
| `[a#b, 12#, #]` | `3#a#b3#12#1##` | `#` aur digits data mein |
| `[, , x]` | `0#0#1#x` | empty strings |
| `[hello world, this is long]` | `25#hello world, this is long` | 2-digit length, space, comma |
| `[]` | `""` | empty list → loop chala hi nahi |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/EncodeDecodeStrings.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **List mein `null` string → `NullPointerException`** (`s.length()` pe). Aur `null` vs `""` ka farak encode hi nahi hota. Chahiye ho to `-1#` jaisa special marker sochna padega.
2. **`#` length ke baad zaroori hai**: bina iske `"12abc"` ambiguous hai (length 1 ya 12?).
3. **`substring` ka end exclusive**: `substring(start, start + length - 1)` likha to har string ka last char kat jaayega.
4. **Galat / corrupt input**: `encoded` mein `#` na mile to `indexOf` = `-1` → `substring` pe `StringIndexOutOfBoundsException`. Length galat ho to bhi crash. Code maan ke chalta hai ki input `encode` se hi aaya hai.
5. **Length = Java `char` count (UTF-16)**: dono machine Java hain to theek. Agar receiver doosri language mein bytes ya code points ginta ho, to emoji (jaise `😀` = 2 `char`) pe length mismatch ho sakti hai.
6. **Separator approach ka trap**: `String.join(",")` + `split(",")` interview mein turant fail hota hai jaise hi string mein `,` ho. Yahi is problem ka asli sawaal hai.

---

## 7. Complexity summary

| Approach | Encode | Decode | Safe? | Note |
|---|---|---|---|---|
| Separator (`,`) | O(n) | O(n) | ❌ | data mein `,` aaya to toot jaata hai |
| Escaping (`\,`, `\\`) | O(n) | O(n) | ✅ | sahi, par edge cases tricky |
| Fixed-width length (`0004lint`) | O(n) | O(n) | ✅ | max length limited (4 digit → 9999) |
| **Length + `#` (mera code)** | **O(n)** | **O(n)** | ✅ | simple, koi limit nahi |

n = saari strings ke total chars. Space O(n): encoded string / result list.

---

## 8. Quick revision ✅

- [ ] Separator safe nahi, kyunki data mein koi bhi char ho sakta hai.
- [ ] Har string ke aage `length#`; decode mein length padho, phir **utne hi chars** kaato.
- [ ] Pehla `#` (i ke baad) hamesha length ka end: digits mein `#` nahi hota.
- [ ] Data ke andar ka `#` kabhi parse nahi hota, isliye safe.
- [ ] `substring(begin, end)`: end exclusive → `substring(start, start + length)` = exactly `length` chars.
- [ ] `indexOf('#', i)`: `i` se aage dhoondo, poori string mein nahi.
- [ ] Encode mein `StringBuilder` (O(n)), `+=` nahi (O(n²)).
- [ ] Time O(n), Space O(n).
