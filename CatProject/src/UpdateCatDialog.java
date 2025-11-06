import javax.swing.*;
import java.awt.*;

public class UpdateCatDialog extends JDialog {

    private final CatDMSApp parentApp;
    private final CRUD dms;
    private final Cat catToUpdate;

    // Components (Same as Add dialog)
    private final JTextField idField = new JTextField(5);
    private final JTextField nameField = new JTextField(15);
    private final JTextField originField = new JTextField(15);
    private final JTextField weightField = new JTextField(5);
    private final JTextField lifespanField = new JTextField(5);
    private final JCheckBox hypoCheckbox = new JCheckBox("Yes (Check if true)");
    private final JTextField descriptionField = new JTextField(20);
    private final JTextField energyField = new JTextField(5);

    public UpdateCatDialog(CatDMSApp parent, CRUD manager, Cat cat) {
        super(parent, "Update Cat Breed: ID " + cat.getBreedID(), true);
        this.parentApp = parent;
        this.dms = manager;
        this.catToUpdate = cat;

        setLayout(new BorderLayout());
        setSize(400, 450);
        setLocationRelativeTo(parent);

        setupFormPanel();
        loadCatData(); // CRITICAL: Pre-fill the fields with existing data

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> validateAndSave());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupFormPanel() {
        // ... (Re-use the same setupFormPanel logic as AddCatDialog) ...
        // [For brevity, assume you copy the code block from AddCatDialog.java]
        // The ID field should be disabled as it's the primary key
        idField.setEditable(false);
        // ... (copying form elements) ...

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // ID (Disabled)
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Breed ID (Fixed):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(idField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(nameField, gbc);

        // Origin
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Origin:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(originField, gbc);

        // Weight
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Weight (kg):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(weightField, gbc);

        // Lifespan
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Lifespan (Yrs):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(lifespanField, gbc);

        // Hypoallergenic
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Hypoallergenic:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(hypoCheckbox, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(descriptionField, gbc);

        // Energy Level
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Energy Level (1-5):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(energyField, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    // Loads the existing data into the fields
    private void loadCatData() {
        idField.setText(String.valueOf(catToUpdate.getBreedID()));
        nameField.setText(catToUpdate.getName());
        originField.setText(catToUpdate.getOrigin());
        weightField.setText(String.valueOf(catToUpdate.getAverageWeightKg()));
        lifespanField.setText(String.valueOf(catToUpdate.getLifespanYear()));
        hypoCheckbox.setSelected(catToUpdate.isHypoallergenic());
        descriptionField.setText(catToUpdate.getDescription());
        energyField.setText(String.valueOf(catToUpdate.getEnergyLevel()));
    }

    private void validateAndSave() {
        try {
            // 1. Basic Validation (Non-empty Strings)
            String name = nameField.getText().trim();
            String origin = originField.getText().trim();
            String description = descriptionField.getText().trim();

            if (name.isEmpty() || origin.isEmpty() || description.isEmpty()) {
                throw new IllegalArgumentException("Name, Origin, and Description fields cannot be empty.");
            }

            // 2. Numerical Parsing
            double weight = Double.parseDouble(weightField.getText().trim());
            int lifespan = Integer.parseInt(lifespanField.getText().trim());
            int energy = Integer.parseInt(energyField.getText().trim());

            // 3. Range and Business Logic Validation
            if (weight <= 0) throw new IllegalArgumentException("Weight must be a positive number.");
            if (lifespan <= 0) throw new IllegalArgumentException("Lifespan must be a positive number.");
            if (energy < 1 || energy > 5) throw new IllegalArgumentException("Energy Level must be between 1 and 5.");

            // 4. Update DMS
            boolean success = dms.updateCat(
                    catToUpdate.getBreedID(), // Use the original ID
                    name, origin, weight, lifespan,
                    hypoCheckbox.isSelected(), description, energy
            );

            if (success) {
                parentApp.refreshTable(); // Update the main table
                JOptionPane.showMessageDialog(this, "Cat Breed ID " + catToUpdate.getBreedID() + " updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error: Update failed. Cat ID not found (Internal error).", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Input Error: Please ensure all numerical fields (Weight, Lifespan, Energy) contain valid numbers.",
                    "Invalid Data", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Validation Error: " + e.getMessage(),
                    "Invalid Data", JOptionPane.ERROR_MESSAGE);
        }
    }
}
