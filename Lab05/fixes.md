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

CPU: >>> CPU: 13th Gen Intel(R) Core(TM) i5-13420H, 8 cores, 12 logical processors (Runtime.availableProcessors() = 12) <<<, 12 hardware threads (Runtime.availableProcessors() = 12)

### Why getOrDefault + put still loses updates
With `AtomicRunningTotals` and the map updated by `getOrDefault` + `put`, rows and revenue were right, but the category totals were wrong in 20 of 20 runs (8 threads, 50 rows per file). ConcurrentHashMap makes each single call thread-safe, but `getOrDefault` and `put` are two separate calls. Two threads can both read the same old value, both add their amount, and the second `put` overwrites the first, so one update is lost. This is a check-then-act race. `merge` does the read, the add and the write as one atomic step per key, so nothing is lost. With `merge`, `LostUpdateExperiment atomic 20 8 50` prints 0 wrong and `atomicTotalsAreAlwaysRight` passes 50 runs.

### Timing (median of 5 runs after 1 warm-up, 2000 rows per file)

```
rows=179977 cores=12
impl     threads  median ms   all runs
sync           1         14   [11, 11, 14, 17, 22]
sync           2         32   [25, 30, 32, 40, 40]
sync           4         38   [34, 35, 38, 40, 41]
sync           8         32   [29, 29, 32, 32, 33]
atomic         1         19   [15, 16, 19, 21, 23]
atomic         2         29   [28, 29, 29, 30, 30]
atomic         4         36   [34, 36, 36, 36, 37]
atomic         8         44   [42, 44, 44, 44, 45]
```

### Do more threads make these totals faster?
No. For both versions, one thread is the fastest: `sync` takes 14 ms with 1 thread and 32 to 38 ms with 2 to 8 threads, and `atomic` goes from 19 ms with 1 thread up to 44 ms with 8 threads, so it keeps getting slower as threads are added. Every row updates the same few shared variables (rows, revenue, one map entry per category), so the threads spend their time waiting for each other: with `synchronized` they wait for the lock, and with atomics they retry the compare-and-swap when another thread changed the value first. This waiting is called contention, and it costs more than the parallel work saves, because the work per row (adding two numbers) is tiny. The atomic version is not faster than the lock here: with 8 threads it is slower (44 ms against 32 ms), because all threads keep retrying on the same variable. The run-to-run spread is large (for example 11 to 22 ms for `sync` with 1 thread), so small differences between the two versions should not be over-interpreted, but the trend from 1 thread to more threads is clear in every row.