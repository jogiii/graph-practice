# 17 · Immutable Class: banao aur todo (meri implementation)

> Code: [`com/practice/immutable/`](../src/main/java/com/practice/immutable/)
> Demo: [`ImmutabilityDemo.java`](../src/main/java/com/practice/immutable/ImmutabilityDemo.java) · Test: [`ImmutabilityTest.java`](../src/test/java/com/practice/immutable/ImmutabilityTest.java)
> Related: [16-solid-principles.md](16-solid-principles.md)

---

## 1. Ek line mein

**Immutable** object = ek baar ban gaya to uski state **kabhi nahi badalti**. `String`, `Integer`, `LocalDate` sab immutable hain. "Badalna" ho to **naya object** banta hai.

Kyun chahiye? Thread-safe (lock nahi chahiye), `HashMap` key ke liye safe, aur koi aur code chupke se tumhara data nahi badal sakta.

---

## 2. Picture se samjho: `final` ≠ immutable ⭐

```java
private final List<String> skills;
```

`final` sirf **reference** (arrow) ko lock karta hai, **object** (list) ko nahi.

```
  BrokenEmployee                       ArrayList
 ┌──────────────┐  final arrow      ┌────────┬────────┐
 │ skills  ─────┼──────────────────►│ "Java" │ ...    │  ← ye abhi bhi .add() ho sakta hai
 └──────────────┘  (badal nahi      └────────┴────────┘
                    sakta)
```

`skills = new ArrayList<>()` ❌ compile error. `skills.add("x")` ✅ chal jaata hai. Isliye sirf `private final` likhna kaafi nahi hai.

---

## 3. Immutable class ke 5 rules

| # | Rule | Code mein | Na karo to kya tootega |
|---|---|---|---|
| 1 | Class `final` | `public final class ImmutableEmployee` | Subclass getter override karke value badal dega |
| 2 | Fields `private final` | `private final String name;` | Field directly ya baad mein reassign ho jaayega |
| 3 | Constructor mein **defensive copy IN** | `List.copyOf(skills)`, `new Date(d.getTime())` | Caller apna original object badal ke tumhara object badal dega |
| 4 | **No setters**, badlav = naya object | `withSkill(...)` naya object lautata hai | Seedha state badal jaayegi |
| 5 | Getter mein **defensive copy OUT** | `new Date(joiningDate.getTime())` | Caller getter se mila object badal dega |

`String`, `Integer`, `LocalDate` jaise immutable fields ki copy ki zarurat nahi. Copy sirf **mutable** fields ki (`List`, `Map`, `Date`, arrays).

---

## 4. ❌ `BrokenEmployee`: kaise toota (4 attacks)

```java
public class BrokenEmployee {                    // final nahi
    private final String name;
    private final List<String> skills;
    private final Date joiningDate;

    public BrokenEmployee(String name, List<String> skills, Date joiningDate) {
        this.skills = skills;                    // reference store kiya, copy nahi
        this.joiningDate = joiningDate;
    }
    public List<String> getSkills() { return skills; }       // andar ki list bahar
    public Date getJoiningDate()    { return joiningDate; }  // andar ki Date bahar
}
```

### Attack 1: Subclass

```java
static class SneakyEmployee extends BrokenEmployee {
    private String sneakyName;
    @Override public String getName() { return sneakyName; }
    void rename(String newName) { this.sneakyName = newName; }
}

BrokenEmployee asParent = sneaky;
sneaky.rename("Hacker");
asParent.getName();   // "Hacker"   ← jo code BrokenEmployee samajh ke chal raha tha, use dhokha
```

### Attack 2: Constructor input baad mein badlo

```
 Pehle:   skills ─┐
                  ├──► [ "Java" ]           ← caller aur employee SAME list share karte hain
 emp.skills ──────┘

 skills.add("Hacked");

 Baad mein: skills ─┐
                    ├──► [ "Java", "Hacked" ]   ← employee bhi badal gaya 💥
 emp.skills ────────┘
```

### Attack 3: Getter se mila object badlo

```java
broken.getSkills().add("Hacked-again");   // andar ki list mein add
broken.getJoiningDate().setTime(12345);   // andar ki Date badli
```

Getter ne andar ka **asli** object de diya, copy nahi.

### Attack 5: Reflection (neeche section 6)

**Demo output:**

```
1. Subclass        → name = Hacker
2. Input change    → BrokenEmployee{name=Amit, skills=[Java, Hacked], joiningDate=999}
3. Getter change   → BrokenEmployee{name=Amit, skills=[Java, Hacked, Hacked-again], joiningDate=12345}
5. Reflection      → BROKEN
```

---

## 5. ✅ `ImmutableEmployee`: sab attacks fail

```java
public final class ImmutableEmployee {
    private final String name;
    private final List<String> skills;
    private final Date joiningDate;

    public ImmutableEmployee(String name, List<String> skills, Date joiningDate) {
        this.name = Objects.requireNonNull(name);
        this.skills = List.copyOf(skills);                       // copy IN + unmodifiable
        this.joiningDate = new Date(joiningDate.getTime());      // copy IN
    }

    public List<String> getSkills() { return skills; }           // already unmodifiable
    public Date getJoiningDate() { return new Date(joiningDate.getTime()); }   // copy OUT

    public ImmutableEmployee withSkill(String skill) {
        List<String> newSkills = new ArrayList<>(skills);
        newSkills.add(skill);
        return new ImmutableEmployee(name, newSkills, joiningDate);
    }
}
```

**Attack 2 ab kyun fail hota hai:**

```
 skills ──────► [ "Java", "Hacked" ]        ← caller ki list (badli)

 emp.skills ──► [ "Java" ]                  ← constructor mein bani apni copy (safe)
```

#### ⭐ `List` ke liye getter mein copy kyun nahi, par `Date` ke liye kyun?

- `List.copyOf(...)` ek **unmodifiable** list banata hai. `getSkills().add(...)` → `UnsupportedOperationException`. Isliye wahi list bahar dena safe hai.
- `Date` ka koi unmodifiable version nahi hota. Isliye har baar **nayi** `Date` lautao.
- Better: `Date` ki jagah `LocalDate` use karo. Woh khud immutable hai, copy ki zarurat hi nahi.

#### ⭐ `withSkill`: badalna ho to naya object

```
 good    ──► ImmutableEmployee{ skills=[Java] }            ← same raha
 updated ──► ImmutableEmployee{ skills=[Java, Spring] }    ← naya object
```

Bilkul `String` jaisa: `s.toUpperCase()` naya `String` deta hai, `s` same rehta hai.

**Demo output:**

```
1. Subclass        → compile error: cannot inherit from final ImmutableEmployee
2. Input change    → ImmutableEmployee{name=Amit, skills=[Java], joiningDate=0}
3. Getter list     → UnsupportedOperationException
3. Getter Date     → ImmutableEmployee{name=Amit, skills=[Java], joiningDate=0}
4. withSkill       → old: [Java], new: [Java, Spring]
5. Reflection      → BROKEN   ← 😮
```

---

## 6. Reflection: sahi immutable class bhi toot jaati hai ⚠️

```java
Field field = target.getClass().getDeclaredField("name");
field.setAccessible(true);
field.set(target, "Reflected");
```

| Class | Reflection se `final` field badla? | Kyun |
|---|---|---|
| `BrokenEmployee` | ✅ Haan, BROKEN | Normal class |
| `ImmutableEmployee` | ✅ Haan, BROKEN | Normal class, `final` reflection ko nahi rokta |
| `EmployeeRecord` | ❌ Nahi, `IllegalAccessException` | JVM record ke `final` fields ko reflection se badalne nahi deta |

Matlab: Java mein immutability **normal code** se bachav hai, reflection se nahi. Interview mein ye bolna plus point hai. Naye JDKs (JEP 500, "final means final") normal classes ke liye bhi ise warning/error ki taraf le ja rahe hain.

---

## 7. ✅ Record: modern aur short tareeka

```java
public record EmployeeRecord(String name, List<String> skills, LocalDate joiningDate) {
    public EmployeeRecord {
        skills = List.copyOf(skills);
    }
}
```

Record khud deta hai: `final` class, `private final` fields, no setters, `equals`/`hashCode`/`toString`. Bas **mutable collection ki copy** tumhe likhni hai (compact constructor mein). `LocalDate` immutable hai, uski copy nahi chahiye.

| | Normal `final` class | `record` |
|---|---|---|
| Code | Lamba (getters, equals, hashCode) | 3-4 lines |
| Defensive copy | Khud (in + out) | Khud (compact constructor) |
| Reflection se safe | ❌ | ✅ |

---

## 8. ⚠️ Dhyan rakhne wali baatein

1. **`final` field ≠ immutable object.** `final List` mein `.add()` chalta hai (section 2).
2. **`Collections.unmodifiableList(list)` copy nahi hai**, sirf **view** hai. Original list badli to view bhi badlega. `List.copyOf` use karo.
3. **`List.copyOf` null allow nahi karta.** List mein `null` element ho to `NullPointerException`.
4. **Shallow copy.** `List<Address>` copy kiya, par `Address` khud mutable hai to uske andar badlav ho sakta hai. Andar ke objects bhi immutable hone chahiye.
5. **Record mein bhi copy bhoolna aam galti hai.** `record R(List<String> skills) {}` bina compact constructor ke **immutable nahi** hai.
6. **`this` constructor se bahar mat do** (jaise listener register karna). Doosra thread adha bana object dekh sakta hai.
7. Normal class ka `ImmutableEmployee` reflection se toot-ta hai. Ye bug nahi, Java ki limitation hai (section 6).

---

## 9. Quick revision ✅

- [ ] 5 rules: `final` class · `private final` fields · copy IN · no setters (`withX` naya object) · copy OUT
- [ ] `final` reference lock karta hai, object nahi
- [ ] `List.copyOf` = copy + unmodifiable; `Collections.unmodifiableList` = sirf view
- [ ] `Date` mutable hai → copy karo, ya `LocalDate` lo
- [ ] Break kaise karein: subclass, input badlo, getter se badlo, reflection
- [ ] Record = immutable ka shortcut, par mutable collection ki copy phir bhi khud karo
- [ ] Reflection normal `final` class tod deta hai, record ko nahi
- [ ] Run: `./gradlew test --tests 'com.practice.immutable.*'`
