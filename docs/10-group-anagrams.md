# 10 · Group Anagrams: sorted key + HashMap (meri implementation)

> Code: [`GroupAnagram.java`](../src/main/java/com/practice/array/GroupAnagram.java)
> Related: [08-valid-anagram.md](08-valid-anagram.md) (do strings anagram hain kya), [09-two-sum.md](09-two-sum.md) (HashMap se lookup)

---

## 1. Ek line mein

Strings ki list ko groups mein baanto, jahan har group ke saare strings ek doosre ke anagram hon. Trick: har string ko ek **key** do jo uske saare anagrams ke liye **same** ho (sorted letters), aur HashMap mein key ke hisaab se jama karo.

---

## 2. Soch kaise banti hai (thought process) ⭐

### Step 1: Pichhle problem se jodo
Valid Anagram mein do strings compare karna seekha. To seedha socha: har string ko har doosri string se compare karo.
→ O(n² · k) ❌. n = strings ki ginti, k = string ki length. Bahut slow.

### Step 2: Compare mat karo, label lagao
Har string pe ek **label (key)** chipkao, aisa ki:
- anagrams ka label **same** ho
- non-anagrams ka label **alag** ho

Phir same label wale ek group mein. Pair-wise compare ki zaroorat hi nahi.

### Step 3: Label se group kaise banayein? → HashMap
`HashMap<key, List<String>>`: key aayi, us key ki list mein string daal do. End mein `map.values()` hi answer hai.

### Step 4: Key kya ho?
Anagrams mein letters same hote hain, sirf order alag. **Order hatao** → sort karo:

```
"eat" → "aet"
"tea" → "aet"
"ate" → "aet"     ← teeno ki key same
```

Alternative: letter count (`int[26]` → `"1#0#0#0#1#..."`), O(k) per string. Section 7 dekho.

### Step 5: Order ki fikar?
Problem kisi bhi order mein groups accept karta hai → HashMap ka random order chalta hai.

---

## 3. Picture se samjho

Input: `["eat", "tea", "tan", "ate", "nat", "bat"]`

```
 str          sort         key
"eat"  ──►  a e t  ──►  "aet" ─┐
"tea"  ──►  a e t  ──►  "aet" ─┤
"ate"  ──►  a e t  ──►  "aet" ─┘──► group 1
"tan"  ──►  a n t  ──►  "ant" ─┐
"nat"  ──►  a n t  ──►  "ant" ─┘──► group 2
"bat"  ──►  a b t  ──►  "abt" ────► group 3
```

Map ka final haal (adjacency list jaisa hi dikhta hai: key → list):

```
 key          List<String>
┌───────┐     ┌─────┐   ┌─────┐   ┌─────┐
│ "aet" │ ──► │ eat │ ─►│ tea │ ─►│ ate │ ─► ✗
└───────┘     └─────┘   └─────┘   └─────┘
┌───────┐     ┌─────┐   ┌─────┐
│ "ant" │ ──► │ tan │ ─►│ nat │ ─► ✗
└───────┘     └─────┘   └─────┘
┌───────┐     ┌─────┐
│ "abt" │ ──► │ bat │ ─► ✗
└───────┘     └─────┘
```

Dhyan do:
- List mein **original** string jaati hai (`"tea"`), key (`"aet"`) nahi.
- Ye structure [03-adjacency-list.md](03-adjacency-list.md) wale `Map<key, List>` jaisa hi hai.

---

## 4. Algo

```
1. map = HashMap<String, List<String>>
2. Har str ke liye:
       chars = str.toCharArray()
       sort(chars)
       key = new String(chars)
       key nahi hai → map[key] = new list
       map[key].add(str)
3. return new ArrayList<>(map.values())
```

---

## 5. Code, step by step

### 5.1 `groupAnagrams(String[] strs)`: O(n · k log k)

```java
Map<String, List<String>> map = new HashMap<>();
for(String str : strs){
    char[] chars = str.toCharArray();
    Arrays.sort(chars);
    String key = new String(chars);
    map.putIfAbsent(key, new ArrayList<>());
   List<String> temp = map.get(key);
   temp.add(str);
   map.put(key, temp);
}
return new ArrayList<>(map.values());
```

Har string (n) ko sort kiya (k log k) → O(n · k log k). Map ke operations average O(1) (par String key ka hash O(k) hai, jo sort se chhota hai).

#### ⭐ `new String(chars)` kyun, `chars.toString()` kyun nahi?

```java
char[] chars = {'a', 'e', 't'};

chars.toString()    // ❌ "[C@1b6d3586" → memory address, har array ka alag
new String(chars)   // ✅ "aet"
String.valueOf(chars) // ✅ "aet" (ye bhi chalta hai)
```

`toString()` se har string ki key alag ban jaati, koi group nahi banta.

#### ⭐ `char[]` ko hi key kyun nahi bana diya?

Arrays ka `equals()` / `hashCode()` **content nahi, reference** dekhta hai. Do `{'a','e','t'}` arrays HashMap mein alag keys hongi. Isliye `String` mein badalna zaroori hai (String content se compare hota hai).

#### ⭐ `putIfAbsent` + `get` + `put` ko chhota kaise karein?

Tera code sahi hai, bas thoda lamba:

```java
// Tera tareeka (sahi)
map.putIfAbsent(key, new ArrayList<>());
List<String> temp = map.get(key);
temp.add(str);
map.put(key, temp);     // ← zaroorat nahi (neeche dekho)

// Ek line mein (same kaam)
map.computeIfAbsent(key, k -> new ArrayList<>()).add(str);
```

`map.put(key, temp)` ki zaroorat kyun nahi: `temp` wahi **same list object** hai jo map ke andar hai (reference). `temp.add(str)` seedha map wali list badal deta hai.

```
map: "aet" ──► [eat]
                 ▲
temp ────────────┘      temp.add("tea") → map wali list hi badli: [eat, tea]
```

#### Dry run: `["eat","tea","tan","ate","nat","bat"]`

| str | sorted key | Key pehle thi? | map ke baad |
|---|---|---|---|
| eat | aet | ❌ | {aet:[eat]} |
| tea | aet | ✅ | {aet:[eat, tea]} |
| tan | ant | ❌ | {aet:[eat, tea], ant:[tan]} |
| ate | aet | ✅ | {aet:[eat, tea, ate], ant:[tan]} |
| nat | ant | ✅ | {aet:[...], ant:[tan, nat]} |
| bat | abt | ❌ | {aet:[...], ant:[...], abt:[bat]} |

Result: `[[eat, tea, ate], [tan, nat], [bat]]` (order kuch bhi ho sakta hai).

### 5.2 `main(String[] args)`

| Input | Output (ek possible order) | Kyun |
|---|---|---|
| `["eat","tea","tan","ate","nat","bat"]` | `[[eat, tea, ate], [bat], [tan, nat]]` | 3 groups |
| `[""]` | `[[]]` | ek group jismein empty string `""` (print mein khaali dikhta hai) |
| `["a"]` | `[[a]]` | akela string, apna group |
| `["abc","def"]` | `[[abc], [def]]` | koi anagram nahi, sab alag group |

Run (Java 25 chahiye, `IO.println` ki wajah se):

```
java src/main/java/com/practice/array/GroupAnagram.java
```

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **`putIfAbsent(key, new ArrayList<>())` har baar nayi list banata hai**, chahe key pehle se ho. Woh list phir bekaar phenk di jaati hai (extra garbage). `computeIfAbsent` sirf zaroorat pe list banata hai.
2. **`map.put(key, temp)` redundant hai**: list reference se badal chuki hai. Galat nahi, bas faltu line.
3. **Output order fixed nahi**: `HashMap` order guarantee nahi karta. Test likhte waqt exact list compare mat karna; groups ko sort karke ya set ki tarah compare karo.
4. **`strs` null → `NullPointerException`**; koi element null ho to `str.toCharArray()` pe NPE.
5. **Case-sensitive**: `"Eat"` aur `"tea"` alag groups mein jaayenge (`'E'` aur `'e'` alag chars). Ignore karna ho to pehle `toLowerCase()`.
6. **Valid Anagram wala `- 'a'` crash yahan nahi**: sort kisi bhi character pe chalta hai. Par count-key approach (`int[26]`) use karo to woh crash wapas aa jaayega.

---

## 7. Complexity summary

| Approach | Time | Space | Kab lo |
|---|---|---|---|
| Har pair compare (Valid Anagram se) | O(n² · k) | O(n · k) | kabhi nahi |
| **Sorted string key (mera code)** | **O(n · k log k)** | **O(n · k)** | default, simple, koi bhi character |
| Count key (`int[26]` → `"1#0#...#1"`) | O(n · k) | O(n · k) | strings lambi hon aur sirf `a-z` ho |

Space O(n · k) kyun: saare strings map ki lists mein store hote hain, plus har group ki ek key.

Count key mein `#` separator kyun: bina separator ke count `1, 11` aur `11, 1` dono `"111"` ban jaate. `"1#11"` aur `"11#1"` alag rehte hain.

---

## 8. Quick revision ✅

- [ ] Pair-wise compare nahi, har string ko **key** do: anagrams ki key same.
- [ ] Key = sorted letters: `Arrays.sort(chars)` → `new String(chars)`.
- [ ] `chars.toString()` ❌ (address deta hai), `char[]` as key ❌ (reference compare).
- [ ] `Map<String, List<String>>`, end mein `new ArrayList<>(map.values())`.
- [ ] `computeIfAbsent(key, k -> new ArrayList<>()).add(str)` = putIfAbsent + get + add ek line mein.
- [ ] List reference hai, `add` ke baad dobara `put` ki zaroorat nahi.
- [ ] Time O(n · k log k); count key se O(n · k).
