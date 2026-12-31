# Task 1: Processes and threads

## Hardware
| CPU | Cores | Logical CPUs | RAM | OS | JDK |
|-----|-------|--------------|-----|----|-----|
| Intel Core i9-14900HX | 24 | 32 | 32 GB | Windows 11 Home Single Language | 25.0.4.1 LTS |

## Measurements (data-big, 60 s per mode)
| View (during a run)             | pool         | virtual       |
|---------------------------------|--------------|---------------|
| pid / parent pid                | 9128 / 35408 | 28868 / 14432 |
| Java threads after a run / peak | 7 (typical) / 39 | 40 / 40   |
| jcmd Thread.print entries       | 75           | 73            |
| OS threads                      | 77           | 84            |
| Memory, working set (MB)        | 6647         | 7259          |
| CPU %                           | 58.3         | 59.1          |
| CPU time used (ms)              | 1,150,078    | 1,190,046     |

OS threads, memory and CPU % are single readings taken with PowerShell (Get-Process) during the run.

## Threads by kind (jcmd Thread.print)
| Kind | pool | virtual |
|------|------|---------|
| pool-N-thread-N (ours) | 32 | 0 |
| main (ours) | 1 | 1 |
| ForkJoinPool carriers | 0 | 32 |
| GC threads (23 GC Thread + 4 G1 threads) | 27 | 27 |
| JIT compiler threads (C1/C2) | 5 | 2 |
| Other JVM threads | 10 | 11 |
| **Total** | **75** | **73** |

In virtual mode there are 32 carriers, one per logical CPU. They stay alive between runs, so the Java thread count stays at 40. Pool mode closes its pool after each run, so the count usually drops to 7. Virtual mode also has a JDK helper thread, VirtualThread-unblocker.

## Questions
**(a) Why does the OS show more threads than "java threads"?**
"java threads" comes from ThreadMXBean, which counts live Java platform threads. The OS counts every native thread in the process, including the GC threads (GC Thread#N and the G1 threads), the JIT compiler threads (C1/C2 CompilerThread) and the VM thread. The "java threads" value is also printed after a run, when the pool is already closed.

**(b) Which threads are yours?**
In pool mode: `main` and the 32 `pool-N-thread-N` workers. In virtual mode: `main` and the virtual threads that run our tasks. Those virtual threads are not listed by Thread.print; the 32 ForkJoinPool carriers that run them are managed by the JDK. The GC, JIT compiler and other service threads belong to the JVM.

**(c) Why is "CPU time used" much larger than the wall time?**
CPU time is added up over all threads. Pool mode used about 1,150 s of CPU time in about 60 s of wall time, so on average about 19 logical CPUs were busy. Virtual mode used about 1,190 s, or about 20 logical CPUs. Our worker threads and the GC threads run in parallel.