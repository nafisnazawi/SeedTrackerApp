import java.util.Scanner;
import java.io.File;
import java.io.FileWriter;

public class SeedTrackerApp {
    static MyLinkedList seedList = new MyLinkedList();
    static MyQueue maintenanceQueue = new MyQueue();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        fileReader();

        System.out.println("\n========== INITIAL DATA LOADED ==========");
        displayAllData();

        int choice;
        do {
            displayMenu();
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                choice = 0;
            }

            if (choice == 1) {
                manualInsert();
                updateQueue();
            }
            else if (choice == 2) {
                updateHealthStatus();
                updateQueue();
            }
            else if (choice == 3) {
                displaySortedData();
            }
            else if (choice == 4) {
                displayQueueData();
            }
            else if (choice == 5) {
                calculateReadyTrees();
            }
            else if (choice == 6) {
                processFIFOQueue();
            }
            else if (choice == 7) {
                saveAllFiles();
            }
            else if (choice == 9) {
                System.out.println("Exiting program...");
            }
            else {
                System.out.println("Invalid choice! Please enter 1-7 or 9.");
            }

        } while(choice != 9);

        sc.close();
    }

    public static void displayMenu() {
        System.out.println("\n========== SEED TRACKER MENU ==========");
        System.out.println("1. Insert data (Manual Entry)");
        System.out.println("2. Update data (Edit Health)");
        System.out.println("3. Display all data (Sorted by ID)");
        System.out.println("4. Display Queue (Wilted Seeds)");
        System.out.println("5. Report: Ready Trees");
        System.out.println("6. Process Oldest Wilted Seed (FIFO)");
        System.out.println("7. Save Data (Primary + Queue Report)");
        System.out.println("9. Exit");
        System.out.print("Enter your choice: ");
    }

    public static void manualInsert() {
        System.out.println("\n--- MANUAL DATA ENTRY ---");
        System.out.print("Enter ID: (MUST BE CAPITALIZED): ");
        String id = sc.nextLine();

        if (seedList.findById(id) != null) {
            System.out.println("Error: ID " + id + " already exists!");
            return;
        }

        System.out.print("Enter Species: ");
        String species = sc.nextLine();
        System.out.print("Enter Date (YYYY-MM-DD): ");
        String date = sc.nextLine();
        System.out.print("Enter Quantity: ");
        int qty = Integer.parseInt(sc.nextLine());
        System.out.print("Readiness (r=ready, n=not): ");
        char ready = sc.nextLine().toLowerCase().charAt(0);
        System.out.print("Health (good/small defect/wilted): ");
        String health = sc.nextLine();
        System.out.print("Fertilized? (true/false): ");
        boolean fert = Boolean.parseBoolean(sc.nextLine());

        TreeSeed s = new TreeSeed(id, species, date, qty, ready, health, fert);
        seedList.addLast(s);
        System.out.println("New seed added successfully!");
    }

    public static void updateHealthStatus() {
        System.out.println("\n--- UPDATE HEALTH STATUS ---");
        System.out.print("Enter Seed ID to update: ");
        String id = sc.nextLine();

        TreeSeed seed = seedList.findById(id);
        if (seed == null) {
            System.out.println("Seed ID not found!");
            return;
        }

        System.out.println("Current health status: " + seed.getHealthStatus());
        System.out.print("Enter new health status (good/small defect/wilted): ");
        String newHealth = sc.nextLine();
        seed.setHealthStatus(newHealth);
        System.out.println("Health status updated successfully!");
    }

    public static void displaySortedData() {
        System.out.println("\n--- ALL SEEDS (Sorted by ID - Ascending) ---");
        MyLinkedList sortedList = seedList.copy();

        if (sortedList.head == null) {
            System.out.println("No seeds found!");
            return;
        }

        Node current = sortedList.head;
        Node index = null;
        TreeSeed temp;

        while (current != null) {
            index = current.next;
            while (index != null) {
                if (current.data.getSeedId().compareTo(index.data.getSeedId()) > 0) {
                    temp = current.data;
                    current.data = index.data;
                    index.data = temp;
                }
                index = index.next;
            }
            current = current.next;
        }
        sortedList.displayList();
    }

    public static void displayQueueData() {
        System.out.println("\n--- WILTED SEEDS (Priority Queue) ---");
        maintenanceQueue.displayQueue();
    }

    public static void calculateReadyTrees() {
        int readyCount = 0;
        int totalQuantity = 0;
        Node current = seedList.head;
        while (current != null) {
            if (current.data.getReadiness() == 'r' || current.data.getReadiness() == 'R') {
                readyCount++;
                totalQuantity += current.data.getPlantingQuantity();
            }
            current = current.next;
        }
        System.out.println("\n--- READY TREES REPORT ---");
        System.out.println("Number of seed types ready: " + readyCount);
        System.out.println("Total quantity of ready trees: " + totalQuantity);
    }

    public static void processFIFOQueue() {
        updateQueue();

        System.out.println("\n--- PROCESSING OLDEST WILTED SEED (FIFO) ---");
        if (maintenanceQueue.peek() == null) {
            System.out.println("The Queue is empty! No wilted seeds to process.");
            return;
        }

        TreeSeed patient = maintenanceQueue.dequeue();

        System.out.println("Processing Seed: " + patient.getSpecies() + " (ID: " + patient.getSeedId() + ")");
        System.out.println("Current Status: Wilted");

        System.out.print("Action Taken! Enter NEW status (e.g. Good, Dead): ");
        String newStatus = sc.nextLine();

        if(newStatus != null && !newStatus.isEmpty()) {
            patient.setHealthStatus(newStatus);
            System.out.println("Success! Status updated to: " + newStatus);
        } else {
            System.out.println("No status entered. It remains 'Wilted' and will return to queue next time.");
        }
    }

    public static void saveAllFiles() {
        System.out.println("\nSaving data...");
        try {
            FileWriter primaryWriter = new FileWriter("seed.txt");
            FileWriter queueWriter = new FileWriter("wilted_seeds.txt");

            queueWriter.write("ID,Species,Date,Health\n");

            Node current = seedList.head;
            int queueCount = 0;

            while (current != null) {
                TreeSeed s = current.data;

                primaryWriter.write(s.getSeedId() + "," + s.getSpecies() + "," + s.getPlantingDate() + "," +
                        s.getPlantingQuantity() + "," + s.getReadiness() + "," +
                        s.getHealthStatus() + "," + s.getFertilizerStat() + "\n");

                if (s.getHealthStatus().equalsIgnoreCase("wilted")) {
                    queueWriter.write(s.getSeedId() + "," + s.getSpecies() + "," +
                            s.getPlantingDate() + "," + s.getHealthStatus() + "\n");
                    queueCount++;
                }
                current = current.next;
            }

            primaryWriter.close();
            queueWriter.close();

            System.out.println("Saved Successfully!");
            System.out.println("- Primary DB: seed.txt");
            System.out.println("- Queue Report: wilted_seeds.txt (" + queueCount + " items)");

        } catch (Exception e) {
            System.out.println("Error saving files: " + e.getMessage());
        }
    }

    public static void displayAllData() {
        System.out.println("--- ALL SEEDS (Current List) ---");
        if (seedList.head == null) {
            System.out.println("No seeds found in the database.");
        } else {
            seedList.displayList();
        }
        System.out.println("=================================");
    }

    public static void fileReader() {
        System.out.println("Reading seed.txt...");
        try {
            File f = new File("seed.txt");
            if (!f.exists()) {
                System.out.println("seed.txt not found. Starting with empty list.");
                return;
            }

            Scanner fSc = new Scanner(f);
            while (fSc.hasNextLine()) {
                String line = fSc.nextLine();
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length < 7) continue;

                TreeSeed s = new TreeSeed(data[0].trim(), data[1].trim(), data[2].trim(),
                        Integer.parseInt(data[3].trim()), data[4].trim().charAt(0),
                        data[5].trim(), Boolean.parseBoolean(data[6].trim()));
                seedList.addLast(s);
            }
            fSc.close();
            System.out.println("File loaded successfully.");
            updateQueue();
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    public static void updateQueue() {
        maintenanceQueue = new MyQueue();
        Node current = seedList.head;
        while (current != null) {
            if (current.data.getHealthStatus().equalsIgnoreCase("wilted")) {
                maintenanceQueue.enqueue(current.data);
            }
            current = current.next;
        }
    }
}