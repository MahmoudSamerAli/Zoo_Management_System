package com.zoo.ui.panels;

import com.zoo.domain.service.IncomeService;
import com.zoo.domain.service.VisitorService;
import com.zoo.event.Event;
import com.zoo.event.EventBus;
import com.zoo.event.EventListener;
import com.zoo.event.events.IncomeChangedEvent;
import com.zoo.event.events.VisitorChangedEvent;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class ReportingPanel extends JPanel implements EventListener {

    private JLabel totalVisitorsValue, todayVisitorsValue;
    private JLabel totalRevenueValue, todayRevenueValue;
    private JLabel totalIncomeValue, todayIncomeValue;

    // Constructor with parent frame (may be unused, but kept for consistency)
    public ReportingPanel(Frame parent) {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 255, 255, 180));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Data panel with two columns
        JPanel dataPanel = new JPanel(new GridLayout(0, 2, 15, 10));
        dataPanel.setOpaque(false);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.BOLD, 16);

        // Visitors
        dataPanel.add(createLabel("Total Visitors (All time):", labelFont));
        totalVisitorsValue = createValueLabel(valueFont);
        dataPanel.add(totalVisitorsValue);

        dataPanel.add(createLabel("Visitors Today:", labelFont));
        todayVisitorsValue = createValueLabel(valueFont);
        dataPanel.add(todayVisitorsValue);

        // Ticket Revenue
        dataPanel.add(createLabel("Total Ticket Revenue:", labelFont));
        totalRevenueValue = createValueLabel(valueFont);
        dataPanel.add(totalRevenueValue);

        dataPanel.add(createLabel("Today's Ticket Revenue:", labelFont));
        todayRevenueValue = createValueLabel(valueFont);
        dataPanel.add(todayRevenueValue);

        // Other Income
        dataPanel.add(createLabel("Total Other Income:", labelFont));
        totalIncomeValue = createValueLabel(valueFont);
        dataPanel.add(totalIncomeValue);

        dataPanel.add(createLabel("Today's Other Income:", labelFont));
        todayIncomeValue = createValueLabel(valueFont);
        dataPanel.add(todayIncomeValue);

        // Scroll pane in case more rows are added later
        JScrollPane scrollPane = new JScrollPane(dataPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        // Export button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        JButton exportBtn = ZooTheme.createStyledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportToCSV());
        buttonPanel.add(exportBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Subscribe to relevant events
        EventBus.getInstance().subscribe(VisitorChangedEvent.class, this);
        EventBus.getInstance().subscribe(IncomeChangedEvent.class, this);

        refreshData();
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(ZooTheme.TEXT_DARK);
        return label;
    }

    private JLabel createValueLabel(Font font) {
        JLabel label = new JLabel();
        label.setFont(font);
        label.setForeground(ZooTheme.PRIMARY_LEAF_GREEN);
        return label;
    }

    private void refreshData() {
        VisitorService visitorService = VisitorService.getInstance();
        var visitors = visitorService.getAllVisitors();

        long totalVisitors = visitors.size();
        long todayVisitors = visitors.stream()
                .filter(v -> v.getVisitDate().equals(LocalDate.now()))
                .count();

        double totalTicketRevenue = visitors.stream()
                .mapToDouble(v -> v.getTicketPrice())
                .sum();
        double todayTicketRevenue = visitors.stream()
                .filter(v -> v.getVisitDate().equals(LocalDate.now()))
                .mapToDouble(v -> v.getTicketPrice())
                .sum();

        totalVisitorsValue.setText(String.valueOf(totalVisitors));
        todayVisitorsValue.setText(String.valueOf(todayVisitors));
        totalRevenueValue.setText(String.format("$%.2f", totalTicketRevenue));
        todayRevenueValue.setText(String.format("$%.2f", todayTicketRevenue));

        // Other income
        IncomeService incomeService = IncomeService.getInstance();
        var incomes = incomeService.getAllIncomes();

        double totalOther = incomes.stream()
                .mapToDouble(i -> i.getAmount())
                .sum();
        double todayOther = incomes.stream()
                .filter(i -> i.getDate().equals(LocalDate.now()))
                .mapToDouble(i -> i.getAmount())
                .sum();

        totalIncomeValue.setText(String.format("$%.2f", totalOther));
        todayIncomeValue.setText(String.format("$%.2f", todayOther));
    }

    private void exportToCSV() {
        try (java.io.FileWriter fw = new java.io.FileWriter("zoo_report_" + LocalDate.now() + ".csv")) {
            fw.write("Report Generated: " + LocalDate.now() + "\n");
            fw.write("Total Visitors," + totalVisitorsValue.getText() + "\n");
            fw.write("Visitors Today," + todayVisitorsValue.getText() + "\n");
            fw.write("Total Ticket Revenue," + totalRevenueValue.getText() + "\n");
            fw.write("Today's Ticket Revenue," + todayRevenueValue.getText() + "\n");
            fw.write("Total Other Income," + totalIncomeValue.getText() + "\n");
            fw.write("Today's Other Income," + todayIncomeValue.getText() + "\n");
            JOptionPane.showMessageDialog(this, "Report exported to zoo_report_" + LocalDate.now() + ".csv");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onEvent(Event e) {
        if (e instanceof VisitorChangedEvent || e instanceof IncomeChangedEvent) {
            refreshData();
        }
    }
}