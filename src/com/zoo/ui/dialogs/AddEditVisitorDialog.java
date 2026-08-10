package com.zoo.ui.dialogs;

import com.zoo.domain.model.Visitor;
import com.zoo.domain.model.enums.TicketType;
import com.zoo.domain.service.VisitorService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddEditVisitorDialog extends JDialog {
    private Visitor visitor;
    private Visitor createdVisitor;
    private JTextField nameField, visitDateField;
    private JComboBox<TicketType> ticketTypeCombo;

    public AddEditVisitorDialog(Frame owner, Visitor existing) {
        this.visitor = existing;
        setTitle(existing == null ? "Add Visitor" : "Edit Visitor");
        setModal(true);
        setSize(450, 250);
        setLocationRelativeTo(null);
        setIconImage(ZooTheme.createPawPrintIcon(32).getImage());
        getContentPane().setBackground(ZooTheme.BACKGROUND_LIGHT);
        initComponents();
        if (existing != null) populate();
        setVisible(true);
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(ZooTheme.BACKGROUND_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        int row = 0;
        addField(panel, gbc, row++, "Full Name:", nameField = new JTextField(20));
        addField(panel, gbc, row++, "Ticket Type:", ticketTypeCombo = new JComboBox<>(TicketType.values()));
        addField(panel, gbc, row++, "Visit Date (YYYY-MM-DD):", visitDateField = new JTextField(LocalDate.now().toString()));

        JButton saveBtn = ZooTheme.createStyledButton(visitor == null ? "Add Visitor" : "Update Visitor");
        saveBtn.addActionListener(e -> save());
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        panel.add(saveBtn, gbc);
        add(panel);
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int y, String labelText, JComponent field) {
        gbc.gridy = y; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0;
        JLabel label = new JLabel(labelText); label.setFont(ZooTheme.BODY_FONT); label.setForeground(ZooTheme.TEXT_DARK);
        panel.add(label, gbc);
        gbc.gridx = 1; gbc.weightx = 1; field.setFont(ZooTheme.BODY_FONT); panel.add(field, gbc);
    }

    private void populate() {
        nameField.setText(visitor.getFullName());
        ticketTypeCombo.setSelectedItem(visitor.getTicketType());
        visitDateField.setText(visitor.getVisitDate().toString());
    }

    private void save() {
        try {
            ZooAbstractFactory factory = VisitorService.getInstance().getFactory();
            if (visitor == null) {
                Visitor v = factory.createVisitor(
                        nameField.getText().trim(),
                        (TicketType) ticketTypeCombo.getSelectedItem(),
                        LocalDate.parse(visitDateField.getText().trim()));
                createdVisitor = v;
                
            } else {
                visitor.setFullName(nameField.getText().trim());
                visitor.setTicketType((TicketType) ticketTypeCombo.getSelectedItem());
                visitor.setVisitDate(LocalDate.parse(visitDateField.getText().trim()));
                VisitorService.getInstance().updateVisitor(visitor);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Visitor getCreatedVisitor() { return createdVisitor; }
}