# Java + Spring Boot Onboarding — for Python / C++ Developers

This is a companion guide to `README.md`. That file tells you how to *run*
this project. This one is for someone who's comfortable in Python and/or C++
but has never touched Java or Spring, and wants to get productive in this
codebase quickly — not by reading a 400-page book, but by tracing real
requests through real files in this repo.

Read it in order. Each section points at actual files in `src/main/java/com/rcm/dashboard/`.

---

## 1. Java, in terms you already know

| Concept | Python | C++ | Java |
|---|---|---|---|
| Compilation model | Interpreted (bytecode cached in `__pycache__`) | Compiled to native machine code | Compiled to JVM bytecode (`.class` files), run by the JVM — closer to C++ than Python here, but the "native code" is bytecode, not machine code |
| Memory management | Garbage collected | Manual (or RAII/smart pointers) | Garbage collected — you never `free()` or `delete` anything |
| "No value" | `None` | `nullptr` | `null` |
| Namespacing | modules / packages (`import foo.bar`) | namespaces + headers | packages (`package com.rcm.dashboard.entity;`) — **the folder path must match the package name exactly** |
| Build tool | `pip` + `venv` / `poetry` | `CMake` / `Makefile` | **Maven** (`pom.xml`) — declares dependencies *and* drives the build, like `poetry` + `make` combined |
| Multiple inheritance | Yes (MRO) | Yes | **No** — a class extends at most one other class, but can implement many `interface`s (think: C++ pure-abstract classes, or Python `Protocol`/ABC) |
| Duck typing | Yes, structural | Templates give you something similar | **No** — everything is statically typed. If it compiles, the types line up. |
| Pointers | N/A (everything's a reference under the hood) | Explicit (`*`, `&`, raw or smart) | Everything that isn't a primitive (`int`, `double`, `boolean`, etc.) is a *reference* automatically — no `*`/`&` syntax, no manual dereferencing, no pointer arithmetic |
| "Struct" for plain data | `dataclass` / `NamedTuple` | `struct` | A plain class with fields + getters/setters (see §5 on Lombok, which auto-generates these) |

### The single most important mental shift coming from Python

**Java has no "loose" functions.** In Python you can write `def calculate_tax(amount): ...` at module level and import it anywhere. In Java, *every* function ("method") lives inside a class. There is no equivalent of a bare top-level function. This is why you'll see small, single-purpose classes everywhere in this codebase (`RestaurantMapper`, `QueryStringBuilder`, `KeycloakRealmRoleConverter`) — they exist to hold what would've been a plain Python function.

### The single most important mental shift coming from C++

**You don't manage object lifetime, and there's no header/source split.** One `.java` file = one public class, and everything (declaration + implementation) lives in that one file. There's no `.h`/`.cpp` separation, no linker step to think about, and no destructors to write — the garbage collector reclaims memory whenever it wants, and Java has no direct pointer manipulation at all.

### Reading Java syntax for the first time

```java
package com.rcm.dashboard.entity;              // like: from com.rcm.dashboard import entity  — but this line is MANDATORY and must match the folder

import jakarta.persistence.*;                    // like Python's `import` / C++'s `#include`, but only brings in classes, never runs code

@Entity                                          // an "annotation" — see §2, think Python decorator
@Table(name = "region")
public class Region {                            // `public` = importable from other packages; roughly like not prefixing with `_` in Python

    @Id
    private Long id;                             // a field. `Long` is a nullable 64-bit integer object (contrast primitive `long`, which can't be null)

    private String name;                         // Java's String is like Python str / C++ std::string — immutable, has methods like .toUpperCase()

    public Long getId() { return id; }           // a "getter" — Java has no property syntax, so direct field access from outside the class is
    public void setId(Long id) { this.id = id; } // conventionally avoided in favor of get/set methods (Lombok generates these for you — see §5)
}
```

---

## 2. Annotations: Java's version of decorators

If you know Python decorators, you already understand 80% of what you need
to read Spring code. `@Something` above a class, method, or field is
metadata that a framework reads (often via reflection) to change behavior —
conceptually identical to `@app.route("/restaurants")` in Flask, just with
more of them stacked and a much larger vocabulary.

A few you'll see constantly in this repo, and their nearest Python analogy:

| Annotation | Where | What it does | Python-ish equivalent |
|---|---|---|---|
| `@RestController` | class, e.g. `RestaurantApiController` | "this class's methods return JSON, not HTML" | `Flask`/`FastAPI` app with `@app.route` everywhere, JSON-serializing responses |
| `@GetMapping("/api/v1/restaurants")` | method | "route GET requests for this URL here" | `@app.get("/api/v1/restaurants")` in FastAPI |
| `@Service` | class | "register one instance of this as a bean the framework manages" | roughly: a module-level singleton the DI container owns |
| `@Autowired` / constructor injection | field/constructor | "give me an instance of this dependency; I don't build it myself" | dependency injection — closest Python analogy is manually passing dependencies into `__init__`, except Spring does the wiring for you |
| `@Entity` | class | "this class maps to a database table" | SQLAlchemy's `Base` / declarative model |
| `@Transactional` | method | "wrap this method in a DB transaction; roll back on exception" | a `with session.begin():` block in SQLAlchemy |

You never call these directly — they're read by Spring at startup (or via
bytecode magic at runtime) to build up the running application.

---

## 3. Dependency Injection — the biggest paradigm shift

In Python or C++, if `OrderService` needs a `CustomerOrderRepository`, you'd
normally write:

```python
class OrderService:
    def __init__(self):
        self.repo = CustomerOrderRepository()   # you build your own dependency
```

In this codebase (see [`OrderServiceImpl.java`](src/main/java/com/rcm/dashboard/service/impl/OrderServiceImpl.java)), it looks like this instead:

```java
@Service
@RequiredArgsConstructor   // Lombok: generates a constructor taking all `final` fields
public class OrderServiceImpl implements OrderService {

    private final CustomerOrderRepository customerOrderRepository;  // not instantiated here!
    private final OrderMapper orderMapper;
    // ...
}
```

Nobody calls `new OrderServiceImpl(...)` anywhere in the codebase. **Spring
does.** At startup, Spring scans for `@Service`, `@Repository`,
`@Controller`, `@Component`-annotated classes, builds an instance of each
("a bean"), and whenever one of them needs another (via its constructor),
Spring hands it the already-built instance automatically. This is called
**Inversion of Control** — instead of your code reaching out and grabbing
its dependencies, the framework hands them to you.

Why bother? Two big wins that matter in a large codebase:
1. **Testability** — in a test, you can construct `OrderServiceImpl` yourself and pass in a fake/mock repository, no framework needed.
2. **No manual wiring graphs** — in a project this size, `RestaurantApiController` → `RestaurantService` → `RestaurantRepository` → `RestaurantMapper` would be a lot of manual plumbing to hand-wire yourself, every time, everywhere it's used.

---

## 4. Following one request end-to-end

This is the fastest way to actually learn the architecture: pick one URL and
read every file it touches, in order. Do this exercise with
**`GET /restaurants?name=Bistro`**:

1. **[`RestaurantWebController.java`](src/main/java/com/rcm/dashboard/controller/web/RestaurantWebController.java)** — Spring routes the request here because of `@GetMapping("/restaurants")`. Query params (`?name=Bistro`) are automatically bound into method parameters via `@RequestParam` — no manual `request.args.get("name")` parsing like you'd do in Flask.
2. It builds a `RestaurantSearchCriteria` (a plain data-holder, see [`RestaurantSearchCriteria.java`](src/main/java/com/rcm/dashboard/dto/search/RestaurantSearchCriteria.java)) and calls `restaurantService.search(criteria, pageable)`.
3. **[`RestaurantServiceImpl.java`](src/main/java/com/rcm/dashboard/service/impl/RestaurantServiceImpl.java)** — the service layer. It doesn't know anything about HTTP; it just takes the criteria and hands off to...
4. **[`RestaurantSpecifications.java`](src/main/java/com/rcm/dashboard/specification/RestaurantSpecifications.java)** — this dynamically builds a SQL `WHERE` clause based on which fields in the criteria are non-null. This is the trickiest file for a newcomer — see §6 below, it's explained in depth there.
5. **[`RestaurantRepository.java`](src/main/java/com/rcm/dashboard/repository/RestaurantRepository.java)** — note this file has **no method bodies**. It's just an `interface`. Spring Data JPA generates a working implementation of it at startup, purely from the method signatures and the `JpaSpecificationExecutor` it extends. This is the part of Spring that feels the most "magic" — see §6.
6. Hibernate (the ORM underneath Spring Data JPA) turns the Specification into real SQL, runs it against MySQL, and hydrates `Restaurant` entity objects from the result rows.
7. Back in `RestaurantServiceImpl`, each `Restaurant` entity is converted to a `RestaurantResponse` DTO via **[`RestaurantMapper.java`](src/main/java/com/rcm/dashboard/mapper/RestaurantMapper.java)** — a plain hand-written method, nothing magic here at all (see §7 for *why* this extra step exists).
8. Back in the controller, the DTOs are added to the Thymeleaf `Model` and it returns the string `"restaurants"` — Spring resolves that to **[`restaurants.html`](src/main/resources/templates/restaurants.html)** and renders it server-side, filling in `${...}` expressions with the model data. This part is genuinely similar to Jinja2 templates in Flask.

Do this same trace for `GET /api/v1/restaurants` (the REST version, in
[`RestaurantApiController.java`](src/main/java/com/rcm/dashboard/controller/api/RestaurantApiController.java)) and notice steps 2–7 are **identical** — only the very first hop (controller) and very last hop (JSON serialization instead of HTML template) differ. That reuse is the entire point of the layered architecture.

---

## 5. Lombok: why classes look "incomplete"

Open [`Employee.java`](src/main/java/com/rcm/dashboard/entity/Employee.java) — you'll see fields but no constructors, no
getters, no setters, no `toString()`. In Python, a `@dataclass` generates
`__init__`, `__repr__`, and `__eq__` for you from field declarations. Lombok
does the same thing for Java, but via annotations, and the generated code is
invisible until compile time:

```java
@Getter @Setter               // generates getX() / setX() for every field
@NoArgsConstructor             // generates Employee()
@AllArgsConstructor            // generates Employee(Long id, Restaurant restaurant, ...)
@Builder                       // generates a fluent builder: Employee.builder().firstName("Ada").build()
public class Employee { ... }
```

If your IDE says "method `getFirstName()` doesn't exist" but it's clearly
used everywhere — that's Lombok. It's not broken; the method is generated
at compile time and won't show up if you just read the file as plain text.

---

## 6. JPA / Hibernate — Java's ORM

If you've used SQLAlchemy (Python) or written raw SQL wrapped in structs
(C++), JPA is the same idea: map database rows to objects, so you write
`restaurant.getName()` instead of `row["name"]`.

**The annotations on entities describe the table shape.** From [`Restaurant.java`](src/main/java/com/rcm/dashboard/entity/Restaurant.java):

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "region_id", nullable = false)
private Region region;
```

This says: "there's a `region_id` foreign key column; when I access
`restaurant.getRegion()`, go fetch the matching `Region` row (but only when
I actually ask for it — that's what `LAZY` means, versus `EAGER` which would
fetch it immediately as part of the original query)."

**Repositories are interfaces with no implementation — and that's normal.**
This is the part that looks broken to someone used to writing DAOs by hand
in C++/Python. [`EmployeeRepository.java`](src/main/java/com/rcm/dashboard/repository/EmployeeRepository.java) is genuinely this short:

```java
public interface EmployeeRepository
        extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {
}
```

That's the entire file. By extending `JpaRepository<Employee, Long>` (entity
type, primary key type), you get `findById`, `findAll`, `save`, `delete`,
etc. **for free**, generated at startup. It's roughly the equivalent of
inheriting from a fully-implemented generic base class in C++ templates,
except here the "template instantiation" also writes SQL for you.

**Specifications are how this project builds dynamic `WHERE` clauses.** This
is the one truly unfamiliar pattern if you're coming from raw SQL or an ORM
with a simpler query builder. Look at [`RestaurantSpecifications.java`](src/main/java/com/rcm/dashboard/specification/RestaurantSpecifications.java):

```java
private static Specification<Restaurant> nameContains(String name) {
    if (!StringUtils.hasText(name)) {
        return null;                 // if no filter value was given, contribute nothing to the WHERE clause
    }
    return (root, query, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
}
```

Each method returns either `null` (meaning "skip this filter") or a small
function that, when eventually invoked by Hibernate, builds one fragment of
a SQL `WHERE` clause using a builder API (`cb` = "criteria builder"). These
fragments get `.and()`-ed together in `fromCriteria()`. It's more verbose
than, say, SQLAlchemy's `filter(Model.name.ilike(f"%{name}%")) if name else query`,
but the payoff is type safety: a typo in a field name is a compile error,
not a runtime SQL exception.

**`ddl-auto: validate`.** One thing specific to *this* project (see
`application.yml`): Hibernate is told to only *check* that your `@Entity`
classes match the real database schema, never to create or modify tables
itself. The schema is owned by `db/ddl.sql`, run manually with `mysql`. If
you add a field to an entity without updating `ddl.sql`, the app will fail
to start with a validation error — this is intentional, and different from
frameworks (like Django, or Hibernate's own `update` mode) that will happily
auto-migrate your schema for you.

---

## 7. DTOs and mappers: why not just return the entity?

A newcomer's first instinct is "why do we have `Restaurant` (the entity) AND
`RestaurantResponse` (the DTO) AND `RestaurantMapper` to convert between
them? Isn't that a lot of boilerplate for the same data?"

Three real reasons, all visible in this codebase:

1. **Entities carry lazy-loaded relationships that don't serialize safely.** `Restaurant.manager` is a whole `Employee` object, loaded lazily. If you returned the entity directly from a `@RestController`, serializing it to JSON could trigger extra unplanned DB queries per-request, or throw `LazyInitializationException` outside a transaction. The DTO in [`RestaurantResponse.java`](src/main/java/com/rcm/dashboard/dto/response/RestaurantResponse.java) only exposes `managerName` (a flat `String`) — mapped explicitly and safely inside the transactional service method.
2. **The API's shape and the database's shape are allowed to drift.** If a DBA renames a column, you fix one line in the entity + mapper; the API contract (`RestaurantResponse`) doesn't have to change at all for callers.
3. **No AutoMapper/MapStruct here — by convention.** Some Spring shops use a library to auto-generate this mapping code. This project deliberately writes mappers by hand (see [`RestaurantMapper.java`](src/main/java/com/rcm/dashboard/mapper/RestaurantMapper.java)) so every field-to-field mapping is a plain, greppable, debuggable Java method — no reflection-based magic to step through in a debugger.

---

## 8. Security, at the level you need to read this code

You don't need to become a Spring Security expert to work in this repo, but
you do need these concepts:

- **A "filter chain"** is a pipeline every HTTP request passes through before it reaches your controller — think Flask's `before_request` hooks or Express middleware, but declared as an ordered chain in [`SecurityConfig.java`](src/main/java/com/rcm/dashboard/config/SecurityConfig.java).
- **OAuth2 Login vs. Resource Server are two different jobs**, both configured in that one file: *Login* is "how does a human authenticate in a browser" (the redirect-to-Keycloak dance). *Resource Server* is "how does this app validate a JWT that some other program already obtained" (no browser involved — just a header: `Authorization: Bearer <token>`).
- **`@PreAuthorize("hasAnyRole(...)")`** on a controller method (see [`RestaurantApiController.java`](src/main/java/com/rcm/dashboard/controller/api/RestaurantApiController.java)) is an annotation-based authorization check, evaluated before the method body runs — conceptually a decorator like `@login_required` or `@roles_required` if you've used Flask-Login/Flask-Principal.
- **Roles come from the token, never from your code.** `KeycloakRealmRoleConverter.java` reads a claim out of the JWT and turns it into a Spring `GrantedAuthority`. Nothing in this app decides what role a user has — Keycloak decided that when it issued the token.

You do **not** need to understand PKCE cryptography to work on this project.
Functionally: it's an extra safeguard so that even if someone intercepts the
authorization code mid-flow, they can't exchange it for a token without also
having a secret value ("code verifier") that only the browser that started
the login ever had.

---

## 9. Maven, in `pip`/`CMake` terms

- `pom.xml` is simultaneously your `requirements.txt`/`pyproject.toml` **and** your build script. Each `<dependency>` block is one library.
- `mvn clean install` — roughly `pip install -e .` + running your test suite + producing a build artifact, all in one command. `clean` deletes previous build output first (like `rm -rf build/`).
- `mvn spring-boot:run` — starts the app directly, similar to `python app.py` / `flask run`. No separate "compile then run" step to think about — Maven does both.
- Dependencies come from **Maven Central** (the Java equivalent of PyPI), declared by `groupId:artifactId:version` instead of just a package name — e.g. `org.springframework.boot:spring-boot-starter-web`.
- **"Starters"** (anything named `spring-boot-starter-*` in `pom.xml`) are curated dependency bundles. `spring-boot-starter-web` alone pulls in an embedded Tomcat server, Spring MVC, Jackson (JSON), and validation — the Java equivalent of `pip install flask[full]` pulling in a sensible default stack instead of you assembling ASGI server + router + serializer separately.

---

## 10. A reading order through this specific repo

If you want a guided tour rather than jumping around, read files in this
order — each builds on the last:

1. `entity/Region.java`, then `entity/Restaurant.java` — simplest to most-connected entity.
2. `repository/RegionRepository.java`, then `repository/RestaurantRepository.java` — see how little code a repository needs.
3. `dto/search/RestaurantSearchCriteria.java` and `dto/response/RestaurantResponse.java` — the "shape" of a search request/response.
4. `specification/RestaurantSpecifications.java` — the dynamic query logic (§6 above explains this file line by line).
5. `mapper/RestaurantMapper.java` — trivial, but establishes the pattern used everywhere else.
6. `service/RestaurantService.java` (the interface) then `service/impl/RestaurantServiceImpl.java` (the implementation) — notice the interface/impl split is a convention here, not a Java requirement; it exists so a test can mock `RestaurantService` without touching the real implementation.
7. `controller/api/RestaurantApiController.java` — the REST entry point.
8. `controller/web/RestaurantWebController.java` and `templates/restaurants.html` — the server-rendered UI entry point for the *same* underlying service.
9. Once that whole vertical slice makes sense, repeat the same 9-file trail for **Orders** — it's the same shape, plus a nested `OrderItem` collection, which is a good next step in complexity.
10. Only after the above, read `config/SecurityConfig.java` — security is easier to understand once you already know what it's protecting.

---

## 11. Quick vocabulary lookup

| Java/Spring term | Plain-English translation |
|---|---|
| Bean | An object instance that Spring created and manages for you (see §3) |
| Bean validation (`@Valid`, `@NotNull`) | Declarative input validation — like `pydantic` field validators |
| POJO | "Plain Old Java Object" — a boring class with no framework magic, just fields |
| Boilerplate | Repetitive code Java requires that Python doesn't (getters/setters, checked exceptions) — Lombok removes most of it here |
| Bytecode | What `javac` compiles your `.java` files into; the JVM runs this, not machine code directly |
| Autowiring | Spring automatically supplying a dependency (§3) |
| Bean lifecycle | When Spring creates/destroys/wires an object — you rarely need to think about this in day-to-day work |
| `.jar` file | A zipped bundle of compiled classes — similar to a Python wheel, but it's what actually runs |
| Checked exception | An exception the compiler forces you to either handle or declare — C++/Python have no equivalent; this project mostly avoids them |
| Stereotype annotation | `@Component`, `@Service`, `@Repository`, `@Controller` — all mean "make this a bean," the different names are just documentation for humans about the class's *role* |

---

## 12. Where to go next

- **Official Spring guide**: https://spring.io/guides/gs/spring-boot — a 15-minute "hello world" if you want the framework in total isolation from this project's complexity.
- **Baeldung** (baeldung.com) is the closest thing Java has to "the good Stack Overflow answer, but as a tutorial site" — searching `"baeldung <topic>"` is usually faster than the official docs for a specific how-do-I question.
- Once comfortable with this repo's read-side (search/dashboards), a good stretch exercise is to add a *write* endpoint yourself (e.g. `POST /api/v1/employees` to hire a new employee) — you'll touch a `@Valid` request DTO, a new repository `save()` call, and a `@Transactional` service method, which covers the parts of Spring this project's current read-only scope doesn't exercise.
