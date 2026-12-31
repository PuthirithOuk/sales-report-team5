# Task 2: Waiting work, platform pool vs virtual threads

## Method
900 pages of up to 500 rows, each page read waits 20 ms. Data set `data/` (5,000 rows per branch per day), month 2026-09.
Each configuration runs in a fresh JVM: 1 warm-up run, 5 measured runs, median reported.
Latency is measured from submission. The whole set was run twice.

## Hardware
Intel Core i9-14900HX, 24 cores, 32 logical CPUs, 32 GB RAM, Windows 11 Home Single Language, JDK 25.0.4.1

## Set 1
| Model    | median ms | pages/s | p50 ms | p95 ms | CPU % |
|----------|-----------|---------|--------|--------|-------|
| pool-4   | 4882 | 184    | 2440 | 4638 | 0.5  |
| pool-16  | 1233 | 730    | 617  | 1166 | 2.2  |
| pool-64  | 327  | 2,752  | 181  | 320  | 13.6 |
| pool-256 | 105  | 8,571  | 55   | 129  | 42.5 |
| virtual  | 67   | 13,433 | 43   | 68   | 42.1 |

## Set 2
| Model    | median ms | pages/s | p50 ms | p95 ms | CPU % |
|----------|-----------|---------|--------|--------|-------|
| pool-4   | 4888 | 184    | 2445 | 4641 | 0.6  |
| pool-16  | 1242 | 725    | 626  | 1178 | 2.6  |
| pool-64  | 340  | 2,647  | 173  | 317  | 16.6 |
| pool-256 | 100  | 9,000  | 58   | 144  | 48.6 |
| virtual  | 75   | 12,000 | 48   | 92   | 53.3 |

## Throughput (1,000 pages/s, mean of the two sets)

```mermaid
xychart-beta
    title "Waiting work: throughput (1,000 pages/s)"
    x-axis ["pool-4", "pool-16", "pool-64", "pool-256", "virtual"]
    y-axis "1,000 pages/s" 0 --> 14
    bar [0.18, 0.73, 2.70, 8.79, 12.72]
```

## Pool-4 arithmetic (set 1)
- Pages per thread: 900 / 4 = 225
- W = 4882 ms / 225 = 21.7 ms per page
- Maximum throughput = 4 / W = 4 / 0.0217 s = about 184 pages/s (measured: 184)

W is a bit more than 20 ms because each task also parses and adds up its rows, and a sleeping thread does not wake up at exactly 20 ms.

## Questions
**Why is CPU utilisation so low for pool-4 (0.5 to 0.6 %)?**
Only 4 pages are in progress at once, and each thread spends most of its time blocked waiting for storage. A blocked thread uses no CPU.

**Why does virtual need far fewer platform threads than pool-256 to be faster?**
When a virtual thread waits, it unmounts from its carrier, which can then run another virtual thread. So all 900 pages can wait at the same time on a small number of carriers (32 on this machine by default). pool-256 allows only 256 pages in progress, so 900 pages need 4 rounds of waiting, at least about 80 ms, and it also has to create 256 platform threads. Virtual finished in 67 to 75 ms, compared with 100 to 105 ms for pool-256.