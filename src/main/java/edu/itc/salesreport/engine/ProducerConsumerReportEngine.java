
package edu.itc.salesreport.engine;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicReference;

import edu.itc.salesreport.ingest.CsvTransactionParser;
import edu.itc.salesreport.ingest.InvalidRowException;
import edu.itc.salesreport.ingest.TransactionParser;
import edu.itc.salesreport.model.MonthlyReport;

/**
 * Producer-consumer report engine using BoundedBuffer.
 * The main thread produces file tasks.
 * Worker threads consume and process them.
 */
public final class ProducerConsumerReportEngine implements ReportEngine {

    private final TransactionParser parser = new CsvTransactionParser();
    private final int consumers;
    private final int capacity;

    private record WorkItem(Path file, boolean poison) {
    }

    private record FileResult(
            String fileName,
            String branch,
            BranchAccumulator totals,
            List<String> invalidRows) {
    }

    public ProducerConsumerReportEngine(int consumers, int capacity) {
        if (consumers <= 0 || capacity <= 0) {
            throw new IllegalArgumentException(
                    "Consumers and capacity must be greater than zero");
        }
        this.consumers = consumers;
        this.capacity = capacity;
    }

    @Override
    public MonthlyReport generate(YearMonth month, Path dataDir) {
        List<Path> files = MonthFiles.files(month, dataDir);

        BoundedBuffer<WorkItem> buffer = new BoundedBuffer<>(capacity);

        var results = new ConcurrentLinkedQueue<FileResult>();
        var failure = new AtomicReference<RuntimeException>();

        List<Thread> workers = new ArrayList<>();

        // Start consumer threads.
        for (int i = 0; i < consumers; i++) {
            Thread worker = new Thread(() -> {
                try {
                    while (true) {
                        WorkItem item = buffer.take();

                        if (item.poison()) {
                            break;
                        }

                        try {
                            results.add(readFile(item.file()));
                        } catch (RuntimeException e) {
                            failure.compareAndSet(null, e);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    failure.compareAndSet(
                            null, new IllegalStateException(e));
                }
            }, "report-consumer-" + i);

            workers.add(worker);
            worker.start();
        }

        // Producer: submit all files, then one poison pill per worker.
        try {
            for (Path file : files) {
                buffer.put(new WorkItem(file, false));
            }

            for (int i = 0; i < consumers; i++) {
                buffer.put(new WorkItem(null, true));
            }

            // Wait for every consumer to finish.
            for (Thread worker : workers) {
                worker.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Producer-consumer engine was interrupted", e);
        }

        if (failure.get() != null) {
            throw new IllegalStateException(
                    "Failed to process CSV file", failure.get());
        }

        // Sort results to preserve deterministic report ordering.
        List<FileResult> ordered = results.stream()
                .sorted(Comparator.comparing(FileResult::fileName))
                .toList();

        var branches = new TreeMap<String, BranchAccumulator>();
        var invalidRows = new ArrayList<String>();

        for (FileResult result : ordered) {
            branches.computeIfAbsent(
                    result.branch(),
                    b -> new BranchAccumulator()
            ).merge(result.totals());

            invalidRows.addAll(result.invalidRows());
        }

        return ReportAssembler.assemble(month, branches, invalidRows);
    }

    private FileResult readFile(Path file) {
        String name = file.getFileName().toString();

        var accumulator = new BranchAccumulator();
        var invalid = new ArrayList<String>();

        List<String> lines = MonthFiles.readLines(file);

        // Skip the CSV header.
        for (int i = 1; i < lines.size(); i++) {
            try {
                accumulator.add(parser.parse(lines.get(i)));
            } catch (InvalidRowException e) {
                invalid.add("invalid row " + name + ":" + (i + 1));
            }
        }

        return new FileResult(
                name,
                MonthFiles.branchOf(file),
                accumulator,
                invalid
        );
    }
}
