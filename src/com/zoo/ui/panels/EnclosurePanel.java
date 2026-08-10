package com.zoo.ui.panels;

import com.zoo.domain.model.Enclosure;
import com.zoo.domain.service.EnclosureService;
import com.zoo.event.Event;
import com.zoo.event.EventBus;
import com.zoo.event.EventListener;
import com.zoo.event.events.EnclosureChangedEvent;
import com.zoo.ui.ZooTheme;
import com.zoo.ui.dialogs.AddEditEnclosureDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class EnclosurePanel extends JPanel implements EventListener {
    private EnclosureService service = EnclosureService.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final Frame parentFrame;

    public EnclosurePanel(Frame parent) {
        this.parentFrame = parent;
        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(255, 255, 255, 180));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setOpaque(false);
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        topPanel.add(searchField);
        add(topPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Habitat", "Area (sqm)", "Capacity", "Location Notes"}, 0);
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        ZooTheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(ZooTheme.PRIMARY_LEAF_GREEN, 1));
        add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);
        JButton addBtn = ZooTheme.createStyledButton("Add Enclosure");
        JButton editBtn = ZooTheme.createStyledButton("Edit");
        JButton deleteBtn = ZooTheme.createStyledButton("Delete");
        JButton refreshBtn = ZooTheme.createStyledButton("Refresh");
        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(deleteBtn); btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> { new AddEditEnclosureDialog(parentFrame, null); refreshData(); });
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                Enclosure enc = findById(id);
                if (enc != null) new AddEditEnclosureDialog(parentFrame, enc);
                refreshData();
            }
        });
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                service.deleteEnclosure(id);
                refreshData();
            }
        });
        refreshBtn.addActionListener(e -> refreshData());

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            private void filter() {
                String text = searchField.getText();
                if (text.trim().isEmpty()) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        EventBus.getInstance().subscribe(EnclosureChangedEvent.class, this);
        refreshData();
    }

    private Enclosure findById(String id) { return service.getAllEnclosures().stream().filter(e -> e.getId().equals(id)).findFirst().orElse(null); }

    private void refreshData() {
        model.setRowCount(0);
        for (Enclosure e : service.getAllEnclosures()) {
            model.addRow(new Object[]{e.getId(), e.getName(), e.getHabitatType(), e.getAreaSquareMeters(), e.getCapacity(), e.getLocationNotes()});
        }
    }

    @Override public void onEvent(Event e) { if (e instanceof EnclosureChangedEvent) refreshData(); }
}