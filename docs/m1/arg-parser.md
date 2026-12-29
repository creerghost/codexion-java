# ArgParser — Java Notes

## Stateless Utility Class Idiom
Java has no standalone functions outside classes. For a stateless helper class (zero instance fields):
- `private ArgParser() {}` blocks `new ArgParser()` at compile time.
- `final` on the class prevents subclassing (`Math` and `Arrays` do the same).

```java
public final class ArgParser {
    private ArgParser() {}
}
```

## `final` by Context
- On a **class**: cannot be subclassed (`extends`).
- On a **variable/field**: assigned once, cannot be reassigned (like C `const`).

## Constructing an Immutable `record`
Unlike C structs (`args->num_coders = ...`), you can't mutate a `record`'s fields after creation. Parse into local variables first, then pass all of them to `new SimulationConfig(...)`.

## Parsing Numbers & Chaining Exceptions
`Integer.parseInt` / `Long.parseLong` throw `NumberFormatException` (a subclass of `IllegalArgumentException`) on invalid or `null` input. Wrap them in `private static` helpers so:
- `try/catch` isn't repeated and parsed variables stay in outer scope (variables declared inside `try { }` are scoped to that block).
- Passing `e` chains the original cause (like Python `raise ValueError(...) from e`).

```java
private static int parseInt(String raw, String name) {
    try {
        return Integer.parseInt(raw);
    } catch (NumberFormatException e) {
        throw new IllegalArgumentException(
            name + " must be a valid integer, got: " + raw, e
        );
    }
}
```
