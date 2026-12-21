
package edu.itc.salesreport.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.time.YearMonth;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import edu.itc.salesreport.ingest.SalesDataGenerator;
import edu.itc.salesreport.model.MonthlyReport;

class ProducerConsumerReportEngineTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 9);

    @TempDir
    static Path dataDir;

    static MonthlyReport expected;

    @BeforeAll
    static void generate() {
        new SalesDataGenerator().generate(
                MONTH, 300, 42L, dataDir
        );

        expected = new SequentialReportEngine()
                .generate(MONTH, dataDir);
    }

    @Test
    void producerConsumerMatchesSequentialReport() {

        int[][] configurations = {
                {1, 2},
                {2, 2},
                {4, 4},
                {8, 2}
        };

        for (int[] config : configurations) {
            int consumers = config[0];
            int capacity = config[1];

            for (int run = 1; run <= 10; run++) {
                MonthlyReport actual =
                        new ProducerConsumerReportEngine(
                                consumers, capacity
                        ).generate(MONTH, dataDir);

                assertEquals(
                        expected,
                        actual,
                        "Mismatch with consumers=" + consumers
                                + ", capacity=" + capacity
                                + ", run=" + run
                );
            }
        }
    }
}
