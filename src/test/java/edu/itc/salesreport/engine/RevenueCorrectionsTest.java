
package edu.itc.salesreport.engine;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

class RevenueCorrectionsTest {

    @Test
    void oppositeTransfersFinishWithoutDeadlockAndPreserveTotal() {
        BranchLedger pnh =
                new BranchLedger("PNH", new BigDecimal("1000.00"));

        BranchLedger rep =
                new BranchLedger("REP", new BigDecimal("1000.00"));

        BigDecimal one = new BigDecimal("1.00");

        assertTimeoutPreemptively(Duration.ofSeconds(10), () -> {
            Thread a = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    RevenueCorrections.move(pnh, rep, one);
                }
            });

            Thread b = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    RevenueCorrections.move(rep, pnh, one);
                }
            });

            a.setDaemon(true);
            b.setDaemon(true);

            a.start();
            b.start();

            a.join();
            b.join();
        });

        assertEquals(
                new BigDecimal("2000.00"),
                pnh.revenue().add(rep.revenue())
        );

        assertEquals(
                new BigDecimal("1000.00"),
                pnh.revenue()
        );
    }
}
