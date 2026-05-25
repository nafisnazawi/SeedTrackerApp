public class TreeSeed { 
    // Attributes describing the object     
    private String seedId;     
    private String species;      
    private String plantingDate;     
    private int plantingQuantity; 
    private char readiness; // ‘r’ ready / ‘n’ not ready 
    private String healthStatus; // ‘good’ / ‘small defect’ / ‘wilted’     
    private boolean fertilizerStat; // true/false 
     
    // Constructor 
    public TreeSeed(String seedId, String species, String plantingDate, int plantingQuantity, char readiness, String healthStatus, boolean fertilizerStat)  
        {   
        this.seedId = seedId;         
        this.species = species;         
        this.plantingDate = plantingDate;         
        this.plantingQuantity = plantingQuantity;         
        this.readiness = readiness;         
        this.healthStatus = healthStatus; 
        this.fertilizerStat = fertilizerStat; 
        } 
     // Default constructor      
    public void TreeSeed() {
         this.healthStatus = "good";              
         this.readiness = 'n' ; 
    } 
          //getter
     public String getSeedId () { return seedId; }          
     public String getSpecies() { return species; }       
     public String getPlantingDate() { return plantingDate; }      
     public int getPlantingQuantity() { return plantingQuantity; }      
     public char getReadiness() { return readiness; }      
     public String getHealthStatus() { return healthStatus; }      
     public boolean getFertilizerStat() { return fertilizerStat; }   
  
          //setter
     public void setSeedId (String seedId) { this.seedId = seedId; }      
     public void setSpecies(String species) { this.species = species; }      
     public void setPlantingDate(String plantingDate) { this.plantingDate = plantingDate; }      
     public void setPlantingQuantity(int plantingQuantity) { this.plantingQuantity = plantingQuantity; } 
     public void setReadiness(char readiness) { this.readiness = readiness; }      
     public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }      
     public void setFertilizerStat(boolean fertilizerStat) { this.fertilizerStat = fertilizerStat; }  
     
     
     // Method to display information       
     public void displayDetails() { 
              System.out.println("ID: " + seedId + " | Species: " + species + " | Date: " + plantingDate + "| Quantity: " + plantingQuantity + " | Fertilize Status: " + fertilizerStat + "| Health: " + healthStatus + " |  Readiness: " + readiness); 
         System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------"); 
     } 
     

     // Method to update the status of tre      
     public void updateHealth(String newStatus) {
         this.healthStatus = newStatus; 
        System.out.println("Tree ID " + seedId + " health status updated to: " + newStatus); 
         } 
     
 } 

