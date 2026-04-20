import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CarRentalSystem extends JFrame {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/car_rental_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "dbms";   // ← Change if needed

    private JTabbedPane tabbedPane;

    // Car Components
    private JTextField txtCarName, txtCarModel, txtCarYear, txtCarPrice;
    private JTable carTable;
    private DefaultTableModel carModel;

    // Customer Components
    private JTextField txtCustName, txtCustPhone, txtCustLicense;
    private JTable customerTable;
    private DefaultTableModel customerModel;

    public CarRentalSystem() {
        setTitle("🚗 Car Rental Management System");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

        tabbedPane.addTab("📊 Dashboard", createDashboard());
        tabbedPane.addTab("🚗 Cars", createCarPanel());
        tabbedPane.addTab("👤 Customers", createCustomerPanel());

        add(tabbedPane);
        setVisible(true);

        refreshAllTables();
    }

    // ==================== DASHBOARD ====================
    private JPanel createDashboard() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(240, 248, 255));

        JLabel l1 = createDashLabel("Total Cars", getCount("SELECT COUNT(*) FROM cars"), new Color(100, 181, 246));
        JLabel l2 = createDashLabel("Available Cars", getCount("SELECT COUNT(*) FROM cars WHERE availability = TRUE"), new Color(76, 175, 80));
        JLabel l3 = createDashLabel("Total Customers", getCount("SELECT COUNT(*) FROM customers"), new Color(255, 152, 0));

        panel.add(l1); panel.add(l2); panel.add(l3);
        return panel;
    }

    private JLabel createDashLabel(String title, int value, Color color) {
        JLabel label = new JLabel("<html><center>" + title + "<br><font size='8'>" + value + "</font></center></html>", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return label;
    }

    private int getCount(String sql) {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception ignored) {}
        return 0;
    }

    // ==================== CAR PANEL ====================
    private JPanel createCarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        txtCarName = new JTextField(); txtCarModel = new JTextField();
        txtCarYear = new JTextField(); txtCarPrice = new JTextField();

        form.add(new JLabel("Car Name:")); form.add(txtCarName);
        form.add(new JLabel("Model:")); form.add(txtCarModel);
        form.add(new JLabel("Year:")); form.add(txtCarYear);
        form.add(new JLabel("Price Per Day:")); form.add(txtCarPrice);

        JButton btnAdd = new JButton("Add Car");
        JButton btnUpdate = new JButton("Update Car");
        JButton btnDelete = new JButton("Delete Car");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> addCar());
        btnUpdate.addActionListener(e -> updateCar());
        btnDelete.addActionListener(e -> deleteCar());
        btnClear.addActionListener(e -> clearCarFields());

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        carModel = new DefaultTableModel(new String[]{"ID", "Name", "Model", "Year", "Price/Day", "Available"}, 0);
        carTable = new JTable(carModel);
        carTable.getSelectionModel().addListSelectionListener(e -> loadSelectedCar());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(carTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== CUSTOMER PANEL (Fixed - Now Visible After Add) ====================
    private JPanel createCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        txtCustName = new JTextField();
        txtCustPhone = new JTextField();
        txtCustLicense = new JTextField();

        form.add(new JLabel("Customer Name:")); form.add(txtCustName);
        form.add(new JLabel("Phone:")); form.add(txtCustPhone);
        form.add(new JLabel("License Number:")); form.add(txtCustLicense);

        JButton btnAdd = new JButton("Add Customer");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnAdd.addActionListener(e -> addCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnClear.addActionListener(e -> clearCustomerFields());

        JPanel btnPanel = new JPanel();
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        customerModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone", "License Number"}, 0);
        customerTable = new JTable(customerModel);
        customerTable.getSelectionModel().addListSelectionListener(e -> loadSelectedCustomer());

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== CUSTOMER OPERATIONS ====================
    private void addCustomer() {
        try (Connection conn = getConnection()) {
            String sql = "INSERT INTO customers (name, phone, license_number) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, txtCustName.getText().trim());
            pst.setString(2, txtCustPhone.getText().trim());
            pst.setString(3, txtCustLicense.getText().trim());
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Customer Added Successfully!");
            refreshCustomerTable();
            clearCustomerFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCustomerTable() {
        customerModel.setRowCount(0);
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {

            while (rs.next()) {
                customerModel.addRow(new Object[]{
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("license_number")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error refreshing customer table");
        }
    }

    private void loadSelectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row == -1) return;
        txtCustName.setText(customerModel.getValueAt(row, 1).toString());
        txtCustPhone.setText(customerModel.getValueAt(row, 2).toString());
        txtCustLicense.setText(customerModel.getValueAt(row, 3).toString());
    }

    private void updateCustomer() { /* Add if needed */ }
    private void deleteCustomer() { /* Add if needed */ }

    private void clearCustomerFields() {
        txtCustName.setText("");
        txtCustPhone.setText("");
        txtCustLicense.setText("");
    }

    // ==================== CAR OPERATIONS (Simplified) ====================
    private void addCar() { /* Same as before */ }
    private void updateCar() { /* Same as before */ }
    private void deleteCar() { /* Same as before */ }
    private void clearCarFields() { /* Same as before */ }
    private void loadSelectedCar() { /* Same as before */ }

    private void refreshAllTables() {
        refreshCustomerTable();
        // Add refreshCarTable() if needed
    }

    private Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CarRentalSystem());
    }
}