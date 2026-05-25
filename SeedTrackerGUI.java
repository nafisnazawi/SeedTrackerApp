import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;

public class SeedTrackerGUI extends JFrame {


    private MyLinkedList seedList = new MyLinkedList();
    private MyQueue maintenanceQueue = new MyQueue();


    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, speciesField, dateField, qtyField, healthField;
    private JCheckBox fertCheckBox;
    private JComboBox<String> readyBox;


    private final Color HEADER_COLOR = new Color(34, 139, 34);    // Forest Green
    private final Color ALT_ROW_COLOR = new Color(230, 255, 230); // Pale Green
    private final Color QUEUE_BTN_COLOR = new Color(220, 50, 50); // Red for "Delete" action
    private final Font  MAIN_FONT     = new Font("Segoe UI", Font.PLAIN, 16);
    private final Font  HEADER_FONT   = new Font("Segoe UI", Font.BOLD, 16);

    public SeedTrackerGUI() {

        setTitle("Tree Seed Tracker :P");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));


        fileReader();


        JPanel titlePanel = new JPanel(new GridBagLayout());
        titlePanel.setBackground(HEADER_COLOR);
        titlePanel.setPreferredSize(new Dimension(getWidth(), 70));

        JLabel titleLabel = new JLabel("Tree Seed Planting Tracker");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titlePanel.add(titleLabel);
        add(titlePanel, BorderLayout.NORTH);


        String[] columns = {"ID", "Species", "Date", "Qty", "Ready?", "Health", "Fertilized"};
        tableModel = new DefaultTableModel(columns, 0);

        table = new JTable(tableModel) {
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ALT_ROW_COLOR);
                }
                return c;
            }
        };

        table.setFont(MAIN_FONT);
        table.setRowHeight(40);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(HEADER_COLOR);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(scrollPane, BorderLayout.CENTER);

        refreshTable();


        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(new EmptyBorder(10, 20, 20, 20));


        JPanel formPanel = new JPanel(new GridLayout(2, 6, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(" New Entry "));
        formPanel.setBackground(Color.WHITE);

        idField = new JTextField(); speciesField = new JTextField();
        dateField = new JTextField(); qtyField = new JTextField();
        healthField = new JTextField();

        idField.setFont(MAIN_FONT); speciesField.setFont(MAIN_FONT);
        dateField.setFont(MAIN_FONT); qtyField.setFont(MAIN_FONT);
        healthField.setFont(MAIN_FONT);

        readyBox = new JComboBox<>(new String[]{"Ready", "Not Ready"});
        readyBox.setFont(MAIN_FONT); readyBox.setBackground(Color.WHITE);

        fertCheckBox = new JCheckBox("Fertilized?");
        fertCheckBox.setFont(MAIN_FONT); fertCheckBox.setBackground(Color.WHITE);

        formPanel.add(new JLabel("ID:"));        formPanel.add(idField);
        formPanel.add(new JLabel("Species:"));   formPanel.add(speciesField);
        formPanel.add(new JLabel("Date:"));      formPanel.add(dateField);
        formPanel.add(new JLabel("Qty:"));       formPanel.add(qtyField);
        formPanel.add(new JLabel("Ready?"));     formPanel.add(readyBox);
        formPanel.add(new JLabel("Health:"));    formPanel.add(healthField);
        formPanel.add(new JLabel("Status:"));    formPanel.add(fertCheckBox);
        formPanel.add(new JLabel(""));

        bottomPanel.add(formPanel, BorderLayout.CENTER);


        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));


        btnPanel.add(makeButton("Add Seed", HEADER_COLOR));
        btnPanel.add(makeButton("Update Selected", HEADER_COLOR));
        btnPanel.add(makeButton("Delete Oldest (FIFO)", QUEUE_BTN_COLOR));
        btnPanel.add(makeButton("View Queue", Color.ORANGE));
        btnPanel.add(makeButton("Save Data", Color.BLUE));
        btnPanel.add(makeButton("Search ID", Color.MAGENTA));

        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(180, 40));


        if(text.contains("Add")) b.addActionListener(e -> addAction());
        if(text.contains("Update")) b.addActionListener(e -> updateSelected());
        if(text.contains("Delete")) b.addActionListener(e -> processQueue());
        if(text.contains("View")) b.addActionListener(e -> showQueueWilted());
        if(text.contains("Save")) b.addActionListener(e -> savetoFile());
        if(text.contains("Search")) b.addActionListener(e -> searchAction());

        return b;
    }


    private void processQueue() {

        updateQueue();

        if (maintenanceQueue.peek() == null) {
            JOptionPane.showMessageDialog(this, "The Wilted Queue is empty! Nothing to do.");
            return;
        }


        TreeSeed patient = maintenanceQueue.dequeue();


        String newStatus = JOptionPane.showInputDialog(this,
                "FIFO ACTION: Removed " + patient.getSpecies() + " (" + patient.getSeedId() + ") from Queue.\n\n" +
                        "Please manually type the new status (e.g. Good):",
                "Good");

        if (newStatus != null && !newStatus.isEmpty()) {

            patient.setHealthStatus(newStatus);

            JOptionPane.showMessageDialog(this, "Success! Status updated to: " + newStatus);
            refreshTable();
        } else {

            JOptionPane.showMessageDialog(this, "Update cancelled. Item will return to Queue.");
        }
    }

    // --- OTHER ACTIONS ---

    private void addAction() {
        try {
            if (seedList.findById(idField.getText()) != null) {
                JOptionPane.showMessageDialog(this, "ID already exists!"); return;
            }
            TreeSeed s = new TreeSeed(
                    idField.getText(), speciesField.getText(), dateField.getText(),
                    Integer.parseInt(qtyField.getText()),
                    readyBox.getSelectedItem().equals("Ready") ? 'r' : 'n',
                    healthField.getText(), fertCheckBox.isSelected()
            );
            seedList.addLast(s);
            updateQueue();
            refreshTable();
            idField.setText(""); speciesField.setText("");
        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid Input!");
        }
    }

    private void updateSelected() {
        int row = table.getSelectedRow();
        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Select a row first."); return;
        }
        String id = (String)tableModel.getValueAt(row, 0);
        String currentHealth = (String)tableModel.getValueAt(row, 5);

        String newHealth = JOptionPane.showInputDialog(this, "Enter new health:", currentHealth);
        if(newHealth != null && !newHealth.isEmpty()) {
            seedList.findById(id).setHealthStatus(newHealth);
            updateQueue();
            refreshTable();
        }
    }

    private void showQueueWilted() {
        updateQueue();
        StringBuilder msg = new StringBuilder("--- Priority Queue (Wilted) ---\n");
        Node c = seedList.head;
        boolean found = false;
        while(c != null) {
            if(c.data.getHealthStatus().equalsIgnoreCase("wilted")) {
                msg.append(c.data.getSeedId()).append(" - ").append(c.data.getSpecies()).append("\n");
                found = true;
            }
            c = c.next;
        }
        if(!found) msg.append("(Queue is Empty)");
        JOptionPane.showMessageDialog(this, msg.toString());
    }

    private void savetoFile() {
        try {

            FileWriter primaryWriter = new FileWriter("seed.txt");
            FileWriter queueWriter = new FileWriter("wilted_seeds.txt");



            Node c = seedList.head;
            while(c != null) {
                TreeSeed s = c.data;


                primaryWriter.write(s.getSeedId() + "," + s.getSpecies() + "," + s.getPlantingDate() + "," +
                        s.getPlantingQuantity() + "," + s.getReadiness() + "," +
                        s.getHealthStatus() + "," + s.getFertilizerStat() + "\n");


                if(s.getHealthStatus().equalsIgnoreCase("wilted")) {
                    queueWriter.write(s.getSeedId() + "," + s.getSpecies() + "," +
                            s.getPlantingDate() + "," + s.getHealthStatus() + "\n");
                }

                c = c.next;
            }

            primaryWriter.close();
            queueWriter.close();

            JOptionPane.showMessageDialog(this, "Data Saved Successfully!\n\n" +
                    "1. Primary Inventory: seed.txt\n" +
                    "2. Queue Report: wilted_seeds.txt");

        } catch(Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving files: " + e.getMessage());
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        Node current = seedList.head;
        while (current != null) {
            TreeSeed s = current.data;
            tableModel.addRow(new Object[]{
                    s.getSeedId(), s.getSpecies(), s.getPlantingDate(),
                    s.getPlantingQuantity(), s.getReadiness(),
                    s.getHealthStatus(), s.getFertilizerStat()
            });
            current = current.next;
        }
    }

    public void fileReader() {
        try {
            File f = new File("seed.txt");
            if(!f.exists()) return;
            Scanner s = new Scanner(f);
            while(s.hasNextLine()) {
                String l = s.nextLine();
                if(l.isEmpty()) continue;
                String[] d = l.split(",");
                TreeSeed ts = new TreeSeed(d[0], d[1], d[2],
                        Integer.parseInt(d[3]), d[4].charAt(0), d[5], Boolean.parseBoolean(d[6]));
                seedList.addLast(ts);
            }
            s.close();
            updateQueue();
        } catch(Exception e) { System.out.println("Error reading file."); }
    }

    public void updateQueue() {
        maintenanceQueue = new MyQueue();
        Node c = seedList.head;
        while(c != null) {
            if(c.data.getHealthStatus().equalsIgnoreCase("wilted")) {
                maintenanceQueue.enqueue(c.data);
            }
            c = c.next;
        }
    }

    private void searchAction() {
        // 1. Get ID from User
        String id = JOptionPane.showInputDialog(this, "Enter Seed ID to Search:");
        if (id == null || id.trim().isEmpty()) return;

        // 2. SEARCH LOGIC (Linear Search Traversal)
        Node current = seedList.head;
        boolean found = false;

        while (current != null) {
            // Compare IDs (ignoring case)
            if (current.data.getSeedId().equalsIgnoreCase(id)) {
                // 3. Display Result
                TreeSeed s = current.data;
                String msg = "--- SEED FOUND ---\n" +
                        "Species: " + s.getSpecies() + "\n" +
                        "Date: " + s.getPlantingDate() + "\n" +
                        "Quantity: " + s.getPlantingQuantity() + "\n" +
                        "Health: " + s.getHealthStatus();

                JOptionPane.showMessageDialog(this, msg, "Search Result", JOptionPane.INFORMATION_MESSAGE);

                // Highlight the row in the table
                highlightRow(id);
                found = true;
                break;
            }
            current = current.next;
        }

        if (!found) {
            JOptionPane.showMessageDialog(this, "Seed ID '" + id + "' not found.", "Search Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Helper to select the row visually
    private void highlightRow(String id) {
        for (int i = 0; i < table.getRowCount(); i++) {
            if (table.getValueAt(i, 0).toString().equalsIgnoreCase(id)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SeedTrackerGUI());
    }
}