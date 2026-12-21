# Guarded-by Analysis

This document identifies the shared mutable fields and explains how concurrent access is protected.

| Class | Shared mutable field(s) | Guard | Why this guard is used |
|---|---|---|---|
| SynchronizedRunningTotals | `rows`, `revenue`, `byCategory` | Lock of `this` (`synchronized`) | All three fields are updated together in `add()`. Getters also use the same lock so readers see consistent data. |
| AtomicRunningTotals | `rows` | `LongAdder` | Supports thread-safe concurrent increments. |
| AtomicRunningTotals | `revenue` | `AtomicReference<BigDecimal>` | Supports atomic updates to the immutable BigDecimal value. |
| AtomicRunningTotals | `byCategory` | `ConcurrentHashMap` | Its `merge()` operation safely updates category totals concurrently. |
| SharedTotalsReportEngine | `open` | `AtomicInteger` | Tracks the number of files currently being read by worker threads. |
| SharedTotalsReportEngine | `peakOpen` | `AtomicInteger` | Atomically records the maximum number of simultaneously open files. |
| BranchLedger | `revenue` | Lock of `this` (`synchronized`) | Protects branch revenue when it is read or updated. |