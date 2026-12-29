# DongleRequest — Java Notes

## Java Generics `<T>` (vs Python Type Hints)
- Python's `list[int]` is only a hint (ignored at runtime).
- Java's `Comparator<DongleRequest>` / `PriorityQueue<DongleRequest>` is **strictly enforced by `javac` at compile time** — wrong types won't compile, and no manual casts are needed.
- Generics only accept object types (`Integer`, records, classes), not primitives (`int`).

## Method References `::` & `Comparator` Chaining
`DongleRequest::deadlineMs` is shorthand for `r -> r.deadlineMs()` (like Python's `lambda r: r.deadline_ms`).

`comparingLong(...).thenComparingInt(...)` works like Python's tuple sort key `(deadline, sequence, coderId)` without subtraction overflow bugs:

```java
return switch (mode) {
    case FIFO -> Comparator.comparingLong(DongleRequest::sequence)
        .thenComparingInt(DongleRequest::coderId);
    case EDF -> Comparator.comparingLong(DongleRequest::deadlineMs)
        .thenComparingLong(DongleRequest::sequence)
        .thenComparingInt(DongleRequest::coderId);
};
```

## Exhaustive `enum` `switch`
When switching on an `enum` (`SchedulerMode`) with all constants handled (`FIFO`, `EDF`), no `default` branch is required — if a new constant is added later, the compiler flags every incomplete `switch`.
