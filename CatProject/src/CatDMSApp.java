import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CatDMSApp extends JFrame {

    // --- Core GUI Components and DMS Object ---
    // Ensure CRUD class is correctly imported and in the project structure (Image 7bd744.png)
    private final CRUD dms = new CRUD();
    private JTable catTable;
    private JScrollPane tableScrollPane;

    // --- Column Names (Must match your Cat class) ---
    private final String[] columnNames = {
            "Breed ID", "Name", "Origin", "Weight (Kg)", "Lifespan (Yrs)",
            "Hypoallergenic", "Description", "Energy Level", "Suitability Score"
    };

    // --- Constructor ---
    public CatDMSApp() {
        super("Cat Data Management System - Phase 4 GUI (Database)");

        // 1. Setup Frame
        this.setLayout(new BorderLayout(5, 5));
        this.setSize(1000, 700);
        // Ensure this constant is correctly imported or defined. If you had issues earlier,
        // you might use JFrame.EXIT_ON_CLOSE or javax.swing.WindowConstants.EXIT_ON_CLOSE.
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 2. Setup Panels and Components
        setupMainPanels();
        setupActionListeners();

        // 3. Initial Display
        // Initialize the table structure, but it will be empty until connected.
        // We will load data inside handleLoadData() after connection is successful.
        // refreshTable(); // Removed: Don't refresh empty table initially.
        this.setVisible(true);
    }

    // --- Setup Layout (No changes needed here) ---
    private void setupMainPanels() {
        // --- Control Panel (NORTH) ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        this.add(controlPanel, BorderLayout.NORTH);

        // Buttons
        JButton loadDataButton = new JButton("Connect to Database"); // Changed button text
        JButton addButton = new JButton("Add New Cat");
        JButton deleteButton = new JButton("Remove Cat");
        JButton updateButton = new JButton("Update Cat");
        JButton customActionButton = new JButton("Recalculate Score");
        JButton exitButton = new JButton("Exit");

        controlPanel.add(loadDataButton);
        controlPanel.add(addButton);
        controlPanel.add(deleteButton);
        controlPanel.add(updateButton);
        controlPanel.add(customActionButton);
        controlPanel.add(exitButton);

        // --- Table Display Panel (CENTER) ---
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            // Make cells uneditable directly
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        catTable = new JTable(tableModel);
        tableScrollPane = new JScrollPane(catTable);
        this.add(tableScrollPane, BorderLayout.CENTER);
    }

    // --- Action Listeners (Only loadDataButton's handler changes) ---
    private void setupActionListeners() {
        // Get buttons from the North panel
        JPanel controlPanel = (JPanel) ((BorderLayout) this.getContentPane().getLayout()).getLayoutComponent(BorderLayout.NORTH);
        JButton loadDataButton = (JButton) controlPanel.getComponent(0);
        JButton addButton = (JButton) controlPanel.getComponent(1);
        JButton deleteButton = (JButton) controlPanel.getComponent(2);
        JButton updateButton = (JButton) controlPanel.getComponent(3);
        JButton customActionButton = (JButton) controlPanel.getComponent(4);
        JButton exitButton = (JButton) controlPanel.getComponent(5);

        // CRUD & Validation Handlers
        loadDataButton.addActionListener(e -> handleLoadData()); // <-- This calls the modified method
        addButton.addActionListener(e -> new AddCatDialog(this, dms).setVisible(true));
        deleteButton.addActionListener(e -> handleDeleteCat());
        updateButton.addActionListener(e -> handleUpdateCat());
        customActionButton.addActionListener(e -> handleCustomAction());
        exitButton.addActionListener(e -> System.exit(0));
    }

    // --- Helper Methods (CRUD Wrappers for GUI) ---

    // **Load Data (MODIFIED for Database Connection)**
    private void handleLoadData() {
        // Test 2 Requirement: Prompt user for database location
        String filePath = JOptionPane.showInputDialog(this, "Enter the SQLite database file path (e.g., CatBreeds.db):", "Connect to Database", JOptionPane.QUESTION_MESSAGE);

        if (filePath == null || filePath.trim().isEmpty()) {
            if (filePath != null) {
                // Test 2 Requirement: Handle blank/improper details
                JOptionPane.showMessageDialog(this, "File path cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        // Attempt to connect using the new CRUD method
        if (dms.connect(filePath)) {
            // Optional: Ensure the table structure exists in the DB file
            dms.createTableIfNotExists();

            // *** FIX IS HERE: Call refreshTable() AFTER successful connection ***
            refreshTable();
            JOptionPane.showMessageDialog(this, "Successfully connected to the database and loaded data!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            // Test 2 Requirement: Handle connection failure
            JOptionPane.showMessageDialog(this, "Failed to connect to the database. Check the path and driver.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // **Delete Cat (No changes needed, but will rely on Step 3 for SQL execution)**
    private void handleDeleteCat() {
        int selectedRow = catTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a cat from the table to delete.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // The ID is in the first column (index 0)
        String idString = catTable.getValueAt(selectedRow, 0).toString();
        int catIdToDelete;

        try {
            catIdToDelete = Integer.parseInt(idString);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Error: Invalid ID format in the table data.", "Internal Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Cat ID: " + catIdToDelete + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // dms.deleteCat will execute SQL in Step 3
            if (dms.deleteCat(catIdToDelete)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Cat ID " + catIdToDelete + " deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                // Requirement 5: Handling case where record isn't found/deleted
                JOptionPane.showMessageDialog(this, "Error: Cat ID " + catIdToDelete + " not found or connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // **Update Cat (No changes needed, but will rely on Step 3 for SQL execution)**
    private void handleUpdateCat() {
        int selectedRow = catTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a cat from the table to update.", "Selection Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // The ID is in the first column (index 0)
        int breedID;
        try {
            // Need to handle table data type from object to int
            breedID = (Integer) catTable.getValueAt(selectedRow, 0);
        } catch (ClassCastException e) {
            JOptionPane.showMessageDialog(this, "Internal error reading selected ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // We use the CRUD method to fetch the single Cat object by ID
        // NOTE: You need a method like `CRUD.getCatByID(int id)` for efficiency,
        // but since your current `dms.getCats()` reads all data, we will stick to that logic for now.
        Cat catToUpdate = null;
        for (Cat cat : dms.getCats()) {
            if (cat.getBreedID() == breedID) {
                catToUpdate = cat;
                break;
            }
        }

        if (catToUpdate != null) {
            // Launch the Update Dialog, passing the existing Cat object
            new UpdateCatDialog(this, dms, catToUpdate).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Error: Selected cat ID not found in system.", "Internal Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // **Custom Action (No changes needed, but will rely on Step 3 for SQL execution)**
    private void handleCustomAction() {
        String idString = JOptionPane.showInputDialog(this, "Enter Breed ID to recalculate its Suitability Score:", "Custom Action", JOptionPane.QUESTION_MESSAGE);

        if (idString == null || idString.trim().isEmpty()) {
            return;
        }

        try {
            int breedID = Integer.parseInt(idString.trim());

            // Call your core logic method (will execute SQL in Step 3)
            String newScore = dms.calculateSuitabilityScore(breedID);

            if (newScore != null) {
                refreshTable(); // Update table with the new score
                JOptionPane.showMessageDialog(this,
                        "Suitability Score for Cat ID " + breedID + " recalculated to: " + newScore,
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Error: Cat ID " + breedID + " not found or connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid input. Please enter a valid integer for Breed ID.", "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // **Display Data (Test 3)**
    public void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) catTable.getModel();
        model.setRowCount(0); // Clears all rows from the table

        // Retrieves all data from the database via the dms.getCats() wrapper
        List<Cat> currentCats = dms.getCats();

        for (Cat cat : currentCats) {
            model.addRow(new Object[]{
                    cat.getBreedID(),
                    cat.getName(),
                    cat.getOrigin(),
                    cat.getAverageWeightKg(),
                    cat.getLifespanYear(),
                    cat.isHypoallergenic() ? "Yes" : "No", // Format boolean
                    cat.getDescription(),
                    cat.getEnergyLevel(),
                    cat.getSuitabilityScore()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CatDMSApp::new);
    }
}