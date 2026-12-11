# Task 1 — See the lost update

CPU: Intel(R) Core(TM) i9-14900HX, cores: 24, logical processors: 32

## Results

Four runs of `LostUpdateExperiment unsafe` on the same month (September 2026,
seed 42, 90 files). "wrong runs" = runs whose totals differ from the one-thread
baseline. "lowest rows" = the smallest row count seen in any of the 20 runs.

| Run | threads | rows/file | wrong runs / 20 | lowest rows seen | expected rows |
|-----|---------|-----------|-----------------|------------------|---------------|
| 1   | 1       | 50        | 0               | 4500             | 4500          |
| 2   | 2       | 50        | 20              | 3412             | 4500          |
| 3   | 8       | 50        | 20              | 1136             | 4500          |
| 4   | 8       | 500       | 20              | 7523             | 44987         |

Run 1 (one thread) is correct every time: 0 wrong. Runs 2 to 4 lose updates in
every run. The more threads, the lower the row count: with 8 threads on 50 rows
per file the lowest run counted only 1136 of 4500 rows. With 500 rows per file
there are 44987 valid rows (the generator inserts about one invalid row per
10000 on purpose, and invalid rows are not counted); the lowest run counted
only 7523 of them.

## Timeline: how `rows++` loses one update

`rows++` is read → add 1 → write. Two threads interleave:

| T1 | T2 |
|----|----|
| reads `rows` = 41 | |
| | reads `rows` = 41 |
| computes 41 + 1 = 42 | |
| | computes 41 + 1 = 42 |
| writes `rows` = 42 | |
| | writes `rows` = 42 |

Two rows were counted, but the field ends at 42 instead of 43 — one update is
lost. The same read-modify-write pattern affects `revenue = revenue.add(r)` and
the `getOrDefault` + `put` pair on the category map.

## Why correct with one thread, wrong with many

With one thread every read-modify-write completes before the next call begins,
so nothing interleaves and the result is correct. With more threads each
operation is split into read, compute and write steps that can interleave, so
two threads often read the same old value and one write overwrites the other;
more threads mean more overlap windows, so more updates are lost.