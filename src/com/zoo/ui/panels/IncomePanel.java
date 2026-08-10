package com.zoo.ui.panels;

import com.zoo.domain.model.Income;
import com.zoo.domain.service.IncomeService;
import com.zoo.event.Event;
import com.zoo.event.EventBus;
import com.zoo.event.EventListener;
import com.zoo.event.events.IncomeChangedEvent;
import com.zoo.ui.ZooTheme;
import com.zoo.ui.dialogs.AddEditIncomeDialog;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

public class IncomePanel extends JPanel implements EventListener {
    private IncomeService service = IncomeService.getInstance();
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private final Frame parentFrame;

    public IncomePanel(Frame parent) {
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

        model = new DefaultTableModel(new Object[]{"ID", "Date", "Type", "Description", "Amount ($)"}, 0);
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
        JButton addBtn = ZooTheme.createStyledButton("Add Income");
        JButton editBtn = ZooTheme.createStyledButton("Edit");
        JButton deleteBtn = ZooTheme.createStyledButton("Delete");
        JButton refreshBtn = ZooTheme.createStyledButton("Refresh");
        btnPanel.add(addBtn); btnPanel.add(editBtn); btnPanel.add(deleteBtn); btnPanel.add(refreshBtn);
        add(btnPanel, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> { new AddEditIncomeDialog(parentFrame, null); refreshData(); });
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                Income inc = findById(id);
                if (inc != null) new AddEditIncomeDialog(parentFrame, inc);
                refreshData();
            }
        });
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                String id = (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
                service.deleteIncome(id);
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

        EventBus.getInstance().subscribe(IncomeChangedEvent.class, this);
        refreshData();
    }

    private Income findById(String id) {
        return service.getAllIncomes().stream().filter(i -> i.getId().equals(id)).findFirst().orElse(null);
    }

    private void refreshData() {
        model.setRowCount(0);
        for (Income i : service.getAllIncomes()) {
            model.addRow(new Object[]{i.getId(), i.getDate(), i.getType(), i.getDescription(), i.getAmount()});
        }
    }

    @Override public void onEvent(Event e) { if (e instanceof IncomeChangedEvent) refreshData(); }
}