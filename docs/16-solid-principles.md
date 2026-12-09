# 16 · SOLID Principles: bad vs good code (meri implementation)

> Code: [`com/practice/solid/`](../src/main/java/com/practice/solid/)
> Test: [`SolidPrinciplesTest.java`](../src/test/java/com/practice/solid/SolidPrinciplesTest.java)

---

## 1. Ek line mein

SOLID koi design pattern **nahi** hai. Ye 5 object-oriented design **principles** hain, jinse code aisa banta hai ki use **badalna aasaan** ho aur badalne pe kuch aur **toote nahi**.

| Letter | Naam | Ek line |
|---|---|---|
| **S** | Single Responsibility | Ek class, ek kaam, change ka ek hi reason |
| **O** | Open/Closed | Naya feature = naya code, purana code edit nahi |
| **L** | Liskov Substitution | Parent ki jagah koi bhi child bina surprise ke chale |
| **I** | Interface Segregation | Mota interface nahi, chhote-chhote interfaces |
| **D** | Dependency Inversion | Interface pe depend karo, `new ConcreteClass()` pe nahi |

Har file mein pehle ❌ **Bad** version hai, phir ✅ **Good** version, aur ek `main` jo chala ke dikhata hai.

---

## 2. S: Single Responsibility Principle

> Code: [`SingleResponsibility.java`](../src/main/java/com/practice/solid/SingleResponsibility.java)

**Rule:** ek class ka change hone ka sirf **ek reason** hona chahiye.

### ❌ Bad: `BadInvoice`

```java
static class BadInvoice {
    double total()   { /* maths */ }
    void print()     { /* formatting */ }
    void saveToDb()  { /* SQL */ }
}
```

```
            ┌──────────────────────┐
 maths   ──►│                      │
 format  ──►│      BadInvoice      │   ← 3 alag reasons, 1 hi class edit hogi
 DB      ──►│                      │
            └──────────────────────┘
```

DB badla? `BadInvoice` edit. Print format badla? `BadInvoice` edit. Maths badla? Phir se `BadInvoice` edit. Har change baaki do kaam tod sakta hai.

### ✅ Good: har class ka ek kaam

```java
record Invoice(List<Double> lines) {
    double total() { return lines.stream().mapToDouble(Double::doubleValue).sum(); }
}
static class InvoicePrinter { String format(Invoice i) { ... }  void print(Invoice i) { ... } }
interface InvoiceRepository { void save(Invoice invoice); }
static class InMemoryInvoiceRepository implements InvoiceRepository { ... }
```

```
 maths   ──► ┌─────────┐
             │ Invoice │
             └─────────┘
 format  ──► ┌────────────────┐
             │ InvoicePrinter │
             └────────────────┘
 DB      ──► ┌───────────────────┐
             │ InvoiceRepository │
             └───────────────────┘
```

Ab har reason ki apni class hai. Printer badalne se maths pe asar nahi.

**Output:** `Total: 175.0` (lines `100 + 50 + 25`).

---

## 3. O: Open/Closed Principle

> Code: [`OpenClosed.java`](../src/main/java/com/practice/solid/OpenClosed.java)

**Rule:** code **extension ke liye open**, **modification ke liye closed**. Naya behaviour = nayi class, chalta hua method mat chhedo.

### ❌ Bad: `BadCheckout`

```java
double apply(String type, double amount) {
    if (type.equals("PERCENT")) return amount * 0.9;
    else if (type.equals("FLAT")) return amount - 50;
    return amount;
}
```

Naya discount "BOGO" aaya → is method mein naya `else if`. Har baar tested code ko kholna padta hai. Aur `"PERCNT"` typo ho gaya to bina error ke discount gayab.

### ✅ Good: `Discount` interface

```java
interface Discount { double apply(double amount); }
record PercentDiscount(double pct) implements Discount { ... }
record FlatDiscount(double off)   implements Discount { ... }
record NoDiscount()               implements Discount { ... }

static class Checkout {
    double total(double amount, Discount discount) { return discount.apply(amount); }
}
```

**Pehle** (2 discounts):

```
              ┌──────────┐
              │ Checkout │ ──uses──► «Discount»
              └──────────┘              ▲
                              ┌─────────┴─────────┐
                     PercentDiscount        FlatDiscount
```

**Baad mein** (naya discount add kiya):

```
              ┌──────────┐
              │ Checkout │ ──uses──► «Discount»          ← Checkout same, ek line nahi badli
              └──────────┘              ▲
                      ┌─────────────────┼─────────────────┐
             PercentDiscount      FlatDiscount      ┏━━━━━━━━━━━━┓
                                                    ┃ NoDiscount ┃   ← naya
                                                    ┗━━━━━━━━━━━━┛
```

Sirf nayi class aayi, `Checkout` ko touch nahi kiya.

**Dry run** (`amount = 200`):

| Discount | Calculation | Result |
|---|---|---|
| `PercentDiscount(10)` | `200 * (1 - 10/100)` | `180.0` |
| `FlatDiscount(50)` | `max(0, 200 - 50)` | `150.0` |
| `FlatDiscount(50)` on `30` | `max(0, 30 - 50)` | `0.0` (negative nahi) |
| `NoDiscount()` | `200` | `200.0` |

---

## 4. L: Liskov Substitution Principle ⭐

> Code: [`LiskovSubstitution.java`](../src/main/java/com/practice/solid/LiskovSubstitution.java)

**Rule:** jahan **parent type** use hota hai, wahan koi bhi **subtype** daal do, program bina surprise ke chalna chahiye.

### ❌ Bad: `BadPenguin extends BadBird`

```java
static class BadBird    { void fly() { System.out.println("flying"); } }
static class BadPenguin extends BadBird {
    @Override void fly() { throw new UnsupportedOperationException("Penguin can't fly"); }
}
static void badMigrate(List<BadBird> birds) { birds.forEach(BadBird::fly); }
```

```
 badMigrate( [ BadBird, BadPenguin ] )
                │          │
                ▼          ▼
            "flying"     💥 UnsupportedOperationException
```

`badMigrate` ne `BadBird` ka promise (`fly()` kaam karega) maana tha. `BadPenguin` ne woh promise tod diya → crash runtime pe.

### ✅ Good: jo sach hai wahi model karo

```java
interface Bird       { String name(); }
interface FlyingBird extends Bird { String fly(); }
record Sparrow() implements FlyingBird { ... }
record Penguin() implements Bird { ... }        // fly() hai hi nahi

static void migrate(List<FlyingBird> birds) { ... }
```

```
            «Bird»  name()
              ▲
      ┌───────┴────────┐
 «FlyingBird» fly()   Penguin
      ▲
   Sparrow
```

`migrate` sirf `FlyingBird` leta hai. `migrate(List.of(new Penguin()))` likhoge to **compile error** aayega. Galti runtime se compile time pe aa gayi.

#### ⭐ LSP toota hai ya nahi, kaise pehchano?

Subclass agar inherited method mein:
- exception throw kare (`UnsupportedOperationException`),
- kuch na kare (khaali body), ya
- method ka **matlab** badal de,

to inheritance galat hai. "Penguin **is-a** Bird" real life mein sach hai, par code mein "Bird = jo fly kare" tha, isliye fit nahi hua.

---

## 5. I: Interface Segregation Principle

> Code: [`InterfaceSegregation.java`](../src/main/java/com/practice/solid/InterfaceSegregation.java)

**Rule:** kisi class ko woh methods implement karne pe **majboor mat karo** jo woh use nahi karti.

### ❌ Bad: ek mota `BadWorker`

```java
interface BadWorker { void work(); void eat(); }
static class BadRobot implements BadWorker {
    public void work() { ... }
    public void eat()  { throw new UnsupportedOperationException("Robot doesn't eat"); }
}
```

Robot khaata nahi, phir bhi `eat()` likhna pada. Ye wahi "throw karne wala" smell hai jo LSP mein dekha.

### ✅ Good: interface tod do

```java
interface Workable { String work(); }
interface Eatable  { String eat(); }
static class Human implements Workable, Eatable { ... }
static class Robot implements Workable { ... }
```

```
 ❌ Pehle                           ✅ Baad mein

 «BadWorker»                        «Workable»      «Eatable»
  work()                              work()          eat()
  eat()                               ▲   ▲             ▲
    ▲                                 │   └──── Human ──┘
 BadRobot (eat() → 💥)              Robot
```

Har class sirf wahi interface pakadti hai jo uspe lagu hota hai.

---

## 6. D: Dependency Inversion Principle

> Code: [`DependencyInversion.java`](../src/main/java/com/practice/solid/DependencyInversion.java)

**Rule:** high-level code (business logic) **interface** pe depend kare, concrete class pe nahi. Dependency andar `new` se mat banao, **bahar se pass karo** (ise dependency injection kehte hain).

### ❌ Bad: `BadOrderService`

```java
static class BadOrderService {
    private final MySqlOrderRepository repo = new MySqlOrderRepository();
    void place(String order) { repo.save(order); }
}
```

```
 BadOrderService ──new──► MySqlOrderRepository     ← chipka hua, badal nahi sakte
```

DB badalna hai? Class edit. Unit test likhna hai? Asli MySQL chahiye.

### ✅ Good: constructor se interface lo

```java
interface OrderRepository { void save(String order); }

static class OrderService {
    private final OrderRepository repo;
    OrderService(OrderRepository repo) { this.repo = repo; }
    void place(String order) { repo.save(order); }
}

new OrderService(new MySqlOrderRepository()).place("order-1");    // production
new OrderService(new InMemoryOrderRepository()).place("order-2"); // test
```

```
 OrderService ──depends on──► «OrderRepository»
                                   ▲        ▲
                                   │        │
                   MySqlOrderRepository   InMemoryOrderRepository
                     (production)            (test)
```

"Inversion" kyun? Pehle high-level `OrderService` low-level MySQL pe depend karta tha. Ab **dono** beech wale interface pe depend karte hain. Arrow ki direction ulti ho gayi.

---

## 7. Sab saath mein: kaunsa sawaal poochho

| Principle | Khud se poochho | Warning sign |
|---|---|---|
| **S** | Is class ke change hone ke ek se zyada reason hain? | Class description mein "aur"; badi classes |
| **O** | Bina purana code edit kiye feature add ho sakta hai? | Type pe badhta hua `if/else` ya `switch` |
| **L** | Koi bhi subtype safely swap ho sakta hai? | Override jo throw kare ya kuch na kare |
| **I** | Har implementer har method use karta hai? | Khaali ya `UnsupportedOperationException` methods |
| **D** | Test mein ye dependency replace kar sakta hoon? | Business logic ke andar `new ConcreteClass()` |

Ye aapas mein jude hain: **O** ke liye interface chahiye, **D** usi interface ko inject karta hai, aur **L** ensure karta hai ki koi bhi implementation safely chal jaaye.

---

## 8. ⚠️ Dhyan rakhne wali baatein

1. **SOLID rules nahi, guidelines hain.** 10 line ke script mein 5 interfaces banana over-engineering hai. Jab code sach mein badalne lage, tab apply karo.
2. **SRP ka matlab "ek method" nahi.** "Ek reason to change" hai. `Invoice` mein `total()` ke saath aur maths methods aa sakte hain.
3. **OCP mein `if/else` hamesha bura nahi.** 2 fixed cases jo kabhi nahi badlenge, unke liye `if` theek hai. Problem tab hai jab naye types aate rahte hain.
4. **LSP sirf exceptions ke baare mein nahi.** Agar subtype method ka matlab badal de (jaise `Square extends Rectangle` mein `setWidth` height bhi badal de), to bhi toota hai.
5. **DIP ≠ framework.** Spring jaise framework DI aasaan banate hain, par principle sirf itna hai: constructor mein interface lo.
6. `FlatDiscount` mein `Math.max(0, ...)` hai, taaki total **negative** na ho. Bad version (`amount - 50`) mein ye check nahi hai.

---

## 9. Quick revision ✅

- [ ] SOLID = 5 **principles**, design pattern nahi
- [ ] **S**: ek class, change ka ek reason (`Invoice` / `InvoicePrinter` / `InvoiceRepository`)
- [ ] **O**: naya `Discount` = nayi class, `Checkout` same
- [ ] **L**: subtype throw kare ya kuch na kare → inheritance galat (`Penguin` ≠ `FlyingBird`)
- [ ] **I**: `Robot` sirf `Workable`, `eat()` force mat karo
- [ ] **D**: `OrderService(OrderRepository repo)`, andar `new MySql...()` nahi
- [ ] Run karke dekho: `./gradlew test --tests 'com.practice.solid.*'`
