
# Task 4 - Shared Totals Engine

## 1. Hardware

- CPU: [Your CPU model]
- Cores: [Your number of cores]
- Threads: 8
- Rows per file: 2,000
- Total generated rows: 180,000

## 2. Test without synchronized

Temporarily removed synchronized from SharedBranchTotals.add().

Result:
[[ERROR] Tests run: 2, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 0.551 s <<< FAILURE! -- in edu.itc.salesreport.engine.SharedTotalsReportEngineTest
[ERROR] edu.itc.salesreport.engine.SharedTotalsReportEngineTest.fiftyRunsEqualTheSequentialReport -- Time elapsed: 0.029 s <<< FAILURE!
org.opentest4j.AssertionFailedError: branches, run 1 ==> expected: <[BranchSummary[branch=BTB, revenue=97786.72, discounts=988.48, receipts=3028, revenueByCategory={Household=12476.01, Stationery=7385.68, Personal Care=22338.84, Beverages=8496.30, Electronics=29049.74, Grocery=18040.15}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=22025.32, quantity=1116], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=15076.23, quantity=1180], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=8723.97, quantity=1113], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=7457.45, quantity=1162], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5796.44, quantity=1126], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=5364.45, quantity=1206], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=5240.16, quantity=1107], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4394.52, quantity=1137], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3693.08, quantity=1098], ProductTotal[sku=SKU-1003, productName=Palm Sugar 1kg, revenue=2806.08, quantity=1182]], revenueByPayment={CASH=36850.27, CARD=20191.48, KHQR=40744.97}], BranchSummary[branch=PNH, revenue=96616.08, discounts=1053.92, receipts=3006, revenueByCategory={Household=12446.12, Stationery=7372.00, Personal Care=22268.31, Beverages=8348.72, Electronics=28627.45, Grocery=17553.48}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=21279.07, quantity=1083], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=15366.48, quantity=1202], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=8817.19, quantity=1128], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=7114.25, quantity=1108], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5996.12, quantity=1166], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=4988.16, quantity=1052], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=4837.05, quantity=1088], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4552.86, quantity=1177], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3738.64, quantity=1111], ProductTotal[sku=SKU-5003, productName=LED Bulb 9W, revenue=2795.52, quantity=1085]], revenueByPayment={CASH=36784.80, CARD=19070.77, KHQR=40760.51}], BranchSummary[branch=REP, revenue=95926.08, discounts=993.12, receipts=3042, revenueByCategory={Household=13000.68, Stationery=7485.56, Personal Care=19183.09, Beverages=8826.20, Electronics=29826.75, Grocery=17603.80}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=22258.15, quantity=1130], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=13227.66, quantity=1035], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=9039.18, quantity=1158], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=6932.25, quantity=1076], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5852.08, quantity=1138], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=5608.80, quantity=1179], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4368.00, quantity=1134], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=4059.00, quantity=914], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3905.24, quantity=1160], ProductTotal[sku=SKU-5003, productName=LED Bulb 9W, revenue=3200.60, quantity=1246]], revenueByPayment={CASH=38331.83, CARD=20213.88, KHQR=37380.37}]]> but was: <[]>
        at org.junit.jupiter.api.Assertions.assertEquals(Assertions.java:1210)
        at edu.itc.salesreport.engine.SharedTotalsReportEngineTest.fiftyRunsEqualTheSequentialReport(SharedTotalsReportEngineTest.java:48)

[ERROR] Failures: 
[ERROR]   SharedTotalsReportEngineTest.fiftyRunsEqualTheSequentialReport:48 branches, run 1 ==> expected: <[BranchSummary[branch=BTB, revenue=97786.72, discounts=988.48, receipts=3028, revenueByCategory={Household=12476.01, Stationery=7385.68, Personal Care=22338.84, Beverages=8496.30, Electronics=29049.74, Grocery=18040.15}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=22025.32, quantity=1116], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=15076.23, quantity=1180], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=8723.97, quantity=1113], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=7457.45, quantity=1162], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5796.44, quantity=1126], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=5364.45, quantity=1206], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=5240.16, quantity=1107], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4394.52, quantity=1137], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3693.08, quantity=1098], ProductTotal[sku=SKU-1003, productName=Palm Sugar 1kg, revenue=2806.08, quantity=1182]], revenueByPayment={CASH=36850.27, CARD=20191.48, KHQR=40744.97}], BranchSummary[branch=PNH, revenue=96616.08, discounts=1053.92, receipts=3006, revenueByCategory={Household=12446.12, Stationery=7372.00, Personal Care=22268.31, Beverages=8348.72, Electronics=28627.45, Grocery=17553.48}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=21279.07, quantity=1083], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=15366.48, quantity=1202], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=8817.19, quantity=1128], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=7114.25, quantity=1108], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5996.12, quantity=1166], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=4988.16, quantity=1052], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=4837.05, quantity=1088], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4552.86, quantity=1177], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3738.64, quantity=1111], ProductTotal[sku=SKU-5003, productName=LED Bulb 9W, revenue=2795.52, quantity=1085]], revenueByPayment={CASH=36784.80, CARD=19070.77, KHQR=40760.51}], BranchSummary[branch=REP, revenue=95926.08, discounts=993.12, receipts=3042, revenueByCategory={Household=13000.68, Stationery=7485.56, Personal Care=19183.09, Beverages=8826.20, Electronics=29826.75, Grocery=17603.80}, topProducts=[ProductTotal[sku=SKU-5002, productName=Power Bank 10000mAh, revenue=22258.15, quantity=1130], ProductTotal[sku=SKU-4003, productName=Sunscreen SPF50, revenue=13227.66, quantity=1035], ProductTotal[sku=SKU-3001, productName=Laundry Powder 3kg, revenue=9039.18, quantity=1158], ProductTotal[sku=SKU-1001, productName=Jasmine Rice 5kg, revenue=6932.25, quantity=1076], ProductTotal[sku=SKU-1004, productName=Instant Noodles x30, revenue=5852.08, quantity=1138], ProductTotal[sku=SKU-2001, productName=Angkor Beer 6-pack, revenue=5608.80, quantity=1179], ProductTotal[sku=SKU-5001, productName=USB-C Cable 1m, revenue=4368.00, quantity=1134], ProductTotal[sku=SKU-4001, productName=Shampoo 400ml, revenue=4059.00, quantity=914], ProductTotal[sku=SKU-6003, productName=Stapler, revenue=3905.24, quantity=1160], ProductTotal[sku=SKU-5003, productName=LED Bulb 9W, revenue=3200.60, quantity=1246]], revenueByPayment={CASH=38331.83, CARD=20213.88, KHQR=37380.37}]]> but was: <[]>
[ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-surefire-plugin:3.5.6:test (default-test) on project sales-report: There are test failures.
[ERROR] 
[ERROR] See D:\Y3-2026\SE-Y3-2026\lab-05\sales-report-team5\target\surefire-reports for the individual test results.
[ERROR] See dump files (if any exist) [date].dump, [date]-jvmRun[N].dump and [date].dumpstream.
[ERROR] -> [Help 1]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException]

Explanation:
Without synchronized, multiple threads can update the same BranchAccumulator simultaneously. This causes lost updates and incorrect report totals.

## 3. Performance results

| Engine | Median (ms) | Same result? |
|---|---:|---|
| SequentialReportEngine | [median  197 ms  runs [143, 172, 197, 252, 306]] | [true] |
| PoolReportEngine | [median   89 ms  runs [81, 86, 89, 101, 101]] | [true] |
| SharedTotalsReportEngine | [median  150 ms  runs [139, 148, 150, 165, 208]] | [true] |

Peak open files: [4]

## 4. Analysis

PoolReportEngine is faster than SharedTotalsReportEngine because each file task calculates its own local totals without sharing data between threads. SharedTotalsReportEngine requires synchronization whenever multiple threads update the same branch accumulator, which creates lock contention. This reduces parallel performance. However, a shared locked total is useful when multiple tasks must update one common result safely and consistently.

## 5. Conclusion

SharedTotalsReportEngine successfully uses CountDownLatch to wait for all tasks and Semaphore to limit simultaneous file reading. The stress test verifies that the shared engine produces the same results as SequentialReportEngine across 50 runs.
