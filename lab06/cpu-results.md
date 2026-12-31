# Task 3: Computing Work — Pool Size Benchmark

## Method

I benchmarked monthly report generation for `2026-09` using the `data-big` dataset.

- Each configuration was executed 6 times.
- The first run was used as a warm-up.
- The median of the remaining 5 runs was recorded.
- `ReportCheck.requireSameTotals()` checked each generated report against the sequential report.
- The benchmark was executed twice to compare the results.

## Hardware and environment

- CPU: 12th Gen Intel(R) Core(TM) i5-12500H
- Physical cores: 12
- Logical CPUs: 16
- Operating system: Windows
- Java: JDK 25

## Benchmark results — Run 1

| Engine | Median (ms) | Speed-up | CPU % |
|---|---:|---:|---:|
| pool-1 | 1541 | 1.00x | 13.3 |
| pool-2 | 1267 | 1.22x | 21.8 |
| pool-4 | 935 | 1.65x | 34.2 |
| pool-8 | 733 | 2.10x | 53.3 |
| pool-16 | 728 | 2.12x | 66.6 |
| pool-32 | 810 | 1.90x | 68.4 |
| pool-128 | 869 | 1.77x | 64.6 |
| virtual | 807 | 1.91x | 65.3 |

## Benchmark results — Run 2

| Engine | Median (ms) | Speed-up | CPU % |
|---|---:|---:|---:|
| pool-1 | 1279 | 1.00x | 14.2 |
| pool-2 | 825 | 1.55x | 23.3 |
| pool-4 | 787 | 1.63x | 36.3 |
| pool-8 | 664 | 1.93x | 57.3 |
| pool-16 | 742 | 1.72x | 78.1 |
| pool-32 | 755 | 1.69x | 77.1 |
| pool-128 | 807 | 1.58x | 72.4 |
| virtual | 800 | 1.60x | 74.0 |

## Speed-up chart

The chart compares Run 1 and Run 2 with the ideal speed-up line. The ideal line assumes speed-up scales with the number of physical cores, up to 12, and then stays at 12.

```mermaid
xychart-beta
    title "Measured and Ideal Speed-up"
    x-axis ["1", "2", "4", "8", "16", "32", "128", "Virtual"]
    y-axis "Speed-up" 0 --> 12
    bar [1.00, 1.22, 1.65, 2.10, 2.12, 1.90, 1.77, 1.91]
    line [1.00, 1.55, 1.63, 1.93, 1.72, 1.69, 1.58, 1.60]
    line [1, 2, 4, 8, 12, 12, 12, 12]
```

## Questions

### (a) From which pool size does speed-up stop growing?

Speed-up stops growing consistently after around 8 threads. In Run 1, pool-16 is slightly faster than pool-8, but Run 2 shows that pool-8 is faster than pool-16. Increasing the pool to 32 or 128 threads makes performance worse in both runs compared with the best result.

### (b) Why is speed-up far below ideal even though CPU usage is 50–78%?

Speed-up is limited by several factors. Garbage collection also consumes CPU time. Threads compete for shared resources such as memory bandwidth. Some parts of the program cannot be parallelized, which is explained by Amdahl's law. Too many threads also create scheduling and coordination overhead.

### (c) Do virtual threads help here? Why or why not?

Virtual threads do not significantly improve this workload. Report generation is CPU-intensive, so it needs processing capacity rather than many threads waiting for I/O. Virtual threads are more useful for I/O-intensive workloads, such as network requests and database queries.

## Decision

For computing work on our machine, we choose a pool of **8 threads**, because it provides consistently good performance in both benchmark runs. Increasing the pool size beyond 8 does not provide a reliable speed-up and can make execution slower.
