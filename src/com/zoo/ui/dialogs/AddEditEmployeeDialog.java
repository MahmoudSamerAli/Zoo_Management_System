package com.zoo.ui.dialogs;

import com.zoo.domain.model.Employee;
import com.zoo.domain.model.enums.EmployeeRole;
import com.zoo.domain.service.EmployeeService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddEditEmployeeDialog extends JDialog {
    private Employee employee;
    private Employee createdEmployee;
    private JTextField firstNameField, lastNameField, departmentField, hireDateField, salaryField, phoneField, emailField;
    private JComboBox<String> roleCombo;

    public AddEditEmployeeDialog(Frame owner, Employee existing) {
        this.employee = existing;
        setTitle(existing == null ? "Add Employee" : "Edit Employee");
        setModal(true);
        setSize(500, 450);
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
        addField(panel, gbc, row++, "First Name:", firstNameField = new JTextField(20));
        addField(panel, gbc, row++, "Last Name:", lastNameField = new JTextField(20));
        addField(panel, gbc, row++, "Role:", roleCombo = new JComboBox<>(new String[]{"DIRECTOR","CURATOR","VETERINARIAN","ZOOKEEPER","SECURITY","MAINTENANCE","ADMINISTRATOR"}));
        addField(panel, gbc, row++, "Department:", departmentField = new JTextField(20));
        addField(panel, gbc, row++, "Hire Date (YYYY-MM-DD):", hireDateField = new JTextField(LocalDate.now().toString()));
        addField(panel, gbc, row++, "Salary:", salaryField = new JTextField());
        addField(panel, gbc, row++, "Phone:", phoneField = new JTextField());
        addField(panel, gbc, row++, "Email:", emailField = new JTextField());

        JButton saveBtn = ZooTheme.createStyledButton(employee == null ? "Add Employee" : "Update Employee");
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
        firstNameField.setText(employee.getFirstName());
        lastNameField.setText(employee.getLastName());
        roleCombo.setSelectedItem(employee.getRole().name());
        departmentField.setText(employee.getDepartment());
        hireDateField.setText(employee.getHireDate().toString());
        salaryField.setText(String.valueOf(employee.getSalary()));
        phoneField.setText(employee.getPhoneNumber());
        emailField.setText(employee.getEmail());
    }

    private void save() {
        try {
            ZooAbstractFactory factory = EmployeeService.getInstance().getFactory();
            if (employee == null) {
                Employee e = factory.createEmployee(
                        firstNameField.getText().trim(), lastNameField.getText().trim(),
                        EmployeeRole.valueOf((String) roleCombo.getSelectedItem()),
                        departmentField.getText().trim(),
                        LocalDate.parse(hireDateField.getText().trim()),
                        Double.parseDouble(salaryField.getText().trim()),
                        phoneField.getText().trim(), emailField.getText().trim());
                createdEmployee = e;   // store for Command
                // EmployeeService.getInstance().addEmployee(e);   <-- REMOVED
            } else {
                employee.setFirstName(firstNameField.getText().trim());
                employee.setLastName(lastNameField.getText().trim());
                employee.setRole(EmployeeRole.valueOf((String) roleCombo.getSelectedItem()));
                employee.setDepartment(departmentField.getText().trim());
                employee.setHireDate(LocalDate.parse(hireDateField.getText().trim()));
                employee.setSalary(Double.parseDouble(salaryField.getText().trim()));
                employee.setPhoneNumber(phoneField.getText().trim());
                employee.setEmail(emailField.getText().trim());
                EmployeeService.getInstance().updateEmployee(employee);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Employee getCreatedEmployee() { return createdEmployee; }
}