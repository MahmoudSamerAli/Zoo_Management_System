package com.zoo.factory.report;

import com.zoo.domain.model.Visitor;
import com.zoo.domain.report.Report;
import com.zoo.domain.service.IncomeService;
import com.zoo.domain.service.VisitorService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinancialReportGenerator extends ReportGenerator {
    @Override
    protected Report generateReport() {
        List<String> headers = List.of("Metric", "Value");
        List<List<String>> rows = new ArrayList<>();
        var visitors = VisitorService.getInstance().getAllVisitors();
        var incomes = IncomeService.getInstance().getAllIncomes();

        long totalVisitors = visitors.size();
        long todayVis = visitors.stream().filter(v -> v.getVisitDate().equals(LocalDate.now())).count();
        double ticketRev = visitors.stream().mapToDouble(Visitor::getTicketPrice).sum();
        double todayTicket = visitors.stream().filter(v -> v.getVisitDate().equals(LocalDate.now()))
                .mapToDouble(Visitor::getTicketPrice).sum();
        double otherInc = incomes.stream().mapToDouble(i -> i.getAmount()).sum();
        double todayOther = incomes.stream().filter(i -> i.getDate().equals(LocalDate.now()))
                .mapToDouble(i -> i.getAmount()).sum();

        rows.add(List.of("Total Visitors", String.valueOf(totalVisitors)));
        rows.add(List.of("Today Visitors", String.valueOf(todayVis)));
        rows.add(List.of("Total Ticket Revenue", String.format("$%.2f", ticketRev)));
        rows.add(List.of("Today Ticket Revenue", String.format("$%.2f", todayTicket)));
        rows.add(List.of("Total Other Income", String.format("$%.2f", otherInc)));
        rows.add(List.of("Today Other Income", String.format("$%.2f", todayOther)));

        return new Report(headers, rows);
    }
}