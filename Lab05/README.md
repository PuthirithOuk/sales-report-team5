# Lab 05 – Sales Report Concurrency

## Overview

This lab explores Java concurrency, shared mutable state, thread safety, deadlocks, and synchronization.

## Lab files

| Path | Task | Purpose |
|---|---|---|
| `src/main/java/edu/itc/salesreport/engine/UnsafeRunningTotals.java` | Task 1 | Demonstrates race conditions in shared totals. |
| `src/main/java/edu/itc/salesreport/engine/SynchronizedRunningTotals.java` | Task 2 | Protects shared totals using synchronized access. |
| `src/main/java/edu/itc/salesreport/engine/AtomicRunningTotals.java` | Task 3 | Uses atomic and concurrent data structures for thread safety. |
| `src/main/java/edu/itc/salesreport/engine/SharedTotalsReportEngine.java` | Task 4 | Processes report files concurrently while sharing branch totals. |
| `src/main/java/edu/itc/salesreport/engine/BranchLedger.java` | Task 5 | Stores branch revenue and protects it with synchronization. |
| `src/main/java/edu/itc/salesreport/engine/RevenueCorrections.java` | Task 5 | Demonstrates deadlock and fixes it using consistent lock ordering. |
| `src/main/java/edu/itc/salesreport/engine/DeadlockDemo.java` | Task 5 | Runs the broken and fixed revenue correction demonstrations. |
| `src/test/java/edu/itc/salesreport/engine/RunningTotalsTest.java` | Tasks 2–3 | Tests running totals implementations. |
| `src/test/java/edu/itc/salesreport/engine/SharedTotalsReportEngineTest.java` | Task 4 | Tests the shared totals report engine. |
| `lab05/engine.md` | Task 4 | Documents the shared totals report engine. |
| `lab05/fixes.md` | Task 3 | Documents concurrency fixes. |
| `lab05/lost-update.md` | Earlier task | Documents the lost-update experiment. |
| `lab05/deadlock-dump.txt` | Task 5 | Contains the JVM thread dump showing the deadlock. |
| `lab05/deadlock.md` | Task 5 | Explains the deadlock and its solution. |
| `lab05/guarded-by.md` | Task 5 | Documents shared mutable fields and their synchronization guards. |

## Earlier work reused

This lab builds on the existing sales-report project and its earlier concurrency work.

- Task 4 baseline: commit `da2359b` (`lab05: task 4, SharedTotalsReportEngine + stress test`).
- Existing project history includes the `lab-02-final` tag.
- Existing report engines, parsing, transaction models, and running totals are reused rather than rebuilt.

## Change log

| Date | Author | Changes |
|---|---|---|
| 2026-12-21 | Student | Added BranchLedger, RevenueCorrections, and DeadlockDemo; reproduced the deadlock, captured the thread dump, and implemented consistent lock ordering to fix it. |