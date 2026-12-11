package edu.itc.salesreport.engine;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import edu.itc.salesreport.model.SaleTransaction;

/** Fix 1: every access to the three fields holds the lock of "this". */
public final class SynchronizedRunningTotals implements RunningTotals {
    // all three fields: guarded by "this"
    private long rows;
    private BigDecimal revenue = BigDecimal.ZERO;
    private final Map<String, BigDecimal> byCategory = new HashMap<>();

    @Override
    public void add(SaleTransaction t) {
        BigDecimal r = t.revenue();          // no shared data: outside
        // TODO 1: put the next three lines inside synchronized (this) { }
        synchronized (this) {
            rows++;
            revenue = revenue.add(r);
            byCategory.merge(t.category(), r, BigDecimal::add);
        }
    }

    // TODO 2: readers need the same lock: make the three getters
    //         synchronized methods
    @Override
    public synchronized long rows() {
        return rows;
    }

    @Override
    public synchronized BigDecimal revenue() {
        return revenue;
    }

    @Override
    public synchronized Map<String, BigDecimal> revenueByCategory() {
        return Map.copyOf(byCategory);
    }
}