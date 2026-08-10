package com.zoo.ui.dialogs;

import com.zoo.domain.model.Animal;
import com.zoo.domain.model.Enclosure;
import com.zoo.domain.model.Species;
import com.zoo.domain.model.enums.Gender;
import com.zoo.domain.model.enums.HealthStatus;
import com.zoo.domain.service.AnimalService;
import com.zoo.domain.service.EnclosureService;
import com.zoo.domain.service.SpeciesService;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.ui.ZooTheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddEditAnimalDialog extends JDialog {
    private Animal animal;
    private Animal createdAnimal;   // support for Command pattern
    private JTextField nameField, birthField, weightField;
    private JComboBox<Species> speciesCombo;
    private JComboBox<String> genderCombo;
    private JComboBox<Enclosure> enclosureCombo;
    private JComboBox<HealthStatus> healthCombo;

    public AddEditAnimalDialog(Frame owner, Animal existing) {
        this.animal = existing;
        setTitle(existing == null ? "Add Individual Animal" : "Edit Individual Animal");
        setModal(true);
        setSize(550, 500);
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
        addField(panel, gbc, row++, "Species:", speciesCombo = new JComboBox<>());
        for (Species s : SpeciesService.getInstance().getAllSpecies()) speciesCombo.addItem(s);
        addField(panel, gbc, row++, "Gender:", genderCombo = new JComboBox<>(new String[]{"MALE", "FEMALE"}));
        addField(panel, gbc, row++, "Birth Date (YYYY-MM-DD):", birthField = new JTextField(LocalDate.now().toString()));
        addField(panel, gbc, row++, "Enclosure:", enclosureCombo = new JComboBox<>());
        for (Enclosure e : EnclosureService.getInstance().getAllEnclosures()) enclosureCombo.addItem(e);
        addField(panel, gbc, row++, "Weight (kg):", weightField = new JTextField("0"));
        addField(panel, gbc, row++, "Health Status:", healthCombo = new JComboBox<>(HealthStatus.values()));

        JButton saveBtn = ZooTheme.createStyledButton(animal == null ? "Add Animal" : "Update Animal");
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
        nameField.setText(animal.getName());
        for (int i = 0; i < speciesCombo.getItemCount(); i++) {
            Species s = speciesCombo.getItemAt(i);
            if (s != null && s.getId().equals(animal.getSpecies().getId())) { speciesCombo.setSelectedIndex(i); break; }
        }
        genderCombo.setSelectedItem(animal.getGender().name());
        birthField.setText(animal.getBirthDate().toString());
        String currentEncId = animal.getEnclosureId();
        for (int i = 0; i < enclosureCombo.getItemCount(); i++) {
            Enclosure e = enclosureCombo.getItemAt(i);
            if (e != null && e.getId().equals(currentEncId)) { enclosureCombo.setSelectedIndex(i); break; }
        }
        weightField.setText(String.valueOf(animal.getWeightKg()));
        healthCombo.setSelectedItem(animal.getHealthStatus());
    }

    private void save() {
        try {
            String name = nameField.getText().trim();
            Species species = (Species) speciesCombo.getSelectedItem();
            if (species == null) throw new IllegalArgumentException("Please select a species");
            Gender gender = Gender.valueOf((String) genderCombo.getSelectedItem());
            LocalDate birth = LocalDate.parse(birthField.getText().trim());
            Enclosure selectedEnc = (Enclosure) enclosureCombo.getSelectedItem();
            String enclosureId = (selectedEnc != null) ? selectedEnc.getId() : null;
            double weight = Double.parseDouble(weightField.getText().trim());
            HealthStatus health = (HealthStatus) healthCombo.getSelectedItem();

            ZooAbstractFactory factory = AnimalService.getInstance().getFactory();
            if (animal == null) {
                // NEW: only create the object, DO NOT add to service
                Animal newAnimal = factory.createAnimal(name, species, gender, birth, enclosureId, weight, health);
                createdAnimal = newAnimal;   // store for Command pattern
                // AnimalService.getInstance().addAnimal(newAnimal);   <-- REMOVED
            } else {
                animal.setName(name);
                animal.setSpecies(species);
                animal.setGender(gender);
                animal.setBirthDate(birth);
                animal.setEnclosureId(enclosureId);
                animal.setWeightKg(weight);
                animal.setHealthStatus(health);
                AnimalService.getInstance().updateAnimal(animal);   // edit still calls service directly
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public Animal getCreatedAnimal() {
        return createdAnimal;
    }
}