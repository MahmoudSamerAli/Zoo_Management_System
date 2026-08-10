package com.zoo.ui.panels;

import com.zoo.domain.model.Animal;
import com.zoo.domain.model.Enclosure;
import com.zoo.domain.model.enums.HealthStatus;
import com.zoo.domain.service.AnimalService;
import com.zoo.domain.service.EnclosureService;
import com.zoo.event.Event;
import com.zoo.event.EventBus;
import com.zoo.event.EventListener;
import com.zoo.event.events.AnimalChangedEvent;
import com.zoo.event.events.EnclosureChangedEvent;
import com.zoo.event.events.SpeciesChangedEvent;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

public class AnimalReportPanel extends JPanel implements EventListener {

    private JPanel dataPanel;
    private JScrollPane scrollPane;

    public AnimalReportPanel() {
        this(null);
    }

    public AnimalReportPanel(Frame parent) {
        setLayout(new BorderLayout());
        setBackground(new Color(255, 255, 255, 180));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        dataPanel = new JPanel(new GridLayout(0, 2, 15, 10));
        dataPanel.setOpaque(false);

        scrollPane = new JScrollPane(dataPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        JButton refreshBtn = ZooTheme.createStyledButton("Refresh Report");
        refreshBtn.addActionListener(e -> refreshReport());
        JButton exportBtn = ZooTheme.createStyledButton("Export to CSV");
        exportBtn.addActionListener(e -> exportReport());
        buttonPanel.add(refreshBtn);
        buttonPanel.add(exportBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        EventBus.getInstance().subscribe(AnimalChangedEvent.class, this);
        EventBus.getInstance().subscribe(SpeciesChangedEvent.class, this);
        EventBus.getInstance().subscribe(EnclosureChangedEvent.class, this);

        refreshReport();
    }

    private void refreshReport() {
        dataPanel.removeAll();

        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.BOLD, 16);

        var animals = AnimalService.getInstance().getAllAnimals();

        // Total animals
        addReportRow("Total Animals:", String.valueOf(animals.size()), labelFont, valueFont);

        // Animals per species
        Map<String, Long> speciesCount = animals.stream()
                .collect(Collectors.groupingBy(a -> a.getSpecies().getCommonName(), Collectors.counting()));
        addReportRow("  Animals per Species:", "", labelFont, valueFont);
        for (Map.Entry<String, Long> entry : speciesCount.entrySet()) {
            addReportRow("    " + entry.getKey() + ":", String.valueOf(entry.getValue()), labelFont, valueFont);
        }

        // Animals per enclosure
        Map<String, Long> enclosureCount = animals.stream()
                .collect(Collectors.groupingBy(a -> {
                    String encId = a.getEnclosureId();
                    Enclosure enc = EnclosureService.getInstance().getAllEnclosures().stream()
                            .filter(e -> e.getId().equals(encId)).findFirst().orElse(null);
                    return enc != null ? enc.getName() : "Unassigned";
                }, Collectors.counting()));
        addReportRow("  Animals per Enclosure:", "", labelFont, valueFont);
        for (Map.Entry<String, Long> entry : enclosureCount.entrySet()) {
            addReportRow("    " + entry.getKey() + ":", String.valueOf(entry.getValue()), labelFont, valueFont);
        }

        // Gender distribution
        long male = animals.stream().filter(a -> a.getGender().name().equals("MALE")).count();
        long female = animals.stream().filter(a -> a.getGender().name().equals("FEMALE")).count();
        addReportRow("Male Animals:", String.valueOf(male), labelFont, valueFont);
        addReportRow("Female Animals:", String.valueOf(female), labelFont, valueFont);

        // Health status
        Map<HealthStatus, Long> healthCount = animals.stream()
                .collect(Collectors.groupingBy(Animal::getHealthStatus, Collectors.counting()));
        addReportRow("  Health Status:", "", labelFont, valueFont);
        for (Map.Entry<HealthStatus, Long> entry : healthCount.entrySet()) {
            addReportRow("    " + entry.getKey().toString() + ":", String.valueOf(entry.getValue()), labelFont, valueFont);
        }

        // Age distribution
        LocalDate now = LocalDate.now();
        long young = animals.stream().filter(a -> a.getBirthDate() != null &&
                a.getBirthDate().plusYears(1).isAfter(now)).count();
        long adult = animals.stream().filter(a -> a.getBirthDate() != null &&
                !a.getBirthDate().plusYears(1).isAfter(now) &&
                !a.getBirthDate().plusYears(5).isAfter(now)).count();
        long senior = animals.stream().filter(a -> a.getBirthDate() != null &&
                a.getBirthDate().plusYears(5).isBefore(now)).count();
        addReportRow("Young (<1 year):", String.valueOf(young), labelFont, valueFont);
        addReportRow("Adult (1-5 years):", String.valueOf(adult), labelFont, valueFont);
        addReportRow("Senior (>5 years):", String.valueOf(senior), labelFont, valueFont);

        dataPanel.revalidate();
        dataPanel.repaint();
    }

    private void addReportRow(String labelText, String valueText, Font labelFont, Font valueFont) {
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setForeground(ZooTheme.TEXT_DARK);
        dataPanel.add(label);

        JLabel value = new JLabel(valueText);
        value.setFont(valueFont);
        value.setForeground(ZooTheme.PRIMARY_LEAF_GREEN);
        dataPanel.add(value);
    }

    private void exportReport() {
        try (java.io.FileWriter fw = new java.io.FileWriter("animal_report_" + LocalDate.now() + ".csv")) {
            for (int i = 0; i < dataPanel.getComponentCount(); i += 2) {
                JLabel label = (JLabel) dataPanel.getComponent(i);
                JLabel value = (JLabel) dataPanel.getComponent(i + 1);
                fw.write(label.getText() + "," + value.getText() + "\n");
            }
            JOptionPane.showMessageDialog(this, "Report exported to animal_report_" + LocalDate.now() + ".csv");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onEvent(Event e) {
        if (e instanceof AnimalChangedEvent || e instanceof SpeciesChangedEvent || e instanceof EnclosureChangedEvent) {
            refreshReport();
        }
    }
}