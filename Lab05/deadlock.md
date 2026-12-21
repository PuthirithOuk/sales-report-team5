# Deadlock Analysis

## 1. Evidence

I reproduced the deadlock by running:

```bash
java -cp target/classes edu.itc.salesreport.engine.DeadlockDemo broken
```

I captured the thread dump using:

```bash
jcmd <PID> Thread.print > lab05/deadlock-dump.txt
```

The dump reports:

```text
Found one Java-level deadlock:
Found 1 deadlock.
```

## 2. Thread analysis

### Thread 1: clerk-PNH-to-REP

- **State:** BLOCKED (waiting to acquire a monitor lock).
- **Lock held:** `0x000000008d922350`, the PNH BranchLedger lock.
- **Lock waiting for:** `0x000000008d640718`, the REP BranchLedger lock.
- **Source location:** `RevenueCorrections.java:17`.
- **Caller:** `DeadlockDemo.java:19`.

This thread holds the PNH lock but cannot acquire the REP lock because the other clerk is holding it.

### Thread 2: clerk-REP-to-PNH

- **State:** BLOCKED (waiting to acquire a monitor lock).
- **Lock held:** `0x000000008d640718`, the REP BranchLedger lock.
- **Lock waiting for:** `0x000000008d922350`, the PNH BranchLedger lock.
- **Source location:** `RevenueCorrections.java:17`.
- **Caller:** `DeadlockDemo.java:28`.

This thread holds the REP lock but cannot acquire the PNH lock because the first clerk is holding it.

## 3. Why the deadlock happens

The two threads acquire locks in opposite orders:

- `clerk-PNH-to-REP` locks PNH first, then tries to lock REP.
- `clerk-REP-to-PNH` locks REP first, then tries to lock PNH.

This creates a circular wait. Neither thread can continue because each is waiting for a lock held by the other.

## 4. Solution

I fixed the deadlock by enforcing a global lock ordering based on the branch code.

The branch with the smaller code is always locked first, followed by the branch with the larger code.

Therefore, both clerks acquire locks in the same order, preventing circular wait and resolving the deadlock.