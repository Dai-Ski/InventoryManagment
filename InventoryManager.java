import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * InventoryManager class handles the UI and database operations for the Inventory Management System.
 */
public class InventoryManager {
    static final String URL = "jdbc:mysql://YOUR_HOST:YOUR_PORT/YOUR_DB";
    static final String USER = "YOUR_USER";
    static final String PASS = "YOUR_PASSWORD";
    static final String[] COLUMNS = { "Product ID", "Product Name", "Price", "Quantity" };
    static JLabel statusLabel = new JLabel(" ");

    public static void main(String[] args) {
        JFrame frame = new JFrame("INVENTORY MANAGER");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 450);
        frame.setLayout(new BorderLayout());

        // Header Title
        JLabel titleLabel = new JLabel("Inventory Management System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(titleLabel, BorderLayout.NORTH);

        // Table 
        DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);
        JTable table = new JTable(model);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom UI (Inputs + Status)
        JPanel bottomContainer = new JPanel(new BorderLayout());
        JPanel inputPanel = new JPanel(new GridLayout(2, 1));

        JPanel addPanel = new JPanel();
        JTextField idField = new JTextField(4);
        JTextField nameField = new JTextField(8);
        JTextField priceField = new JTextField(5);
        JTextField qtyField = new JTextField(3);
        JButton addButton = new JButton("Add");
        JButton refreshButton = new JButton("Refresh");
        addPanel.add(new JLabel("ID:")); addPanel.add(idField);
        addPanel.add(new JLabel("Name:")); addPanel.add(nameField);
        addPanel.add(new JLabel("Price:")); addPanel.add(priceField);
        addPanel.add(new JLabel("Qty:")); addPanel.add(qtyField);
        addPanel.add(addButton);
        addPanel.add(refreshButton);

        JPanel deletePanel = new JPanel();
        JTextField deleteIdField = new JTextField(5);
        JButton deleteButton = new JButton("Delete");
        deletePanel.add(new JLabel("Delete ID:"));
        deletePanel.add(deleteIdField);
        deletePanel.add(deleteButton);

        inputPanel.add(addPanel);
        inputPanel.add(deletePanel);
        
        statusLabel.setForeground(Color.RED);
        bottomContainer.add(inputPanel, BorderLayout.CENTER);
        bottomContainer.add(statusLabel, BorderLayout.SOUTH);
        frame.add(bottomContainer, BorderLayout.SOUTH);

        // Action Listeners
        addButton.addActionListener(e -> addItem(idField.getText(), nameField.getText(), priceField.getText(), qtyField.getText(), model));
        deleteButton.addActionListener(e -> deleteItem(deleteIdField.getText(), model));
        refreshButton.addActionListener(e -> loadData(model));

        // Auto-Refresh Timer (1000ms)
        javax.swing.Timer refreshTimer = new javax.swing.Timer(1000, e -> loadData(model));
        refreshTimer.start();

        loadData(model); // Initial load
        frame.setVisible(true);
    }

    /**
     * Displays a temporary status message in the UI.
     * @param msg The message to display.
     */
    private static void showToast(String msg) {
        statusLabel.setText(msg);
        javax.swing.Timer timer = new javax.swing.Timer(3000, e -> statusLabel.setText(" "));
        timer.setRepeats(false);
        timer.start();
    }

    /**
     * Loads product data from the database into the table model.
     * @param model The table model to populate.
     */
    private static void loadData(DefaultTableModel model) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM products")) {
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getInt(4)});
            }
        } catch (Exception e) { 
            showToast("failure");
            System.out.println("failure"); 
        }
    }

    /**
     * Adds a new item to the inventory database.
     */
    private static void addItem(String id, String name, String price, String qty, DefaultTableModel model) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO products VALUES (?, ?, ?, ?)")) {
            pstmt.setInt(1, Integer.parseInt(id));
            pstmt.setString(2, name);
            pstmt.setDouble(3, Double.parseDouble(price));
            pstmt.setInt(4, Integer.parseInt(qty));
            pstmt.executeUpdate();
            loadData(model);
        } catch (Exception e) { 
            showToast("failure");
            System.out.println("failure"); 
        }
    }

    /**
     * Deletes an item from the inventory database by ID.
     */
    private static void deleteItem(String id, DefaultTableModel model) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("DELETE FROM products WHERE product_id = ?")) {
            pstmt.setInt(1, Integer.parseInt(id));
            pstmt.executeUpdate();
            loadData(model);
        } catch (Exception e) { 
            showToast("failure");
            System.out.println("failure"); 
        }
    }
}

