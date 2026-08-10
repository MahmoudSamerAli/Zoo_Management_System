// ============================================================
// PATTERN: Factory Method
// ============================================================
package com.zoo.factory.report;

import com.zoo.domain.report.Report;

public abstract class ReportGenerator {
    protected abstract Report generateReport();

    public void exportToCSV(String filePath) throws Exception {
        Report report = generateReport();
        report.saveToCsv(filePath);
    }
}