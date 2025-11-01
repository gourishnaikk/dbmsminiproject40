import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class RealEstateDashboard extends JFrame {
    JTabbedPane tabs;
    DefaultTableModel ownerModel, agentModel, buyerModel, propertyModel, saleModel;

    public RealEstateDashboard() {
        setTitle(" Real Estate Management System");
        setSize(950, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabs = new JTabbedPane();
        tabs.addTab("Owners", createCRUDPanel("Owner"));
        tabs.addTab("Agents", createCRUDPanel("Agent"));
        tabs.addTab("Buyers", createCRUDPanel("Buyer"));
        tabs.addTab("Properties", createPropertyPanel());
        tabs.addTab("Sales", createSalePanel());
        add(tabs);

        loadAllTables();
    }

    // ---------- Generic Panel for Owner, Agent, Buyer ----------
    private JPanel createCRUDPanel(String tableName) {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Name", "Contact"}, 0);
        JTable table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField id = new JTextField(4);
        JTextField name = new JTextField(10);
        JTextField contact = new JTextField(10);
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        form.add(new JLabel("ID:"));
        form.add(id);
        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Contact:"));
        form.add(contact);
        form.add(add);
        form.add(update);
        form.add(delete);
        panel.add(form, BorderLayout.SOUTH);

        // Button Actions
        add.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO " + tableName + " (Name, ContactNumber) VALUES (?, ?)")) {
                ps.setString(1, name.getText());
                ps.setString(2, contact.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Added Successfully!");
                reload(tableName, model);
            } catch (Exception ex) { showError(ex); }
        });

        update.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE " + tableName + " SET Name=?, ContactNumber=? WHERE " + tableName + "_id=?")) {
                ps.setString(1, name.getText());
                ps.setString(2, contact.getText());
                ps.setInt(3, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Updated Successfully!");
                reload(tableName, model);
            } catch (Exception ex) { showError(ex); }
        });

        delete.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM " + tableName + " WHERE " + tableName + "_id=?")) {
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Deleted Successfully!");
                reload(tableName, model);
            } catch (Exception ex) { showError(ex); }
        });

        // Click on row to fill text fields
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int i = table.getSelectedRow();
                id.setText(model.getValueAt(i, 0).toString());
                name.setText(model.getValueAt(i, 1).toString());
                contact.setText(model.getValueAt(i, 2).toString());
            }
        });

        if (tableName.equals("Owner")) ownerModel = model;
        if (tableName.equals("Agent")) agentModel = model;
        if (tableName.equals("Buyer")) buyerModel = model;

        return panel;
    }

    // ---------- Property Panel ----------
    private JPanel createPropertyPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        propertyModel = new DefaultTableModel(new String[]{"ID", "Type", "Address", "Price", "Owner"}, 0);
        JTable table = new JTable(propertyModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField id = new JTextField(4), type = new JTextField(8), addr = new JTextField(12),
                   price = new JTextField(6), owner = new JTextField(4);
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete");

        form.add(new JLabel("ID:")); form.add(id);
        form.add(new JLabel("Type:")); form.add(type);
        form.add(new JLabel("Address:")); form.add(addr);
        form.add(new JLabel("Price:")); form.add(price);
        form.add(new JLabel("Owner ID:")); form.add(owner);
        form.add(add); form.add(update); form.add(delete);
        panel.add(form, BorderLayout.SOUTH);

        add.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO Property (Owner_id, Type, Address, Price) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, Integer.parseInt(owner.getText()));
                ps.setString(2, type.getText());
                ps.setString(3, addr.getText());
                ps.setDouble(4, Double.parseDouble(price.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Property Added!");
                loadProperties();
            } catch (Exception ex) { showError(ex); }
        });

        update.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE Property SET Owner_id=?, Type=?, Address=?, Price=? WHERE Property_id=?")) {
                ps.setInt(1, Integer.parseInt(owner.getText()));
                ps.setString(2, type.getText());
                ps.setString(3, addr.getText());
                ps.setDouble(4, Double.parseDouble(price.getText()));
                ps.setInt(5, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Property Updated!");
                loadProperties();
            } catch (Exception ex) { showError(ex); }
        });

        delete.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM Property WHERE Property_id=?")) {
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Property Deleted!");
                loadProperties();
            } catch (Exception ex) { showError(ex); }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int i = table.getSelectedRow();
                id.setText(propertyModel.getValueAt(i, 0).toString());
                type.setText(propertyModel.getValueAt(i, 1).toString());
                addr.setText(propertyModel.getValueAt(i, 2).toString());
                price.setText(propertyModel.getValueAt(i, 3).toString());
                owner.setText(propertyModel.getValueAt(i, 4).toString());
            }
        });

        return panel;
    }

    // ---------- Sale Panel ----------
    private JPanel createSalePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        saleModel = new DefaultTableModel(new String[]{"ID", "Property ID", "Buyer ID", "SalePrice", "SaleDate"}, 0);
        JTable table = new JTable(saleModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout());
        JTextField id = new JTextField(4), prop = new JTextField(4), buyer = new JTextField(4),
                   price = new JTextField(6), date = new JTextField(10);
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"),Blank = new JButton("Blank");

        form.add(new JLabel("ID:")); form.add(id);
        form.add(new JLabel("Property ID:")); form.add(prop);
        form.add(new JLabel("Buyer ID:")); form.add(buyer);
        form.add(new JLabel("Price:")); form.add(price);
        form.add(new JLabel("Date:")); form.add(date);
        form.add(add); form.add(update); form.add(delete);
        panel.add(form, BorderLayout.SOUTH);

        add.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO Sale (Property_id, Buyer_id, SalePrice, SaleDate) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, Integer.parseInt(prop.getText()));
                ps.setInt(2, Integer.parseInt(buyer.getText()));
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.setString(4, date.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Sale Added!");
                loadSales();
            } catch (Exception ex) { showError(ex); }
        });

        update.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE Sale SET Property_id=?, Buyer_id=?, SalePrice=?, SaleDate=? WHERE Sale_id=?")) {
                ps.setInt(1, Integer.parseInt(prop.getText()));
                ps.setInt(2, Integer.parseInt(buyer.getText()));
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.setString(4, date.getText());
                ps.setInt(5, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Sale Updated!");
                loadSales();
            } catch (Exception ex) { showError(ex); }
        });

        delete.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("DELETE FROM Sale WHERE Sale_id=?")) {
                ps.setInt(1, Integer.parseInt(id.getText()));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, " Sale Deleted!");
                loadSales();
            } catch (Exception ex) { showError(ex); }
        });

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int i = table.getSelectedRow();
                id.setText(saleModel.getValueAt(i, 0).toString());
                prop.setText(saleModel.getValueAt(i, 1).toString());
                buyer.setText(saleModel.getValueAt(i, 2).toString());
                price.setText(saleModel.getValueAt(i, 3).toString());
                date.setText(saleModel.getValueAt(i, 4).toString());
            }
        });

        return panel;
    }

    // ---------- Load All ----------
    private void loadAllTables() {
        reload("Owner", ownerModel);
        reload("Agent", agentModel);
        reload("Buyer", buyerModel);
        loadProperties();
        loadSales();
    }

    private void reload(String table, DefaultTableModel model) {
        if (model == null) return;
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + table)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                model.addRow(row);
            }
        } catch (Exception e) { showError(e); }
    }

    private void loadProperties() {
        propertyModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT Property_id, Type, Address, Price, Owner_id FROM Property")) {
            while (rs.next()) {
                propertyModel.addRow(new Object[]{
                    rs.getInt("Property_id"), rs.getString("Type"), rs.getString("Address"),
                    rs.getDouble("Price"), rs.getInt("Owner_id")
                });
            }
        } catch (Exception e) { showError(e); }
    }

    private void loadSales() {
        saleModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Sale")) {
            while (rs.next()) {
                saleModel.addRow(new Object[]{
                    rs.getInt("Sale_id"), rs.getInt("Property_id"), rs.getInt("Buyer_id"),
                    rs.getDouble("SalePrice"), rs.getString("SaleDate")
                });
            }
        } catch (Exception e) { showError(e); }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        e.printStackTrace();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RealEstateDashboard().setVisible(true));
    }
}
