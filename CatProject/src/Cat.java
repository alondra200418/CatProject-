// The Cat Class models a cat breed with its attributes and characteristics
public class Cat {
    // Attributes
    private int breedID;
    private String name;
    private String origin;
    private double averageWeightKg;
    private int lifespanYear;
    private boolean hypoallergenic;
    private String description;
    private int energyLevel;
    private String suitabilityScore;

    // Constructor to create a new Cat object with all attributes initialized
    public Cat(int breedID, String name, String origin, double averageWeightKg, int lifespanYear,
               boolean hypoallergenic, String description, int energyLevel, String suitabilityScore) {
        this.breedID = breedID;
        this.name = name;
        this.origin = origin;
        this.averageWeightKg = averageWeightKg;
        this.lifespanYear = lifespanYear;
        this.hypoallergenic = hypoallergenic;
        this.description = description;
        this.energyLevel = energyLevel;
        this.suitabilityScore = suitabilityScore;
    }
    // Getters: methods to access private fields
    public int getBreedID() { return breedID; }
    public String getName() { return name; }
    public String getOrigin() { return origin; }
    public double getAverageWeightKg() { return averageWeightKg; }
    public int getLifespanYear() { return lifespanYear; }
    public boolean isHypoallergenic() { return hypoallergenic; }
    public String getDescription() { return description; }
    public int getEnergyLevel() { return energyLevel; }
    public String getSuitabilityScore() { return suitabilityScore; }

    // Setters: methods to update private fields
    public void setName(String name) { this.name = name; }
    public void setOrigin(String origin) { this.origin = origin; }
    public void setAverageWeightKg(double averageWeightKg) { this.averageWeightKg = averageWeightKg; }
    public void setLifespanYear(int lifespanYear) { this.lifespanYear = lifespanYear; }
    public void setHypoallergenic(boolean hypoallergenic) { this.hypoallergenic = hypoallergenic; }
    public void setDescription(String description) { this.description = description; }
    public void setEnergyLevel(int energyLevel) { this.energyLevel = energyLevel; }
    public void setSuitabilityScore(String suitabilityScore) { this.suitabilityScore = suitabilityScore; }

    // Returns a formatted string displaying all information about the cat breed
    public String display() {
        return String.format(
                "Breed ID: %02d\nName: %s\nOrigin: %s\nAverage Weight in Kg: %.2f\nAverage Life Span in Years: %d\nHypoallergenic: %b\nDescription: %s\nEnergy Level: %d\nSuitability Score: %s\n",
                breedID, name, origin, averageWeightKg, lifespanYear, hypoallergenic, description, energyLevel, suitabilityScore
        );
    }
}

