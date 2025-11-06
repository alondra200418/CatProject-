import javax.swing.*;
import java.awt.*;

public class AddCatDialog extends JDialog {

    private final CatDMSApp parentApp;
    private final CRUD dms;

    // GUI Components for all 9 Cat attributes
    private final JTextField idField = new JTextField(5);
    private final JTextField nameField = new JTextField(15);
    private final JTextField originField = new JTextField(15);
    private final JTextField weightField = new JTextField(5);
    private final JTextField lifespanField = new JTextField(5);
    private final JCheckBox hypoCheckbox = new JCheckBox("Yes (Check if true)");
    private final JTextField descriptionField = new JTextField(20);
    private final JTextField energyField = new JTextField(5);

    // Suitability field is calculated, not input, so it's not needed here.

    public AddCatDialog(CatDMSApp parent, CRUD manager) {
        super(parent, "Add New Cat Breed", true);
        this.parentApp = parent;
        this.dms = manager;

        setLayout(new BorderLayout());
        setSize(400, 450);
        setLocationRelativeTo(parent);

        setupFormPanel();

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save Cat");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> validateAndSave());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Add fields using your Cat class attributes
        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Breed ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Origin:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(originField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Weight (kg):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(weightField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Lifespan (Yrs):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(lifespanField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Hypoallergenic:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(hypoCheckbox, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(descriptionField, gbc);

        gbc.gridx = 0; gbc.gridy = row; formPanel.add(new JLabel("Energy Level (1-5):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; formPanel.add(energyField, gbc);

        add(formPanel, BorderLayout.CENTER);
    }

    // Input Validation (The "No Crashing" Requirement)
    private void validateAndSave() {
        try {
            // 1. Basic Validation (Non-empty Strings)
            String name = nameField.getText().trim();
            String origin = originField.getText().trim();
            String description = descriptionField.getText().trim();

            if (name.isEmpty() || origin.isEmpty() || description.isEmpty()) {
                throw new IllegalArgumentException("Name, Origin, and Description fields cannot be empty.");
            }

            // 2. Numerical Parsing (Prevents NumberFormatException crash)
            int id = Integer.parseInt(idField.getText().trim());
            double weight = Double.parseDouble(weightField.getText().trim());
            int lifespan = Integer.parseInt(lifespanField.getText().trim());
            int energy = Integer.parseInt(energyField.getText().trim());

            // 3. Range and Business Logic Validation
            if (id <= 0) throw new IllegalArgumentException("Breed ID must be a positive integer.");
            if (weight <= 0) throw new IllegalArgumentException("Weight must be a positive number.");
            if (lifespan <= 0) throw new IllegalArgumentException("Lifespan must be a positive number.");
            if (energy < 1 || energy > 5) throw new IllegalArgumentException("Energy Level must be between 1 and 5.");

            // 4. Save to DMS
            boolean success = dms.addCat(
                    id, name, origin, weight, lifespan,
                    hypoCheckbox.isSelected(), description, energy
            );

            if (success) {
                parentApp.refreshTable();
                JOptionPane.showMessageDialog(this, "New Cat Breed added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                // ID conflict failure
                JOptionPane.showMessageDialog(this, "Error: A cat with ID " + id + " already exists. Add failed.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Input Error: Please ensure all numerical fields (ID, Weight, Lifespan, Energy) contain valid numbers.",
                    "Invalid Data", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Validation Error: " + e.getMessage(),
                    "Invalid Data", JOptionPane.ERROR_MESSAGE);
        }
    }
}
