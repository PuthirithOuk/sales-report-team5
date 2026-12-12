
package edu.itc.salesreport.engine;

import edu.itc.salesreport.ingest.CsvTransactionParser;
import edu.itc.salesreport.ingest.InvalidRowException;
import edu.itc.salesreport.ingest.TransactionParser;
import edu.itc.salesreport.model.MonthlyReport;

import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class SharedTotalsReportEngine implements ReportEngine {

    private final TransactionParser parser = new CsvTransactionParser();
    private final int threads;
    private final Semaphore openFiles;
    private final AtomicInteger open = new AtomicInteger();
    private final AtomicInteger peakOpen = new AtomicInteger();

    public SharedTotalsReportEngine(int threads, int maxOpenFiles) {
        this.threads = threads;
        this.openFiles = new Semaphore(maxOpenFiles);
    }

    @Override
    public MonthlyReport generate(YearMonth month, Path dataDir) {

        List<Path> files = MonthFiles.files(month, dataDir);

        Map<String, SharedBranchTotals> branches =
                new ConcurrentHashMap<>();

        ConcurrentLinkedQueue<String> invalidRows =
                new ConcurrentLinkedQueue<>();

        // TODO 1: CountDownLatch starts with the number of files
        CountDownLatch done = new CountDownLatch(files.size());

        ExecutorService pool =
                Executors.newFixedThreadPool(threads);

        try {
            for (Path file : files) {
                pool.submit(() -> {
                    try {
                        readFile(file, branches, invalidRows);
                    } catch (Exception e) {
                        invalidRows.add(
                                "failed " + file.getFileName() + ": " + e
                        );
                    } finally {
                        // TODO 2: Always count down
                        done.countDown();
                    }
                });
            }

            // TODO 3: Wait for all tasks (maximum 60 seconds)
            if (!done.await(60, TimeUnit.SECONDS)) {
                throw new IllegalStateException("tasks did not finish");
            }

        } catch (InterruptedException e) {
            // TODO 3b: Restore interrupted status
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);

        } finally {
            pool.shutdown();
        }

        // All tasks are finished. Copy the shared totals.
        Map<String, BranchAccumulator> copies = new TreeMap<>();

        branches.forEach((branch, totals) ->
                copies.put(branch, totals.copy())
        );

        List<String> sortedInvalid =
                invalidRows.stream().sorted().toList();

        return ReportAssembler.assemble(
                month, copies, sortedInvalid
        );
    }

    private void readFile(
            Path file,
            Map<String, SharedBranchTotals> branches,
            ConcurrentLinkedQueue<String> invalidRows
    ) throws InterruptedException {

        String name = file.getFileName().toString();

        // One shared object per branch
        SharedBranchTotals totals = branches.computeIfAbsent(
                MonthFiles.branchOf(file),
                b -> new SharedBranchTotals()
        );

        List<String> lines;

        // TODO 4: Acquire a permit before reading
        openFiles.acquire();

        try {
            int now = open.incrementAndGet();

            peakOpen.accumulateAndGet(now, Math::max);

            lines = MonthFiles.readLines(file);

        } finally {
            open.decrementAndGet();

            // TODO 5: Release the permit
            openFiles.release();
        }

        for (int i = 1; i < lines.size(); i++) {
            try {
                totals.add(parser.parse(lines.get(i)));

            } catch (InvalidRowException e) {
                invalidRows.add(
                        "invalid row " + name + ":" + (i + 1)
                );
            }
        }
    }

    /** Highest number of files open at the same time. */
    public int peakOpenFiles() {
        return peakOpen.get();
    }
}
