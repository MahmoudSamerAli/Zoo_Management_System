package com.zoo.ui.dialogs;

import com.zoo.domain.model.Enclosure;
import com.zoo.domain.model.enums.HabitatType;
import com.zoo.domain.service.EnclosureService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;

public class AddEditEnclosureDialog extends JDialog {
    private Enclosure enclosure;
    private Enclosure createdEnclosure;
    private JTextField nameField, areaField, capacityField, locationField;
    private JComboBox<String> habitatCombo;

    public AddEditEnclosureDialog(Frame owner, Enclosure existing) {
        this.enclosure = existing;
        setTitle(existing == null ? "Add Enclosure" : "Edit Enclosure");
        setModal(true);
        setSize(450, 350);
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
        addField(panel, gbc, row++, "Name:", nameField = new JTextField(20));
        addField(panel, gbc, row++, "Habitat:", habitatCombo = new JComboBox<>(new String[]{"SAVANNAH","FOREST","DESERT","AQUATIC","MOUNTAIN","GRASSLAND","POLAR","RAINFOREST"}));
        addField(panel, gbc, row++, "Area (sqm):", areaField = new JTextField());
        addField(panel, gbc, row++, "Capacity:", capacityField = new JTextField());
        addField(panel, gbc, row++, "Location Notes:", locationField = new JTextField());

        JButton saveBtn = ZooTheme.createStyledButton(enclosure == null ? "Add Enclosure" : "Update Enclosure");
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
        nameField.setText(enclosure.getName());
        habitatCombo.setSelectedItem(enclosure.getHabitatType().name());
        areaField.setText(String.valueOf(enclosure.getAreaSquareMeters()));
        capacityField.setText(String.valueOf(enclosure.getCapacity()));
        locationField.setText(enclosure.getLocationNotes());
    }

    private void save() {
        try {
            ZooAbstractFactory factory = EnclosureService.getInstance().getFactory();
            if (enclosure == null) {
                Enclosure e = factory.createEnclosure(
                        nameField.getText().trim(),
                        HabitatType.valueOf((String) habitatCombo.getSelectedItem()),
                        Double.parseDouble(areaField.getText().trim()),
                        Integer.parseInt(capacityField.getText().trim()),
                        locationField.getText().trim());
                createdEnclosure = e;
                // EnclosureService.getInstance().addEnclosure(e);   <-- REMOVED
            } else {
                enclosure.setName(nameField.getText().trim());
                enclosure.setHabitatType(HabitatType.valueOf((String) habitatCombo.getSelectedItem()));
                enclosure.setAreaSquareMeters(Double.parseDouble(areaField.getText().trim()));
                enclosure.setCapacity(Integer.parseInt(capacityField.getText().trim()));
                enclosure.setLocationNotes(locationField.getText().trim());
                EnclosureService.getInstance().updateEnclosure(enclosure);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Enclosure getCreatedEnclosure() { return createdEnclosure; }
}