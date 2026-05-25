public class MyLinkedList {
    

    Node head;

    public void addLast(TreeSeed seed) {
        Node newNode = new Node(seed);

        if (head == null) {
            head = newNode;
        } else {
            Node current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
    }

    // Method to display all items
    public void displayList() {
        System.out.println("--- MASTER SEED LIST (LinkedList) ---");
        Node current = head;
        while (current != null) {
            current.data.displayDetails(); // Calls the method inside TreeSeed
            current = current.next;
        }
    }
     // Find seed by ID
    public TreeSeed findById(String id) {
        Node current = head;
        while (current != null) {
            if (current.data.getSeedId().equals(id)) {
                return current.data;
            }
            current = current.next;
        }
        return null;
    }

    public MyLinkedList copy() {
        MyLinkedList newList = new MyLinkedList();
        Node current = head;
        while (current != null) {
            TreeSeed original = current.data;

            TreeSeed copy = new TreeSeed(
                original.getSeedId(),
                original.getSpecies(),
                original.getPlantingDate(),
                original.getPlantingQuantity(),
                original.getReadiness(),
                original.getHealthStatus(),
                original.getFertilizerStat()
            );
            newList.addLast(copy);
            current = current.next;
        }
        return newList;
    }
}