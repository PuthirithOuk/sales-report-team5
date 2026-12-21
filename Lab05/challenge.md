# Lab-05 Extra Challenge: Bounded Buffers

## 1. BoundedBuffer using wait/notifyAll

Implemented `BoundedBuffer<T>` using:
- `ArrayDeque<T>` to store items.
- `synchronized` methods to protect shared data.
- `wait()` when the buffer is full or empty.
- `notifyAll()` when an item is added or removed.

### Why use while instead of if?

A thread can wake up even when the condition it was waiting for is still true. This can happen because of spurious wakeups or because another thread changes the buffer before the awakened thread reacquires the lock.

Using `while` checks the condition again before accessing the buffer. This prevents adding to a full buffer or removing from an empty buffer.

### Why use notifyAll instead of notify?

Both producers and consumers wait on the same object's monitor. `notify()` may wake a thread that cannot make progress. For example, it may wake another producer while the buffer is still full.

`notifyAll()` wakes all waiting threads. They compete to reacquire the monitor and recheck their conditions. Threads that still cannot proceed return to waiting.

## 2. Producer-Consumer Report Engine

Implemented `ProducerConsumerReportEngine` using `BoundedBuffer`.

- The main thread produces CSV file tasks.
- Consumer threads process the files.
- Each consumer creates its own `BranchAccumulator`.
- One poison pill is sent to each consumer to stop it.
- Results are merged after all consumers finish.
- The final report is assembled using `ReportAssembler`.

The producer-consumer report was compared against `SequentialReportEngine` using multiple consumer counts and buffer capacities.

## 3. ConditionBuffer using ReentrantLock and Condition

Implemented `ConditionBuffer<T>` using:
- `ReentrantLock` to protect the buffer.
- `notFull` condition for producers.
- `notEmpty` condition for consumers.
- `await()` to wait for a condition.
- `signal()` to wake a thread waiting on the corresponding condition.

### Why is signal enough in this version?

Unlike the first implementation, this version uses separate conditions.

- After adding an item, `notEmpty.signal()` wakes one waiting consumer.
- After removing an item, `notFull.signal()` wakes one waiting producer.

The signal targets the correct group of waiting threads, so waking every thread is unnecessary.

## 4. Stress Testing

Both buffer implementations were tested with:
- 4 producers.
- 4 consumers.
- 25,000 items per producer.
- Buffer capacity of 16.
- One poison pill per consumer.
- 10 repeated test executions.
- A 20-second timeout per execution.

The tests verify that every unique item is received exactly once.

## 5. Conclusion

The challenge demonstrates two ways to implement a thread-safe bounded buffer.

`BoundedBuffer` uses Java monitor synchronization with `wait()` and `notifyAll()`.

`ConditionBuffer` uses explicit locks and separate conditions, allowing producers and consumers to signal the appropriate waiting group.
