# Singleton Pattern — Complete Java Notes

## 1. What is the Singleton Pattern?

The **Singleton Design Pattern** ensures that:

1. A class has **only one instance** within the relevant runtime/class-loader context.
2. That instance has a **globally accessible point of access**.

Typical usage:

```java
Singleton obj1 = Singleton.getInstance();
Singleton obj2 = Singleton.getInstance();

System.out.println(obj1 == obj2); // true
```

The important idea is not simply "make a static object."

The pattern controls **object creation** so that callers cannot freely create additional instances.

---

# 2. Why do we need Singleton?

Singleton is useful when having multiple instances would be unnecessary or undesirable.

Typical examples:

- Configuration manager
- Application-wide registry
- Cache manager
- Logger manager
- Resource manager
- Certain infrastructure/service objects
- A coordinator where exactly one shared instance is intentionally required

However, Singleton should **not** be used merely because an object is convenient to access globally.

It introduces global state and can make testing and dependency management harder.

---

# 3. Core Requirements of a Singleton

A typical Singleton implementation needs these ideas:

```text
1. Prevent outside object creation
       ↓
   private constructor

2. Store the single instance
       ↓
   static field

3. Provide controlled access
       ↓
   getInstance()

4. Ensure the instance is created safely
       ↓
   eager / lazy / JVM class initialization / enum
```

---

# 4. Eager Singleton

## Implementation

```java
public class Singleton {

    private static final Singleton INSTANCE = new Singleton();

    private Singleton() {
    }

    public static Singleton getInstance() {
        return INSTANCE;
    }
}
```

## How it works

The instance is created when the class is initialized:

```text
Singleton class initialization
          ↓
new Singleton()
          ↓
INSTANCE created
```

The object exists before `getInstance()` is called.

That is why it is called **eager initialization**.

---

## Why is the constructor private?

Without:

```java
private Singleton() {
}
```

external code could do:

```java
Singleton a = new Singleton();
Singleton b = new Singleton();
```

which violates the Singleton requirement.

A private constructor prevents normal external construction:

```java
new Singleton(); // ❌
```

---

## Why is INSTANCE static?

```java
private static final Singleton INSTANCE;
```

`static` means the reference belongs to the class rather than to individual objects.

This is necessary because we need to access the instance without already having a Singleton object.

```java
Singleton.getInstance();
```

---

## Why is INSTANCE final?

```java
private static final Singleton INSTANCE = new Singleton();
```

`final` prevents reassignment of the reference:

```java
INSTANCE = new Singleton(); // ❌
```

It helps preserve the intended single stored reference.

Important:

> `final` makes the reference non-reassignable. It does not automatically make the object itself immutable.

---

# 5. Advantages of Eager Singleton

- Very simple.
- Easy to understand.
- Thread-safe initialization through Java class initialization.
- No explicit synchronization required.
- No `null` check.
- No double-checked locking.
- No `volatile`.

# 6. Disadvantages of Eager Singleton

The main issue is **unnecessary initialization**.

If creating the Singleton is expensive:

```java
private static final ExpensiveManager INSTANCE =
        new ExpensiveManager();
```

the object is created even if the application never actually uses it.

Conceptually:

```text
Application starts
       ↓
Class initialized
       ↓
Expensive Singleton created
       ↓
Application never uses it
```

This is wasted initialization cost.

That leads us to lazy initialization.

---

# 7. Lazy Singleton

## Basic implementation

```java
public class Singleton {

    private static Singleton instance;

    private Singleton() {
    }

    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }

        return instance;
    }
}
```

## Why is it called Lazy?

The object is created only when someone asks for it.

```text
Class initialized
       ↓
instance = null

No getInstance()
       ↓
No Singleton object

getInstance()
       ↓
instance == null
       ↓
new Singleton()
```

So:

> **Eager = create when the class initializes.**
>
> **Lazy = create when the instance is actually requested.**

---

# 8. Problem with Basic Lazy Singleton

The basic lazy implementation is **not thread-safe**.

Consider two threads:

```text
Thread 1                    Thread 2

instance == null?           instance == null?
      ↓                            ↓
     true                         true
      ↓                            ↓
new Singleton()              new Singleton()
```

Both threads can observe `null` and create different objects.

Result:

```text
Thread 1 → Singleton #1
Thread 2 → Singleton #2
```

This breaks the Singleton guarantee.

---

# 9. Synchronized Singleton

To solve the race condition, synchronization can be used.

## Synchronized method

```java
public class Singleton {

    private static Singleton instance;

    private Singleton() {
    }

    public static synchronized Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }

        return instance;
    }
}
```

## What does synchronized mean here?

For a `static synchronized` method, the lock is associated with the class-level monitor.

Conceptually:

```text
Thread 1
   ↓
acquire class lock
   ↓
execute getInstance()
   ↓
release lock

Thread 2
   ↓
waits
   ↓
acquires lock
   ↓
execute getInstance()
```

Only one thread at a time can execute that synchronized method using the same lock.

---

# 10. Why Synchronized Solves the Race Condition

Suppose both threads start while `instance == null`.

```text
Thread 1                    Thread 2

gets lock
   ↓
instance == null
   ↓
create object
   ↓
release lock
                             ↓
                         gets lock
                             ↓
                      instance == null?
                             ↓
                            NO
                             ↓
                      returns same object
```

Only one thread gets the opportunity to execute the critical section at a time.

Therefore only one thread creates the object.

---

# 11. Problem with Synchronized Method

The synchronized method is correct, but synchronization happens on **every call**.

After the Singleton has already been created:

```text
instance → Singleton #1
```

we still do:

```text
getInstance()
     ↓
acquire lock
     ↓
check instance
     ↓
return instance
     ↓
release lock
```

The object no longer needs protection during creation because creation has already happened.

This can introduce unnecessary synchronization overhead, especially when `getInstance()` is called frequently.

This motivates **double-checked locking**.

---

# 12. Double-Checked Locking

## Basic idea

Check once before acquiring the lock.

If the object doesn't exist, acquire the lock.

Then check again after acquiring the lock.

```java
public class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

    public static Singleton getInstance() {

        if (instance == null) {

            synchronized (Singleton.class) {

                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }

        return instance;
    }
}
```

---

# 13. Why are there TWO checks?

## First check

```java
if (instance == null)
```

This avoids synchronization after the object has already been initialized.

If:

```text
instance → Singleton #1
```

then:

```text
getInstance()
     ↓
instance == null?
     ↓
NO
     ↓
return instance
```

No lock is acquired.

---

## Second check

```java
synchronized (Singleton.class) {
    if (instance == null) {
        instance = new Singleton();
    }
}
```

The second check is necessary because multiple threads can pass the first check before one of them gets the lock.

Example:

```text
Thread 1                    Thread 2

first check → true          first check → true
      ↓                           ↓
gets lock                    waits
      ↓
creates object
      ↓
releases lock
                              ↓
                           gets lock
                              ↓
                       second check → false
                              ↓
                       returns existing object
```

Without the second check, Thread 2 could create another object after Thread 1 had already created the Singleton.

---

# 14. Why `volatile` is Required in Double-Checked Locking

The field is declared:

```java
private static volatile Singleton instance;
```

`volatile` is important because object creation is not conceptually one indivisible operation.

Conceptually:

```java
instance = new Singleton();
```

involves:

1. Allocate memory.
2. Initialize the object.
3. Assign the reference.

Without appropriate memory semantics, instruction reordering and visibility issues can cause another thread to observe an incompletely published object.

`volatile` provides the necessary visibility and ordering guarantees for this pattern in Java.

A useful interview explanation:

> `volatile` prevents unsafe publication/reordering problems and ensures threads see the correctly initialized reference.

Do not describe `volatile` simply as "it makes Singleton thread-safe." The synchronization and `volatile` work together for double-checked locking.

---

# 15. Double-Checked Locking: Pros and Cons

## Pros

- Lazy initialization.
- Thread-safe when implemented correctly.
- Avoids synchronization after initialization.
- Efficient for repeated `getInstance()` calls.

## Cons

- More complicated.
- Easy to implement incorrectly.
- Requires `volatile`.
- More difficult to explain and maintain than simpler alternatives.

---

# 16. Bill Pugh Singleton

Bill Pugh's approach uses a **static nested helper class**.

```java
public class Singleton {

    private Singleton() {
    }

    private static class SingletonHelper {

        private static final Singleton INSTANCE =
                new Singleton();
    }

    public static Singleton getInstance() {
        return SingletonHelper.INSTANCE;
    }
}
```

This is one of the most important Java Singleton implementations to know.

---

# 17. The Core Idea Behind Bill Pugh

Instead of manually synchronizing access, Bill Pugh relies on Java's **class initialization guarantees**.

The outer class can be initialized without initializing the helper class.

Initially:

```text
Singleton initialized
       ↓
SingletonHelper not initialized
       ↓
Singleton INSTANCE not created
```

Later:

```java
Singleton.getInstance();
```

accesses:

```java
SingletonHelper.INSTANCE
```

That causes the helper class to be initialized:

```text
SingletonHelper initialization
          ↓
INSTANCE = new Singleton()
          ↓
Singleton created
```

Therefore we get lazy initialization.

---

# 18. Why is SingletonHelper `static`?

This is a **static nested class**:

```java
private static class SingletonHelper
```

It does not require an instance of `Singleton`.

This is important because the Singleton object does not exist yet.

If the helper were a non-static inner class:

```java
private class SingletonHelper
```

it would be associated with a Singleton instance.

That creates a problem:

```text
Need Singleton to create Helper
        ↓
Need Helper to create Singleton
        ↓
Circular dependency
```

A static nested class avoids this.

---

# 19. Inner Class vs Static Nested Class

Technically:

```java
class Outer {
    class Inner {}
}
```

is a **non-static inner class**.

It is associated with an outer object.

Example:

```java
Outer outer = new Outer();
Outer.Inner inner = outer.new Inner();
```

Whereas:

```java
class Outer {
    static class Nested {}
}
```

is a **static nested class**.

It does not require an outer object:

```java
Outer.Nested nested = new Outer.Nested();
```

For Bill Pugh, we want the second form.

---

# 20. Bill Pugh vs Double-Checked Locking

| Feature | Double-Checked Locking | Bill Pugh |
|---|---|---|
| Lazy | Yes | Yes |
| Thread-safe | Yes | Yes |
| Explicit `synchronized` | Yes | No |
| `volatile` | Yes | No |
| Double null check | Yes | No |
| Complexity | Medium | Low |
| Relies on JVM class initialization | Not as the main mechanism | Yes |

A major practical advantage of Bill Pugh:

> It achieves lazy, thread-safe initialization without manually implementing locking.

---

# 21. Enum Singleton

The simplest enum Singleton is:

```java
public enum Singleton {
    INSTANCE;

    public void doSomething() {
        System.out.println("Doing something");
    }
}
```

Usage:

```java
Singleton.INSTANCE.doSomething();
```

There is no `getInstance()` method.

---

# 22. Why Does Enum Give Singleton Behavior?

Each enum constant is created once as part of enum initialization.

```java
public enum Singleton {
    INSTANCE;
}
```

There is one enum constant:

```text
Singleton
    ↓
INSTANCE
```

Normal code cannot do:

```java
new Singleton(); // ❌
```

Enum construction is controlled by the Java language/JVM.

Therefore the enum constant provides the single instance.

---

# 23. Is Enum Singleton Lazy?

This needs precise terminology.

An enum Singleton is **not lazy in the same sense as Bill Pugh**.

The enum constant is initialized when the enum class is initialized.

Conceptually:

```text
Enum class initialization
        ↓
INSTANCE created
```

However, the JVM does not initialize every class in the application at startup.

If the enum is never actively used, its initialization does not need to happen.

So there is a distinction:

> Enum initialization happens when the enum class is initialized, and enum constants are created during that initialization.

Bill Pugh can defer the Singleton object further:

```text
Singleton class initialized
        ↓
Holder not initialized
        ↓
Singleton object not created

getInstance()
        ↓
Holder initialized
        ↓
Singleton created
```

Therefore:

- **Enum:** eager relative to enum-class initialization.
- **Bill Pugh:** uses a separate helper class to defer the Singleton object until the helper is initialized.

Do not simply label enum Singleton as "lazy" without explaining this distinction.

---

# 24. Why is Enum Singleton Popular?

Enum Singleton has several strong properties.

### 1. Simplicity

```java
public enum Singleton {
    INSTANCE;
}
```

No manual:

- constructor control
- static instance field
- synchronization
- double checking
- volatile

### 2. Thread-safe initialization

Java handles enum initialization safely.

### 3. Serialization safety

Normal Serializable Singleton implementations can require special handling such as `readResolve()` to preserve the Singleton identity during deserialization.

Enums have special serialization semantics: deserialization resolves to the existing enum constant rather than creating a separate enum instance.

### 4. Strong protection against normal reflective construction

Enum construction is specially handled by Java, and normal reflection cannot simply invoke an enum constructor to create another enum constant.

---

# 25. Enum Singleton Limitations

Enums are not automatically the answer to every Singleton use case.

### Cannot extend another class

All enums implicitly extend:

```java
java.lang.Enum
```

so they cannot extend another application class.

### Different design semantics

An enum represents a fixed set of constants.

Using an enum just because it is a convenient Singleton mechanism may be less appropriate if the type conceptually should be a normal class.

### Serialization/integration considerations

Although enum serialization is robust, some frameworks or designs may expect a normal class and may not fit naturally with an enum.

---

# 26. Singleton Comparison

| Implementation | Lazy? | Thread-safe? | Explicit synchronization? | `volatile`? | Main idea |
|---|---:|---:|---:|---:|---|
| Eager | No | Yes | No | No | Create during class initialization |
| Basic Lazy | Yes | No | No | No | Create on first request |
| Synchronized Method | Yes | Yes | Yes | No | Lock every call |
| Double-Checked Locking | Yes | Yes | Yes | Yes | Lock only during initialization |
| Bill Pugh | Yes | Yes | No | No | Use class initialization |
| Enum | Not lazy in the Bill Pugh sense | Yes | No | No | JVM-managed enum constant |

---

# 27. Singleton Evolution — The Important Story

Do not memorize the implementations independently.

Understand the evolution.

```text
EAGER
  ↓
Simple and thread-safe
  ↓
Problem: unnecessary creation

LAZY
  ↓
Create only when needed
  ↓
Problem: race condition

SYNCHRONIZED
  ↓
Fix race condition
  ↓
Problem: synchronization on every call

DOUBLE-CHECKED LOCKING
  ↓
Avoid lock after initialization
  ↓
Requires volatile + careful implementation

BILL PUGH
  ↓
Let Java class initialization handle
lazy + thread-safe creation

ENUM
  ↓
Let Java's enum mechanism handle
unique instance + initialization +
serialization guarantees
```

This evolution is much more valuable in an interview than memorizing six code snippets.

---

# 28. Common Interview Questions — Singleton

## Q1. Why is the Singleton constructor private?

To prevent external code from creating instances using `new`.

---

## Q2. Why is the instance static?

Because we need one class-level instance that can be accessed without creating an object first.

---

## Q3. Why is `getInstance()` static?

Because callers need to access the Singleton without already having a Singleton instance.

```java
Singleton.getInstance();
```

---

## Q4. Is a basic Lazy Singleton thread-safe?

No.

```java
if (instance == null) {
    instance = new Singleton();
}
```

Two threads can both observe `null`.

---

## Q5. Why use synchronized?

To ensure only one thread at a time enters the critical section guarded by the same lock.

---

## Q6. Why not synchronize the whole method forever?

It is correct, but every invocation pays the synchronization cost, even after the Singleton has already been initialized.

---

## Q7. Why are there two `instance == null` checks?

First check:

```java
if (instance == null)
```

avoids locking when already initialized.

Second check:

```java
synchronized (...) {
    if (instance == null) {
        ...
    }
}
```

prevents multiple threads that already passed the first check from creating multiple instances.

---

## Q8. Why is `volatile` needed in double-checked locking?

To provide the required visibility and ordering guarantees and prevent unsafe publication/reordering of the Singleton reference.

---

## Q9. Why is Bill Pugh thread-safe?

Because it relies on Java's thread-safe class initialization semantics for the static nested helper class.

---

## Q10. Why does Bill Pugh use a static nested class?

Because the helper must be usable without first creating the Singleton.

---

## Q11. Is an enum Singleton lazy?

Not in the same sense as Bill Pugh.

The enum constant is created during enum-class initialization. The enum class itself is initialized when required by Java.

---

## Q12. Which Singleton implementation is best?

There is no universal answer.

Common practical choices:

- **Enum** — excellent when an enum naturally fits the design and you want strong built-in Singleton/serialization guarantees.
- **Bill Pugh** — excellent normal-class implementation with lazy initialization and no explicit synchronization.
- **Eager** — excellent when the object is cheap and definitely needed.
- **Double-checked locking** — useful to understand and valid when carefully implemented, but often unnecessary compared with simpler approaches.

---

# 29. Important Singleton Problems Beyond the Basic Pattern

A strong interview answer should mention that Singleton is not magic.

Potential ways to complicate/break Singleton semantics include:

- Multiple class loaders
- Reflection
- Serialization/deserialization
- Cloning
- Dependency injection frameworks
- Multiple application contexts
- Distributed systems

---

# 30. Singleton and Class Loaders

"Only one instance" is not necessarily a universal statement across an entire JVM process.

Singleton identity is generally tied to the **class definition loaded by a particular class loader**.

Conceptually:

```text
ClassLoader A
    ↓
Singleton.class
    ↓
Singleton instance #1

ClassLoader B
    ↓
Singleton.class
    ↓
Singleton instance #2
```

Therefore:

> A Singleton is typically one instance per relevant class-loader/class definition context, not necessarily one physical object across every class loader in existence.

This is an advanced interview point.

---

# 31. Singleton and Serialization

A normal Singleton can lose its identity during deserialization if implemented incorrectly.

Example:

```java
Singleton original = Singleton.getInstance();
```

After serialization and deserialization, you must ensure:

```java
deserialized == Singleton.getInstance()
```

For a conventional Serializable Singleton, `readResolve()` is commonly used:

```java
private Object readResolve() {
    return INSTANCE;
}
```

Enum Singleton avoids this particular problem through Java's special enum serialization behavior.

---

# 32. Singleton and Cloning

If a Singleton implements `Cloneable`, cloning can potentially produce another object unless cloning is prevented/controlled.

A Singleton should generally avoid exposing cloning that could violate its identity guarantee.

---

# 33. Singleton and Dependency Injection

Singleton and dependency injection are related but not identical concepts.

A DI framework can manage a bean with singleton scope.

That does not mean:

```text
"Singleton pattern == DI singleton scope"
```

The framework is managing the lifecycle and scope for you.

For example, Spring's singleton scope means one bean instance per Spring application context, not necessarily one object across every JVM/class loader/context.

---

# 34. Singleton Pros

## Advantages

### Controlled instance creation

You decide exactly how the instance is created.

### Shared access

All callers can obtain the same instance.

### Resource management

Can be useful for expensive shared resources.

### Lazy initialization

Some implementations allow creation only when needed.

### Thread safety

Can be achieved using:

- class initialization
- synchronized access
- double-checked locking
- enum semantics

---

# 35. Singleton Cons

Singleton is often criticized because it can become global state.

### 1. Hidden dependencies

Instead of:

```java
Service service = new Service(config);
```

code may silently call:

```java
Singleton.getInstance();
```

Dependencies become less obvious.

### 2. Testing difficulties

Tests may share the same Singleton state.

This can lead to:

```text
Test A changes Singleton state
       ↓
Test B runs
       ↓
Test B sees modified state
```

### 3. Global mutable state

A mutable Singleton can behave similarly to a global variable.

### 4. Tight coupling

Classes become directly coupled to the Singleton implementation.

### 5. Lifecycle complexity

Resetting/replacing a Singleton for tests or different environments can be awkward.

### 6. Concurrency complexity

Poorly implemented lazy Singletons can introduce race conditions.

### 7. Multiple class loaders

You can potentially have multiple Singleton instances across different class-loader contexts.

---

# 36. Singleton vs Static Utility Class

These are not the same.

## Utility class

```java
public final class MathUtils {

    private MathUtils() {
    }

    public static int add(int a, int b) {
        return a + b;
    }
}
```

There is no object intended to represent the utility.

You call:

```java
MathUtils.add(2, 3);
```

## Singleton

```java
Singleton.getInstance().doSomething();
```

There is an actual object with:

- identity
- instance state
- instance methods
- potentially implemented interfaces

A Singleton can be passed around as an object.

---

# 37. Singleton vs Immutable Object

These concepts solve different problems.

### Singleton

Controls **how many instances exist**.

```text
Only one instance
```

### Immutable class

Controls **whether an object's state can change**.

```text
Object state cannot change after construction
```

They can be combined, but they are not the same concept.

---

# 38. Immutable Class — Core Notes

An immutable class is a class whose object's observable state cannot change after construction.

Typical rules:

```text
1. Make class final
2. Make fields private
3. Make fields final
4. Initialize state in constructor
5. Do not provide setters
6. Do not expose mutable internal objects
7. Use defensive copies when necessary
8. Methods should not mutate object state
```

Example:

```java
public final class Person {

    private final String name;
    private final int age;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }
}
```

To represent a different state:

```java
Person p1 = new Person("Shivam", 25);
Person p2 = new Person("Shivam", 26);
```

rather than modifying `p1`.

---

# 39. Important Immutable-Class Trap: `final` Does Not Mean Immutable

This is a common interview question.

```java
private final List<String> hobbies;
```

`final` means:

```text
hobbies reference cannot point to another List
```

It does NOT mean:

```text
the List contents cannot change
```

For example:

```java
private final List<String> hobbies = new ArrayList<>();

hobbies.add("Gaming"); // still possible internally
```

If a getter exposes the list:

```java
public List<String> getHobbies() {
    return hobbies;
}
```

external code can mutate the internal state:

```java
person.getHobbies().add("Gaming");
```

For an immutable class, use defensive copying or an appropriate unmodifiable representation.

Constructor:

```java
this.hobbies = new ArrayList<>(hobbies);
```

Getter:

```java
return new ArrayList<>(hobbies);
```

or an appropriate unmodifiable copy/view depending on the design.

---

# 40. Why Immutable Objects Help with Threads

Immutable objects cannot have their state changed after construction.

Therefore multiple threads can safely read the same immutable object without synchronization for protecting mutations.

```text
          Immutable Object
         /       |       \
        ↓        ↓        ↓
    Thread 1  Thread 2  Thread 3
      read      read      read
```

There is no concurrent mutation to protect.

Important:

> Immutable objects are thread-safe by design for their immutable state, but that does not mean every object containing an immutable reference is automatically thread-safe.

---

# 41. Singleton vs Immutable Class — Interview Comparison

| Concept | Singleton | Immutable |
|---|---|---|
| Main goal | One instance | Unchangeable state |
| Controls creation | Yes | Not necessarily |
| Controls mutation | Not necessarily | Yes |
| Thread safety | Must be designed | Naturally easier |
| Can have many instances? | Usually no | Yes |
| Example | Configuration manager | `String` |

`String` is a classic example of an immutable Java class.

---

# 42. Interview Mental Model

When you see a Singleton question, think in this order:

```text
1. How is object creation prevented?
        ↓
   private constructor

2. Where is the instance stored?
        ↓
   static field / enum constant

3. When is it created?
        ↓
   eager / lazy

4. Is it thread-safe?
        ↓
   synchronization / class initialization / enum

5. Is synchronization happening unnecessarily?
        ↓
   double-checked locking / Bill Pugh

6. Can serialization/cloning/reflection break it?
        ↓
   consider those edge cases

7. Is Singleton even the right design?
        ↓
   consider DI / normal object lifecycle
```

---

# 43. Best Short Interview Answer

If asked:

**"Explain Singleton in Java."**

A strong concise answer:

> Singleton is a creational design pattern that restricts a class to a single instance and provides a controlled access point to it. A typical implementation uses a private constructor, a static instance, and a static accessor. The implementation must also consider thread safety and initialization strategy. In Java, common approaches include eager initialization, synchronized lazy initialization, double-checked locking with `volatile`, Bill Pugh's static-holder approach, and enum Singleton. For many cases, enum or Bill Pugh provides a simpler and safer implementation than manually managing synchronization.

---

# 44. One-Page Revision

```text
SINGLETON
─────────
Goal:
One instance + controlled access.

Basic ingredients:
private constructor
static instance
static accessor

EAGER
─────
static final INSTANCE = new Singleton();

Pros:
simple
thread-safe initialization

Con:
object created during class initialization even if never needed

LAZY
────
if (instance == null)
    instance = new Singleton();

Pros:
created only when requested

Con:
not thread-safe

SYNCHRONIZED
────────────
public static synchronized getInstance()

Pros:
thread-safe
lazy

Con:
lock on every call

DOUBLE-CHECKED LOCKING
──────────────────────
if (instance == null) {
    synchronized (...) {
        if (instance == null)
            instance = new Singleton();
    }
}

Needs:
volatile

Pros:
lazy
thread-safe
no locking after initialization

Con:
more complex

BILL PUGH
─────────
static class Holder {
    static final Singleton INSTANCE = new Singleton();
}

getInstance() {
    return Holder.INSTANCE;
}

Uses:
Java class initialization

Pros:
lazy
thread-safe
simple
no explicit synchronized
no volatile

ENUM
────
enum Singleton {
    INSTANCE
}

Pros:
very simple
thread-safe initialization
strong serialization behavior
strong protection against ordinary reflective construction

Important:
enum constant is created during enum-class initialization.
Not lazy in exactly the same sense as Bill Pugh.

IMMUTABLE
─────────
Goal:
object state cannot change after construction.

Rules:
final class
private fields
final fields
constructor initialization
no setters
defensive copies for mutable fields

TRAP:
final reference != immutable object
```

---

# 45. Final Takeaway

The most important thing is **understanding the evolution**, not memorizing code:

```text
Eager
  ↓
unnecessary initialization

Lazy
  ↓
race condition

Synchronized
  ↓
correct but locks every call

Double-Checked Locking
  ↓
efficient but complex
+ volatile

Bill Pugh
  ↓
use Java class initialization
instead of manually managing locks

Enum
  ↓
use Java's enum guarantees
for uniqueness, initialization,
and serialization
```

If you understand **why we moved from one implementation to the next**, you can explain Singleton confidently in an interview rather than simply reproducing a code snippet.
