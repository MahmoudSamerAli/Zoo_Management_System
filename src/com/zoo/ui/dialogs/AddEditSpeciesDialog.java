package com.zoo.ui.dialogs;

import com.zoo.domain.model.Species;
import com.zoo.domain.service.SpeciesService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;

public class AddEditSpeciesDialog extends JDialog {
    private Species species;
    private Species createdSpecies;
    private JTextField commonField, scientificField;
    private JComboBox<String> typeCombo, regionCombo, habitatCombo, dietCombo, statusCombo;

    public AddEditSpeciesDialog(Frame owner, Species existing) {
        this.species = existing;
        setTitle(existing == null ? "Add Species" : "Edit Species");
        setModal(true);
        setSize(450, 420);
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
        addField(panel, gbc, row++, "Common Name:", commonField = new JTextField(20));
        addField(panel, gbc, row++, "Scientific Name:", scientificField = new JTextField(20));
        addField(panel, gbc, row++, "Type:", typeCombo = new JComboBox<>(new String[]{"MAMMAL","BIRD","REPTILE","AMPHIBIAN","FISH","INVERTEBRATE"}));
        addField(panel, gbc, row++, "Region:", regionCombo = new JComboBox<>(new String[]{"AFRICA","ASIA","AUSTRALIA","EUROPE","NORTH_AMERICA","SOUTH_AMERICA","ANTARCTICA"}));
        addField(panel, gbc, row++, "Habitat:", habitatCombo = new JComboBox<>(new String[]{"SAVANNAH","FOREST","DESERT","AQUATIC","MOUNTAIN","GRASSLAND","POLAR","RAINFOREST"}));
        addField(panel, gbc, row++, "Diet:", dietCombo = new JComboBox<>(new String[]{"CARNIVOROUS","HERBIVOROUS","OMNIVOROUS"}));
        addField(panel, gbc, row++, "Status:", statusCombo = new JComboBox<>(new String[]{"LEAST_CONCERN","NEAR_THREATENED","VULNERABLE","ENDANGERED","CRITICALLY_ENDANGERED","EXTINCT_IN_WILD"}));

        JButton saveBtn = ZooTheme.createStyledButton(species == null ? "Add Species" : "Update Species");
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
        commonField.setText(species.getCommonName());
        scientificField.setText(species.getScientificName());
        typeCombo.setSelectedItem(species.getAnimalType().name());
        regionCombo.setSelectedItem(species.getNativeRegion().name());
        habitatCombo.setSelectedItem(species.getPreferredHabitat().name());
        dietCombo.setSelectedItem(species.getDiet().name());
        statusCombo.setSelectedItem(species.getConservationStatus().name());
    }

    private void save() {
        try {
            ZooAbstractFactory factory = SpeciesService.getInstance().getFactory();
            if (species == null) {
                Species s = factory.createSpecies(
                        commonField.getText().trim(), scientificField.getText().trim(),
                        com.zoo.domain.model.enums.AnimalType.valueOf((String) typeCombo.getSelectedItem()),
                        com.zoo.domain.model.enums.Region.valueOf((String) regionCombo.getSelectedItem()),
                        com.zoo.domain.model.enums.HabitatType.valueOf((String) habitatCombo.getSelectedItem()),
                        com.zoo.domain.model.enums.Diet.valueOf((String) dietCombo.getSelectedItem()),
                        com.zoo.domain.model.enums.ConservationStatus.valueOf((String) statusCombo.getSelectedItem()));
                createdSpecies = s;
                
            } else {
                species.setCommonName(commonField.getText().trim());
                species.setScientificName(scientificField.getText().trim());
                species.setAnimalType(com.zoo.domain.model.enums.AnimalType.valueOf((String) typeCombo.getSelectedItem()));
                species.setNativeRegion(com.zoo.domain.model.enums.Region.valueOf((String) regionCombo.getSelectedItem()));
                species.setPreferredHabitat(com.zoo.domain.model.enums.HabitatType.valueOf((String) habitatCombo.getSelectedItem()));
                species.setDiet(com.zoo.domain.model.enums.Diet.valueOf((String) dietCombo.getSelectedItem()));
                species.setConservationStatus(com.zoo.domain.model.enums.ConservationStatus.valueOf((String) statusCombo.getSelectedItem()));
                SpeciesService.getInstance().updateSpecies(species);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Species getCreatedSpecies() { return createdSpecies; }
}