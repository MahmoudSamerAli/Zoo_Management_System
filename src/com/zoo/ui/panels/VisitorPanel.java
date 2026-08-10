package com.zoo.ui.panels;

import com.zoo.domain.model.Visitor;
import com.zoo.domain.service.VisitorService;
import com.zoo.event.Event;
import com.zoo.event.EventBus;
import com.zoo.event.EventListener;
import com.zoo.event.events.VisitorChangedEvent;
import com.zoo.ui.ZooTheme;
import com.zoo.ui.dialogs.AddEditVisitorDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class VisitorPanel extends JPanel implements EventListener {
    private VisitorService service = VisitorService.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final Frame parentFrame;

    public VisitorPanel(Frame parent) {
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

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Ticket Type", "Visit Date", "Price"}, 0);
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
        JButton addBtn = ZooTheme.createStyledButton("Add Visitor");
        JButton editBtn = ZooTheme.createStyledButton("Edit");
        JButton deleteBtn = ZooTheme.createStyledButton("Delete");
        JButton refreshBtn = ZooTheme.createStyledButton("Refresh");
        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(deleteBtn); btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> { new AddEditVisitorDialog(parentFrame, null); refreshData(); });
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                Visitor v = findById(id);
                if (v != null) new AddEditVisitorDialog(parentFrame, v);
                refreshData();
            }
        });
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                service.deleteVisitor(id);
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

        EventBus.getInstance().subscribe(VisitorChangedEvent.class, this);
        refreshData();
    }

    private Visitor findById(String id) { return service.getAllVisitors().stream().filter(v -> v.getId().equals(id)).findFirst().orElse(null); }

    private void refreshData() {
        model.setRowCount(0);
        for (Visitor v : service.getAllVisitors()) {
            model.addRow(new Object[]{v.getId(), v.getFullName(), v.getTicketType(), v.getVisitDate(), v.getTicketPrice()});
        }
    }

    @Override public void onEvent(Event e) { if (e instanceof VisitorChangedEvent) refreshData(); }
}