# 18 · Spring Boot Exception Handling (meri implementation)

> Code: [`com/practice/springboot/exceptionhandling/`](../src/main/java/com/practice/springboot/exceptionhandling/)
> Handler: [`GlobalExceptionHandler.java`](../src/main/java/com/practice/springboot/exceptionhandling/handler/GlobalExceptionHandler.java) · Test: [`ExceptionHandlingTest.java`](../src/test/java/com/practice/springboot/exceptionhandling/ExceptionHandlingTest.java)
> Related: [16-solid-principles.md](16-solid-principles.md) (Single Responsibility: service throw kare, handler response banaye)

---

## 1. Ek line mein

Controller/service mein `try/catch` **mat likho**. Bas meaningful exception **throw** karo. Spring use pakad ke ek **central jagah** (`@RestControllerAdvice`) pe bhejta hai, jo har error ka **ek jaisa JSON** (`ProblemDetail`, RFC 9457) banata hai.

Kyun? Har controller mein alag-alag error format aur duplicate `try/catch` nahi chahiye. Client ko hamesha same shape milega: `status`, `title`, `detail`, `errorCode`.

---

## 2. Picture se samjho: exception kahan jaata hai ⭐

Example sab jagah same: `GET /api/products/99` (product 99 exist nahi karta).

```
 Client
   │  GET /api/products/99
   ▼
┌──────────────────┐
│ DispatcherServlet│
└────────┬─────────┘
         ▼
┌──────────────────┐      ┌──────────────────┐
│ ProductController│ ───► │  ProductService  │
│   get(99)        │      │  findById(99)    │
└──────────────────┘      └────────┬─────────┘
         ▲                         │ throw new ProductNotFoundException(99)
         │  exception upar bubble  │
         └─────────────────────────┘
         │
         ▼   DispatcherServlet resolvers ko order mein poochta hai:
┌──────────────────────────────────────────────────────────────────┐
│ 1. ExceptionHandlerExceptionResolver                             │
│      a) controller ke andar local @ExceptionHandler?   ── nahi   │
│      b) @RestControllerAdvice mein @ExceptionHandler?  ── HAAN ✓ │──► handleBusiness()
│ 2. ResponseStatusExceptionResolver  (@ResponseStatus, RSE)       │
│ 3. DefaultHandlerExceptionResolver  (Spring ke apne exceptions)  │
│ 4. Koi nahi mila → /error (Boot ka BasicErrorController)         │
└──────────────────────────────────────────────────────────────────┘
         │
         ▼
  HTTP 404  Content-Type: application/problem+json
  {
    "type": "https://api.example.com/errors/product_not_found",
    "title": "Product not found",
    "status": 404,
    "detail": "Product with id 99 does not exist",
    "instance": "/api/products/99",
    "errorCode": "PRODUCT_NOT_FOUND",
    "timestamp": "2026-12-11T12:43:27Z"
  }
```

Dhyan do:
- Jo resolver **pehle** handle kar le, wahi jeetta hai. Baaki ko mauka hi nahi milta.
- Local (controller wala) handler, global (advice wala) se **pehle** check hota hai.
- Service ko HTTP ka kuch pata nahi. Woh sirf `ProductNotFoundException` phenkta hai.

---

## 3. Package structure

```
exceptionhandling/
├── ExceptionHandlingApplication.java   ← main + curl examples
├── model/
│   ├── Product.java                    ← record
│   └── CreateProductRequest.java       ← @NotBlank, @Positive, @Min
├── exception/
│   ├── ErrorCode.java                  ← enum: code → HttpStatus + title
│   ├── BusinessException.java          ← abstract base (RuntimeException)
│   ├── ProductNotFoundException.java   ─┐
│   ├── DuplicateProductException.java   ├─ extends BusinessException
│   ├── InsufficientStockException.java ─┘
│   └── LegacyTeapotException.java      ← @ResponseStatus demo
├── service/ProductService.java         ← sirf throw karta hai
├── controller/ProductController.java   ← no try/catch + 1 local handler
└── handler/GlobalExceptionHandler.java ← @RestControllerAdvice
```

Custom exception hierarchy:

```
              RuntimeException
                     │
            ┌────────┴─────────┐
            │ BusinessException│  (errorCode: ErrorCode)
            └────────┬─────────┘
       ┌─────────────┼──────────────────┐
       ▼             ▼                  ▼
 ProductNotFound  DuplicateProduct  InsufficientStock
   (404)            (409)             (409, +available, +requested)
```

| Part | Kya hai | Kyun |
|---|---|---|
| `ErrorCode` enum | code → `HttpStatus` + title | Status ek hi jagah decide hota hai. Client `errorCode` pe switch kare, message pe nahi (message badal sakta hai) |
| `BusinessException` abstract | sab custom exceptions ka parent | Ek hi `@ExceptionHandler(BusinessException.class)` sabko handle kar leta hai. Naya exception = naya enum value, handler mein koi change nahi (Open/Closed) |
| `RuntimeException` kyun | unchecked | Har method pe `throws` nahi likhna padta, aur `@Transactional` default mein sirf unchecked pe rollback karta hai |

---

## 4. 5 tareeke, ek-ek karke

| # | Tareeka | Scope | Body control | Kab use karo |
|---|---|---|---|---|
| 1 | `@ResponseStatus` on exception class | jahan bhi throw ho | ❌ default body | Bahut simple, legacy |
| 2 | `throw new ResponseStatusException(...)` | inline | thoda (status + reason) | One-off case, alag class nahi chahiye |
| 3 | Local `@ExceptionHandler` in controller | sirf wahi controller | ✅ full | Ek controller ka special case |
| 4 | `@RestControllerAdvice` + `@ExceptionHandler` | saare controllers | ✅ full | **Default choice** |
| 5 | Advice `extends ResponseEntityExceptionHandler` | Spring MVC ke built-in exceptions | ✅ full | 4 ke saath hamesha, taaki 400/405/415 bhi same format mein aayein |

### 4.1 `@ResponseStatus` on class: `GET /legacy` → 418

```java
@ResponseStatus(value = HttpStatus.I_AM_A_TEAPOT, reason = "Legacy endpoint only brews tea")
public class LegacyTeapotException extends RuntimeException { }
```

Status class pe hardcode. Body Spring ka default (`/error`) hota hai, hamara `ProblemDetail` nahi. Isliye production mein kam use hota hai. ⚠️ Gotcha section #1 zaroor padho.

### 4.2 `ResponseStatusException`: `DELETE /{id}` → 403

```java
throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Deleting products is not allowed");
```

Koi custom class nahi. `ResponseEntityExceptionHandler` ise already `ProblemDetail` mein convert kar deta hai (ye `ErrorResponse` implement karta hai). Lekin har jagah aise likhoge to status codes poore code mein bikhar jaayenge.

### 4.3 Local `@ExceptionHandler`: `POST /1/purchase?quantity=0` → 400

```java
// ProductController ke andar
@ExceptionHandler(IllegalArgumentException.class)
public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
    problem.setTitle("Invalid argument");
    problem.setProperty("handledBy", "ProductController (local)");
    return problem;
}
```

Service `quantity <= 0` pe `IllegalArgumentException` phenkta hai. Ye handler **sirf `ProductController`** ke liye hai. Test `localExceptionHandler_winsOverGlobal` check karta hai ki `handledBy` = local.

#### ⭐ Local vs global, kaun jeetega?

```
IllegalArgumentException thrown in ProductController
        │
        ▼
 ProductController mein @ExceptionHandler(IllegalArgumentException)?  ── HAAN → yahin khatam ✓
        │ (nahi hota to)
        ▼
 GlobalExceptionHandler mein match?  → handleUnexpected(Exception) → 500
```

Local hamesha pehle. Isliye agar local handler na hota, to `quantity=0` pe catch-all se **500** aata, jo galat hai (client ki galti hai, 400 hona chahiye).

### 4.4 Global `@RestControllerAdvice`: custom exceptions

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex) {
    HttpStatus status = ex.getErrorCode().status();
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
    problem.setTitle(ex.getErrorCode().title());
    problem.setProperty("errorCode", ex.getErrorCode().name());
    ...
    if (ex instanceof InsufficientStockException stock) {
        problem.setProperty("available", stock.getAvailable());
        problem.setProperty("requested", stock.getRequested());
    }
    log.warn("Business error {}: {}", ex.getErrorCode(), ex.getMessage());
    return ResponseEntity.status(status).body(problem);
}
```

- `@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`. Return value seedha JSON ban jaata hai.
- **Most specific type jeetta hai**: `ProductNotFoundException` ke liye `BusinessException` handler, `Exception` wale se zyada specific hai.
- `setProperty(...)` se `ProblemDetail` mein extra fields (`errorCode`, `available`) jud jaate hain.
- 4xx pe `log.warn` bina stack trace. Client ki galti pe stack trace logs bhar dete hain.

Pehle / baad mein (`POST /1/purchase?quantity=1000`, Laptop stock = 5):

```
 Pehle (service ke andar)                 Baad mein (client ko)
┌──────────────────────────────┐        ┌─────────────────────────────────────┐
│ InsufficientStockException   │        │ 409 Conflict                        │
│  errorCode = INSUFFICIENT_.. │  ───►  │ title    : "Insufficient stock"     │
│  available = 5               │        │ errorCode: "INSUFFICIENT_STOCK"     │
│  requested = 1000            │        │ available: 5   requested: 1000      │
└──────────────────────────────┘        └─────────────────────────────────────┘
```

### 4.5 `extends ResponseEntityExceptionHandler`: Spring ke apne exceptions

Ye base class pehle se ~15 Spring MVC exceptions handle karti hai aur `ProblemDetail` deti hai. Humne sirf 2 override kiye.

| Request | Exception | Kaun handle karta hai | Status |
|---|---|---|---|
| `GET /api/products/abc` | `MethodArgumentTypeMismatchException` | base class (built-in) | 400 |
| `POST` without `quantity` | `MissingServletRequestParameterException` | base class | 400 |
| `POST` body `{not json` | `HttpMessageNotReadableException` | base class | 400 |
| `POST` invalid body + `@Valid` | `MethodArgumentNotValidException` | **override** → field errors list | 400 |
| `GET /1/discount?percent=150` | `HandlerMethodValidationException` | **override** → param errors | 400 |
| `GET /api/nothing-here` | `NoResourceFoundException` | base class | 404 |

#### ⭐ `@Valid` body → saare field errors ek saath

```java
@Override
protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, ...) {
    List<Map<String, Object>> errors = ex.getBindingResult().getFieldErrors().stream()
            .map(GlobalExceptionHandler::toFieldError)
            .toList();
    ProblemDetail problem = ex.getBody();     // Spring ka bana hua ProblemDetail reuse
    problem.setProperty("errors", errors);
    return handleExceptionInternal(ex, problem, headers, status, request);
}
```

Dry run: body `{"name":"","price":-1,"stock":-5}`

| Field | Value | Annotation | Message |
|---|---|---|---|
| `name` | `""` | `@NotBlank` | name is required |
| `price` | `-1` | `@Positive` | price must be greater than 0 |
| `stock` | `-5` | `@Min(0)` | stock cannot be negative |

→ `errors` array mein 3 items (test `hasSize(3)` yahi check karta hai). Controller method **chala hi nahi**, validation pehle fail hua.

`@Override` kyun, naya `@ExceptionHandler(MethodArgumentNotValidException.class)` kyun nahi? Kyunki base class already us exception ka handler rakhti hai. Dono hone pe Spring startup pe **"Ambiguous @ExceptionHandler"** error deta hai.

#### ⭐ `@RequestBody` vs `@RequestParam` validation, alag exceptions

```
@Valid @RequestBody CreateProductRequest        → MethodArgumentNotValidException
@RequestParam @Min(0) @Max(90) int percent      → HandlerMethodValidationException  (Spring 6.1+)
```

Purane tutorials `@Validated` class pe + `ConstraintViolationException` dikhate hain. Spring 6.1+ / Boot 3.2+ mein controller parameters pe built-in method validation hai, isliye ab `HandlerMethodValidationException` aata hai.

### 4.6 Catch-all: `GET /boom` → 500

```java
@ExceptionHandler(Exception.class)
public ProblemDetail handleUnexpected(Exception ex) throws Exception {
    if (AnnotatedElementUtils.hasAnnotation(ex.getClass(), ResponseStatus.class)) {
        throw ex;
    }
    log.error("Unexpected error", ex);            // poora stack trace SERVER pe
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong. Please try again later.");
    ...
}
```

`boom()` ka message `"DB password is hunter2 ..."` hai. Client ko generic message jaata hai, asli message sirf log mein.

```
 ❌ problem.setDetail(ex.getMessage())   → password / SQL / class names client tak leak
 ✅ generic message + log.error(..., ex) → client safe, developer ke paas stack trace
```

Test `unexpectedError_returns500WithoutLeakingMessage` check karta hai ki response mein `hunter2` nahi hai.

---

## 5. Status code cheat sheet (is project mein)

| Situation | Status | Kyun |
|---|---|---|
| Resource nahi mila | 404 | `ProductNotFoundException` |
| Duplicate / business rule toota | 409 Conflict | Request sahi hai, lekin current state ke saath clash |
| Input galat (validation, type, missing param, bad JSON) | 400 | Client ki galti |
| Allowed nahi | 403 | `ResponseStatusException` |
| Hamara bug | 500 | Catch-all |

Rule of thumb: **4xx = client fix kare, `warn` log. 5xx = hum fix karein, `error` log + stack trace.**

---

## 6. ⚠️ Dhyan rakhne wali baatein (is code mein)

1. **Catch-all `@ExceptionHandler(Exception.class)` `@ResponseStatus` ko nigal jaata hai.** `ExceptionHandlerExceptionResolver`, `ResponseStatusExceptionResolver` se **pehle** chalta hai, to `LegacyTeapotException` 418 ki jagah 500 ban jaata. Fix (code mein hai): annotation ho to **same** exception rethrow karo, Spring agla resolver try karta hai. Test: `responseStatusAnnotation_notSwallowedByCatchAll`.
2. **Local handler global se pehle.** Controller mein `@ExceptionHandler` likha to global wala us controller ke liye ignore. Jaan-boojh ke karo, galti se nahi.
3. **`IllegalArgumentException` sirf `ProductController` mein 400 hai.** Kisi aur controller se aaye to catch-all → 500. Agar ye common case hai to global handler mein daalo, ya better, custom `BusinessException` banao.
4. **Base class wale exception ke liye naya `@ExceptionHandler` mat likho**, `@Override` karo. Warna "Ambiguous @ExceptionHandler method" startup error.
5. **`ex.getMessage()` 500 mein kabhi client ko mat bhejo.** 4xx business messages theek hain kyunki humne khud likhe hain.
6. **Filter / Spring Security mein phenka exception `@ControllerAdvice` tak nahi pahunchta.** Advice sirf DispatcherServlet ke andar (controller tak) kaam karta hai. Security ke liye `AuthenticationEntryPoint` / `AccessDeniedHandler` chahiye.
7. **`-parameters` compiler flag.** Boot Gradle plugin use nahi kiya (sirf BOM), isliye `build.gradle` mein `-parameters` manually add kiya. Iske bina `@PathVariable Long id` ka naam runtime pe nahi milta → error.
8. `Map.of(...)` null value pe NPE deta hai. Isliye `rejectedValue` ko `String.valueOf(...)` se wrap kiya (`null` → `"null"`).
9. `ProductService` in-memory hai aur `purchase` `synchronized` hai. Real app mein DB + `@Transactional` / optimistic locking hoga.

---

## 7. Quick revision ✅

- [ ] Controller/service mein `try/catch` nahi, sirf meaningful exception **throw**.
- [ ] Custom exceptions `RuntimeException` → `BusinessException` (with `ErrorCode`) → specific classes.
- [ ] `@RestControllerAdvice` + `extends ResponseEntityExceptionHandler` = ek global handler, sab errors `ProblemDetail` mein.
- [ ] Order: local `@ExceptionHandler` → advice → `@ResponseStatus`/RSE → default → `/error`. Most specific type jeetta hai.
- [ ] Built-in exceptions ke liye `@Override handleXxx`, naya `@ExceptionHandler` nahi.
- [ ] `@Valid @RequestBody` → `MethodArgumentNotValidException`; `@Min` on `@RequestParam` → `HandlerMethodValidationException`.
- [ ] Catch-all: generic message, `log.error` with stack trace, `@ResponseStatus` exceptions rethrow.
- [ ] Filters/Security ke exceptions advice tak nahi aate.
