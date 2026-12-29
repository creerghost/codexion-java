# SchedulerMode — Java Notes

## Visibility (`public` vs package-private)
Without `public`, a class or `enum` is **package-private** (only visible inside `package codexion`).

```java
public enum SchedulerMode {
    FIFO,
    EDF; // semicolon required when adding methods/fields
}
```

## `static` Factory Method
Like Python's `@staticmethod` (used like a `@classmethod` factory) — called on the type without an instance: `SchedulerMode.fromString("edf")`.

## `throw` & `new`
- `throw` ≈ Python's `raise` (unwinds the call stack until caught). Prefer throwing `IllegalArgumentException` on invalid input instead of returning `null`.
- `new` allocates an object on the heap and runs its constructor (like C `malloc` + init, but Java's Garbage Collector frees it automatically).

```java
if (value == null) {
    throw new IllegalArgumentException("scheduler must be \"fifo\" or \"edf\"");
}
```

## `String` Comparison & Java 21 `switch` Expression
- Never compare strings with `==` — it compares **object references**, not text. Use `.equals(...)` or `switch`.
- Arrow `switch` expressions return a value, need no `break`, and enforce exhaustiveness (`default`). Guard against `null` first (or use `case null`).

```java
return switch (value.trim().toLowerCase()) {
    case "fifo" -> FIFO;
    case "edf"  -> EDF;
    default     -> throw new IllegalArgumentException("unknown scheduler mode: " + value);
};
```
