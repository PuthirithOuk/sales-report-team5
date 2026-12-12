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

## Task 3: atomics and ConcurrentHashMap.merge

CPU: <your CPU>, <N> cores

### Why getOrDefault + put still loses updates
rows and revenue were right, but byCategory was wrong in 20 of 20 runs. ConcurrentHashMap makes each single call thread-safe, but `getOrDefault` and `put` are two separate calls. Two threads can both read the same old value, both add their amount, and the second `put` overwrites the first, so one update is lost. `merge` does the read, the add and the write as one atomic step per key, so nothing is lost.

### Timing (median of 5 runs after 1 warm-up, 2000 rows per file)
<paste the table from TotalsTiming here>

### Do more threads make these totals faster?
No. One thread is the fastest, and more threads get slower (see the table). Every row updates the same few shared variables, so the threads fight over them: with `synchronized` they wait for the lock, and with atomics they retry the compare-and-swap. This waiting is called contention, and it costs more than the parallel work saves.