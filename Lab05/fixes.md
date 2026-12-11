# Task 2 & 3 — Fixes and Timing

## Task 2: Synchronized

### Expected Result
Running `LostUpdateExperiment sync 20 8 50` prints `0 wrong, 0 hangs, lowest rows 4500 of 4500`.
`RunningTotalsTest` passes 50 runs with 8 threads.

### Experiment 1: The wrong lock
**Result:** 20 of 20 runs wrong, lowest rows 1126.
**Reason:** Using `synchronized (new Object())` creates a brand new lock for every single call to `add()`. Because every thread gets a different lock, no thread actually waits for another, and the critical section is not mutually exclusive. Every thread must use the *same* lock object (like `this`) for synchronization to work.

### Experiment 2: Volatile
**Result:** 20 of 20 runs wrong, lowest rows 2157.
**Reason:** `volatile` only guarantees visibility (that a thread will read the latest value from main memory), but it does not make compound operations like `rows++` or `revenue = revenue.add(r)` atomic. Two threads can still read the same value, add to it, and overwrite each other.

### Why is `t.revenue()` computed before the synchronized block?
`t.revenue()` only reads data from the passed `SaleTransaction` object `t`, which is local to that thread and never shared. Moving it outside the lock keeps the critical section as short as possible, reducing contention and preventing other threads from waiting longer than necessary.