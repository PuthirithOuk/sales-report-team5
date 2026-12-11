package edu.itc.salesreport.engine;

import java.nio.file.Path;
import java.time.YearMonth;

import edu.itc.salesreport.model.MonthlyReport;

public interface ReportEngine {
    MonthlyReport generate(YearMonth month, Path dataDir);
}