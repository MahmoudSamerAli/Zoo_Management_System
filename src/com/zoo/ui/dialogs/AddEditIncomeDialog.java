package com.zoo.ui.dialogs;

import com.zoo.domain.model.Income;
import com.zoo.domain.model.enums.IncomeType;
import com.zoo.domain.service.IncomeService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddEditIncomeDialog extends JDialog {
    private Income income;
    private Income createdIncome;
    private JTextField dateField, descField, amountField;
    private JComboBox<IncomeType> typeCombo;

    public AddEditIncomeDialog(Frame owner, Income existing) {
        this.income = existing;
        setTitle(existing == null ? "Add Income" : "Edit Income");
        setModal(true);
        setSize(450, 300);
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
        addField(panel, gbc, row++, "Date (YYYY-MM-DD):", dateField = new JTextField(LocalDate.now().toString()));
        addField(panel, gbc, row++, "Type:", typeCombo = new JComboBox<>(IncomeType.values()));
        addField(panel, gbc, row++, "Description:", descField = new JTextField());
        addField(panel, gbc, row++, "Amount ($):", amountField = new JTextField());

        JButton saveBtn = ZooTheme.createStyledButton(income == null ? "Add Income" : "Update Income");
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
        dateField.setText(income.getDate().toString());
        typeCombo.setSelectedItem(income.getType());
        descField.setText(income.getDescription());
        amountField.setText(String.valueOf(income.getAmount()));
    }

    private void save() {
        try {
            ZooAbstractFactory factory = IncomeService.getInstance().getFactory();
            if (income == null) {
                Income i = factory.createIncome(
                        LocalDate.parse(dateField.getText().trim()),
                        (IncomeType) typeCombo.getSelectedItem(),
                        descField.getText().trim(),
                        Double.parseDouble(amountField.getText().trim()));
                createdIncome = i;
               
            } else {
                income.setDate(LocalDate.parse(dateField.getText().trim()));
                income.setType((IncomeType) typeCombo.getSelectedItem());
                income.setDescription(descField.getText().trim());
                income.setAmount(Double.parseDouble(amountField.getText().trim()));
                IncomeService.getInstance().updateIncome(income);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Income getCreatedIncome() { return createdIncome; }
}