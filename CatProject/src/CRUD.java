import java.io.*;
import java.util.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;

// The CRUD class manages Cat breed records, allowing users to Create, Read, Update, Delete
// and calculate suitability scores by interacting with a SQLite database.
public class CRUD {

    // --- Attributes ---
    private Connection connection = null; // Database Connection object

    // Kept for console menu functionality (assuming you still need the console app)
    private Scanner sc;
    private InputValidator validator;

    // --- Constructor ---
    public CRUD() {
        // Initialization for console input
        this.sc = new Scanner(System.in);
        this.validator = new InputValidator(sc);
    }

    // --- Database Connection ---

    // Establishes the database connection (Called from GUI's Load Data and Console)
    public boolean connect(String dbFilePath) {
        try {
            // Load the SQLite driver
            Class.forName("org.sqlite.JDBC");

            // Define the JDBC URL and establish the connection
            String url = "jdbc:sqlite:" + dbFilePath;
            this.connection = DriverManager.getConnection(url);

            System.out.println("Connection to SQLite established successfully.");
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("Error: SQLite JDBC Driver not found. Ensure the driver is included in your project.");
            return false;
        } catch (SQLException e) {
            System.err.println("Database connection failed. Check file path: " + e.getMessage());
            return false;
        }
    }

    // Ensures the Cat table exists in the database
    public void createTableIfNotExists() {
        String sql = "CREATE TABLE IF NOT EXISTS Cat ("
                + "breedID INTEGER PRIMARY KEY,"
                + "name TEXT NOT NULL,"
                + "origin TEXT,"
                + "averageWeightKg REAL,"
                + "lifespanYear INTEGER,"
                + "hypoallergenic BOOLEAN,"
                + "description TEXT,"
                + "energyLevel INTEGER,"
                + "suitabilityScore TEXT"
                + ");";

        if (connection == null) {
            System.err.println("Cannot create table: Not connected to a database.");
            return;
        }

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("Cat table structure is ready.");
        } catch (SQLException e) {
            System.err.println("Error creating table: " + e.getMessage());
        }
    }

    // --- Data Retrieval (Read) ---

    // Wrapper for the GUI/Console to retrieve all data
    public List<Cat> getCats() {
        return getAllCatsFromDatabase();
    }

    // Reads all Cat objects from the database
    public List<Cat> getAllCatsFromDatabase() {
        List<Cat> currentCats = new ArrayList<>();
        if (connection == null) {
            return currentCats; // Returns empty list if not connected
        }

        String sql = "SELECT * FROM Cat";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Construct Cat object from ResultSet data
                Cat cat = new Cat(
                        rs.getInt("breedID"),
                        rs.getString("name"),
                        rs.getString("origin"),
                        rs.getDouble("averageWeightKg"),
                        rs.getInt("lifespanYear"),
                        rs.getBoolean("hypoallergenic"),
                        rs.getString("description"),
                        rs.getInt("energyLevel"),
                        rs.getString("suitabilityScore")
                );
                currentCats.add(cat);
            }
        } catch (SQLException e) {
            System.err.println("Error reading data from database: " + e.getMessage());
        }
        return currentCats;
    }

    // --- Helper: Suitability Score ---
    private String calculateSuitability(double averageWeightKg, int lifespan, int energyLevel) {
        double avg = (averageWeightKg + lifespan + energyLevel) / 3.0;
        if (avg <= 2.5) return "Low";
        else if (avg <= 3.5) return "Medium";
        else return "High";
    }

    // --- CRUD Methods (SQL Implementation) ---

    // C - Create: Adds a new Cat object using SQL INSERT.
    public boolean addCat(int breedID, String name, String origin, double averageWeightKg, int lifespanYear,
                          boolean hypoallergenic, String description, int energyLevel) {
        if (connection == null) return false;

        String suitabilityScore = calculateSuitability(averageWeightKg, lifespanYear, energyLevel);

        String sql = "INSERT INTO Cat(breedID, name, origin, averageWeightKg, lifespanYear, hypoallergenic, description, energyLevel, suitabilityScore) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, breedID);
            pstmt.setString(2, name);
            pstmt.setString(3, origin);
            pstmt.setDouble(4, averageWeightKg);
            pstmt.setInt(5, lifespanYear);
            pstmt.setBoolean(6, hypoallergenic);
            pstmt.setString(7, description);
            pstmt.setInt(8, energyLevel);
            pstmt.setString(9, suitabilityScore);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            // Catches duplicate ID errors (Primary Key constraint) or other SQL errors
            System.err.println("Error adding cat: " + e.getMessage());
            return false;
        }
    }

    // U - Update: Updates a cat breed's details using SQL UPDATE.
    public boolean updateCat(int breedID, String newName, String newOrigin, double newWeight,
                             int newLifespan, boolean newHypoallergenic, String newDescription,
                             int newEnergyLevel) {
        if (connection == null) return false;

        String newScore = calculateSuitability(newWeight, newLifespan, newEnergyLevel);

        String sql = "UPDATE Cat SET name = ?, origin = ?, averageWeightKg = ?, lifespanYear = ?, hypoallergenic = ?, description = ?, energyLevel = ?, suitabilityScore = ? WHERE breedID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newName);
            pstmt.setString(2, newOrigin);
            pstmt.setDouble(3, newWeight);
            pstmt.setInt(4, newLifespan);
            pstmt.setBoolean(5, newHypoallergenic);
            pstmt.setString(6, newDescription);
            pstmt.setInt(7, newEnergyLevel);
            pstmt.setString(8, newScore);
            pstmt.setInt(9, breedID);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating cat: " + e.getMessage());
            return false;
        }
    }

    // D - Delete: Deletes a cat breed using SQL DELETE.
    public boolean deleteCat(int breedID) {
        if (connection == null) return false;

        String sql = "DELETE FROM Cat WHERE breedID = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, breedID);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting cat: " + e.getMessage());
            return false;
        }
    }

    // Custom Action: Calculates and updates the score using SQL.
    public String calculateSuitabilityScore(int breedID) {
        if (connection == null) return null;

        // 1. Get the current data needed for calculation
        String selectSql = "SELECT averageWeightKg, lifespanYear, energyLevel FROM Cat WHERE breedID = ?";

        try (PreparedStatement selectStmt = connection.prepareStatement(selectSql)) {
            selectStmt.setInt(1, breedID);
            ResultSet rs = selectStmt.executeQuery();

            if (rs.next()) {
                // Data found, perform calculation
                double weight = rs.getDouble("averageWeightKg");
                int lifespan = rs.getInt("lifespanYear");
                int energy = rs.getInt("energyLevel");

                String newScore = calculateSuitability(weight, lifespan, energy);

                // 2. Update the score in the database
                String updateSql = "UPDATE Cat SET suitabilityScore = ? WHERE breedID = ?";
                try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                    updateStmt.setString(1, newScore);
                    updateStmt.setInt(2, breedID);
                    updateStmt.executeUpdate();
                }
                return newScore; // Return the new calculated score
            }
        } catch (SQLException e) {
            System.err.println("Error in recalculating score: " + e.getMessage());
        }
        return null; // Cat not found or connection/SQL error
    }

    // --- File Loading Logic (Removed/Disabled for DB Phase) ---

    public int loadDataFromFile(String filePath) throws FileNotFoundException, DataParsingException {
        // This method is obsolete in the Database Phase
        throw new DataParsingException("File loading is disabled. Use the DB connection.");
    }


    // --- Console Menu Methods (Work with DB Logic Above) ---

    // Menu method to enter a new cat's data manually
    private void menuAddCatManual() {
        int breedID = validator.getInt("Enter Breed ID (numbers only): ");
        String name = validator.getNameOrOrigin("Enter Breed Name: ");
        String origin = validator.getNameOrOrigin("Enter Breed Origin: ");
        double averageWeightKg = validator.getDouble("Enter Breed Average Weight (kg): ");
        int lifespan = validator.getInt("Enter Breed Lifespan (years): ");
        boolean hypoallergenic = validator.getBoolean("Is the Breed Hypoallergenic (true/false): ");
        String description = validator.getGenericString("Enter Breed Description: ");
        int energyLevel = validator.getIntInRange("Enter Breed Energy Level (1-5): ", 1, 5);

        // Call the testable core logic (SQL INSERT)
        boolean success = addCat(breedID, name, origin, averageWeightKg, lifespan, hypoallergenic, description, energyLevel);

        if (success) {
            String suitabilityScore = calculateSuitability(averageWeightKg, lifespan, energyLevel);
            System.out.println("Cat breed added successfully to DB with Suitability Score: " + suitabilityScore);
        } else {
            System.out.println("Error: Cat ID " + breedID + " already exists or failed to save to DB. Add failed.");
        }
    }

    // Menu method to update an existing cat's data
    private void menuUpdateCat() {
        int breedID = validator.getInt("Enter Breed ID to update: ");

        String newName = validator.getNameOrOrigin("New Name: ");
        String newOrigin = validator.getNameOrOrigin("New Origin: ");
        double newWeight = validator.getDouble("New Average Weight (kg): ");
        int newLifespan = validator.getInt("New Lifespan (years): ");
        boolean newHypoallergenic = validator.getBoolean("New Hypoallergenic status (true/false): ");
        String newDescription = validator.getGenericString("New Description: ");
        int newEnergyLevel = validator.getIntInRange("New Energy Level (1-5): ", 1, 5);

        // Call the testable core logic (SQL UPDATE)
        boolean success = updateCat(breedID, newName, newOrigin, newWeight, newLifespan,
                newHypoallergenic, newDescription, newEnergyLevel);

        if (success) {
            System.out.println("Cat breed ID " + breedID + " updated successfully in DB!");
        } else {
            System.out.println("Error: Cat Breed ID " + breedID + " not found or failed to update DB!");
        }
    }

    // Menu method to delete a cat
    private void menuDeleteCat() {
        int breedID = validator.getInt("Enter Breed ID to delete: ");

        // Call the testable core logic (SQL DELETE)
        boolean removed = deleteCat(breedID);

        if (removed) {
            System.out.println("Cat Breed ID " + breedID + " deleted successfully from DB!");
        } else {
            System.out.println("Error: Cat Breed ID " + breedID + " not found! No record was deleted.");
        }
    }

    // Menu method for the custom action
    private void menuCalculateScore() {
        int breedID = validator.getInt("Enter Breed ID to calculate score for: ");

        // Call the testable core logic (SQL SELECT/UPDATE)
        String score = calculateSuitabilityScore(breedID);

        if (score != null) {
            System.out.println("Calculated Suitability Score for Cat ID " + breedID + " and updated in DB: " + score);
        } else {
            System.out.println("Error: Cat Breed ID " + breedID + " not found!");
        }
    }

    // Menu method to upload cat data from a file (OBSOLETE in Phase 4)
    private void menuUploadCatsFromFile() {
        System.out.println("File loading is obsolete in the Database Phase. Please connect to the database via the main menu.");
    }

    // R - Read: Returns a formatted string listing all cat breeds
    public String displayAll() {
        // Now fetches data from the DB
        List<Cat> currentCats = getCats();
        if (currentCats.isEmpty()) {
            return "No Cat Breed in the system or not connected to DB.";
        }
        StringBuilder result = new StringBuilder("\n--- Cat Breed List ---\n");
        for (Cat c : currentCats) {
            result.append(c.display()).append("\n");
        }
        return result.toString();
    }

    // Provides a menu to either upload cats from a file or enter data manually
    private void addCatMenu() {
        System.out.println("\n--- Add Cat Breed Menu ---");
        System.out.println("1. (OBSOLETE) Upload File - Use GUI to connect to DB instead.");
        System.out.println("2. Enter Data Manually");
        int option = validator.getIntInRange("Enter choice: ", 1, 2);
        switch (option) {
            case 1:
                menuUploadCatsFromFile();
                break;
            case 2:
                menuAddCatManual();
                break;
            default:
                break;
        }
    }

    // --- Main Menu (Console) ---
    public void runCat() {
        int choice;
        do {
            System.out.println("\n--- Cat Breed Management Menu ---\n");
            System.out.println("1. Connect to Database"); // New Option to connect
            System.out.println("2. Add Breed");
            System.out.println("3. View All Breeds");
            System.out.println("4. Update Breeds");
            System.out.println("5. Delete Breeds");
            System.out.println("6. Calculate Suitability Score (Custom Action)");
            System.out.println("7. Exit");

            choice = validator.getIntInRange("Enter choice: ", 1, 7);

            switch (choice) {
                case 1:
                    // New logic for console DB connection
                    String filePath = validator.getGenericString("Enter SQLite DB file path (e.g., CatBreeds.db): ");
                    if (connect(filePath)) {
                        createTableIfNotExists();
                        System.out.println("Database connection ready.");
                    } else {
                        System.out.println("Connection failed. Try again.");
                    }
                    break;
                case 2:
                    addCatMenu();
                    break;
                case 3:
                    System.out.println(displayAll());
                    break;
                case 4:
                    menuUpdateCat();
                    break;
                case 5:
                    menuDeleteCat();
                    break;
                case 6:
                    menuCalculateScore();
                    break;
                case 7:
                    System.out.println("Exiting system. Goodbye!");
                    break;
                default:
                    break;
            }
        } while (choice != 7);
        sc.close();
    }

    // --- Main Method ---
    public static void main(String[] args) {
        CRUD manager = new CRUD();
        manager.runCat();
    }
}