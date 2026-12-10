package laundry.shop.management.system;

import auth.SessionGuard;
import auth.AuthorizationService;
import auth.Permission;
import auth.UserSession;
import database.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Red
 */
public class OrderForm extends javax.swing.JFrame {

    private final UserSession session;

    public OrderForm() {
        this(null);
    }

    public OrderForm(UserSession session) {
        this.session = session;
        if (!SessionGuard.requireValidSession(session, this)) {
            return;
        }
        initComponents();
        loadOrders();
    }

    public UserSession getSession() {
        return session;
    }

    private void loadOrders() {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_VIEW, this)) return;
        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
            model.setRowCount(0);

            String sql = "SELECT id, customer_name, status FROM orders ORDER BY id DESC";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getString("status")
                });
            }

            rs.close();
            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
        }
    }

    private double calculateCost(double weight, String serviceType) {
        double rate = 0;
        switch (serviceType) {
            case "Regular Wash": rate = 30; break;
            case "Wash & Dry": rate = 50; break;
            case "Delicate": rate = 60; break;
            case "Comforter / Blanket": rate = 80; break;
            case "Rush Service": rate = 70; break;
            case "Dry Clean": rate = 90; break;
            default: rate = 30;
        }
        return weight * rate;
    }

    private double calculateAddonCost() {
        double addon = 0;
        if (jRadioButton1.isSelected()) addon += 20; // Fabcon
        if (jRadioButton2.isSelected()) addon += 30; // Bleach
        if (jRadioButton3.isSelected()) addon += 25; // Extra Rinse
        return addon;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        back = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        cusname = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        weight = new javax.swing.JTextField();
        jButton4 = new javax.swing.JButton();
        service = new javax.swing.JComboBox<>();
        jRadioButton1 = new javax.swing.JCheckBox();
        jRadioButton2 = new javax.swing.JCheckBox();
        jRadioButton3 = new javax.swing.JCheckBox();
        add = new javax.swing.JButton();
        update = new javax.swing.JButton();
        delete = new javax.swing.JButton();
        clear = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 255, 204));

        jPanel2.setBackground(new java.awt.Color(153, 255, 153));

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 24));
        jLabel1.setText("ORDERING AREA");

        back.setFont(new java.awt.Font("Tahoma", 1, 10));
        back.setText("back");
        back.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(back)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(328, 328, 328)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(back)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addContainerGap(45, Short.MAX_VALUE))
        );

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {},
            new String [] {"ORDER ID", "CUSTOMER", "STATUS"}
        ) {
            boolean[] canEdit = new boolean [] {false, false, false};
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jTable1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTable1MouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(jTable1);

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 11));
        jLabel2.setText("CUSTOMER :");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 11));
        jLabel3.setText("WEIGHT (KG) :");

        cusname.setFont(new java.awt.Font("Tahoma", 1, 10));

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 11));
        jLabel4.setText("ADD-ONS");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 11));
        jLabel5.setText("SERVICE :");

        weight.setFont(new java.awt.Font("Tahoma", 1, 10));

        jButton4.setFont(new java.awt.Font("Tahoma", 1, 10));
        jButton4.setText("browse");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        service.setFont(new java.awt.Font("Tahoma", 1, 11));
        service.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Regular Wash", "Wash & Dry", "Delicate", "Comforter / Blanket", "Rush Service", "Dry Clean" }));

        jRadioButton1.setBackground(new java.awt.Color(204, 255, 204));
        jRadioButton1.setFont(new java.awt.Font("Tahoma", 1, 11));
        jRadioButton1.setText("Fabcon (Php20)");

        jRadioButton2.setBackground(new java.awt.Color(204, 255, 204));
        jRadioButton2.setFont(new java.awt.Font("Tahoma", 1, 11));
        jRadioButton2.setText("Bleach (Php30)");

        jRadioButton3.setBackground(new java.awt.Color(204, 255, 204));
        jRadioButton3.setFont(new java.awt.Font("Tahoma", 1, 11));
        jRadioButton3.setText("Extra Rinse (Php25)");

        add.setFont(new java.awt.Font("Tahoma", 1, 11));
        add.setText("ADD ORDER");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addActionPerformed(evt);
            }
        });

        update.setFont(new java.awt.Font("Tahoma", 1, 11));
        update.setText("UPDATE");
        update.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateActionPerformed(evt);
            }
        });

        delete.setFont(new java.awt.Font("Tahoma", 1, 11));
        delete.setText("DELETE");
        delete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteActionPerformed(evt);
            }
        });

        clear.setFont(new java.awt.Font("Tahoma", 1, 11));
        clear.setText("CLEAR");
        clear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(50, 50, 50)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(weight, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cusname, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(service, 0, 214, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4))
                    .addComponent(jLabel4)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jRadioButton1)
                            .addComponent(jRadioButton2)
                            .addComponent(jRadioButton3))
                        .addGap(50, 50, 50)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(add, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(delete, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(update, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE)
                            .addComponent(clear, javax.swing.GroupLayout.DEFAULT_SIZE, 100, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 18, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 412, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel2)
                            .addComponent(cusname, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(weight, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(service, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jRadioButton1)
                            .addComponent(add)
                            .addComponent(update))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jRadioButton2)
                            .addComponent(delete)
                            .addComponent(clear))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jRadioButton3))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(34, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void backActionPerformed(java.awt.event.ActionEvent evt) {
        DashboardForm next = new DashboardForm(session);
        next.setVisible(true);
        this.dispose();
    }

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {
        // Browse customers
        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            String sql = "SELECT id, name FROM customers ORDER BY name";
            PreparedStatement pst = conn.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            StringBuilder sb = new StringBuilder();
            java.util.List<String> names = new java.util.ArrayList<>();
            while (rs.next()) {
                names.add(rs.getString("name"));
            }

            if (names.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No customers found! Please add customers first.");
            } else {
                String selected = (String) JOptionPane.showInputDialog(this,
                    "Select a customer:", "Browse Customers",
                    JOptionPane.PLAIN_MESSAGE, null,
                    names.toArray(), names.get(0));
                if (selected != null) {
                    cusname.setText(selected);
                }
            }

            rs.close();
            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void jTable1MouseClicked(java.awt.event.MouseEvent evt) {
        int row = jTable1.getSelectedRow();
        if (row >= 0) {
            int orderId = (int) jTable1.getValueAt(row, 0);
            try {
                Connection conn = DBconnection.getConnection();
                if (conn == null) return;

                String sql = "SELECT * FROM orders WHERE id = ?";
                PreparedStatement pst = conn.prepareStatement(sql);
                pst.setInt(1, orderId);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    cusname.setText(rs.getString("customer_name"));
                    weight.setText(String.valueOf(rs.getDouble("weight")));
                    service.setSelectedItem(rs.getString("service"));

                    String addonsStr = rs.getString("addons");
                    jRadioButton1.setSelected(addonsStr != null && addonsStr.contains("Fabcon"));
                    jRadioButton2.setSelected(addonsStr != null && addonsStr.contains("Bleach"));
                    jRadioButton3.setSelected(addonsStr != null && addonsStr.contains("Extra Rinse"));
                }

                rs.close();
                pst.close();
                conn.close();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void addActionPerformed(java.awt.event.ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_CREATE, this)) return;
        String customer = cusname.getText().trim();
        String weightStr = weight.getText().trim();

        if (customer.isEmpty() || weightStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in customer name and weight!");
            return;
        }

        double weightVal;
        try {
            weightVal = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid weight!");
            return;
        }

        String serviceType = service.getSelectedItem().toString();
        double weightCost = calculateCost(weightVal, serviceType);
        double addonCost = calculateAddonCost();
        double total = weightCost + addonCost;

        // Build addons string
        StringBuilder addons = new StringBuilder();
        if (jRadioButton1.isSelected()) addons.append("Fabcon,");
        if (jRadioButton2.isSelected()) addons.append("Bleach,");
        if (jRadioButton3.isSelected()) addons.append("Extra Rinse,");
        String addonStr = addons.length() > 0 ? addons.substring(0, addons.length() - 1) : "";

        // Get customer_id
        int customerId = 0;
        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            PreparedStatement pst = conn.prepareStatement("SELECT id FROM customers WHERE name = ?");
            pst.setString(1, customer);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) customerId = rs.getInt("id");
            rs.close();
            pst.close();

            String sql = "INSERT INTO orders (customer_id, customer_name, weight, service, addons, status, weight_cost, addon_cost, total_amount, payment_status) VALUES (?, ?, ?, ?, ?, 'Pending', ?, ?, ?, 'Unpaid')";
            pst = conn.prepareStatement(sql);
            pst.setInt(1, customerId);
            pst.setString(2, customer);
            pst.setDouble(3, weightVal);
            pst.setString(4, serviceType);
            pst.setString(5, addonStr);
            pst.setDouble(6, weightCost);
            pst.setDouble(7, addonCost);
            pst.setDouble(8, total);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Order added!\nWeight Cost: Php" + weightCost + "\nAdd-ons: Php" + addonCost + "\nTotal: Php" + total);
            clearFields();
            loadOrders();

            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void updateActionPerformed(java.awt.event.ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_UPDATE, this)) return;
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order to update!");
            return;
        }

        int orderId = (int) jTable1.getValueAt(row, 0);
        String customer = cusname.getText().trim();
        String weightStr = weight.getText().trim();

        if (customer.isEmpty() || weightStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        double weightVal;
        try {
            weightVal = Double.parseDouble(weightStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid weight!");
            return;
        }

        String serviceType = service.getSelectedItem().toString();
        double weightCost = calculateCost(weightVal, serviceType);
        double addonCost = calculateAddonCost();
        double total = weightCost + addonCost;

        StringBuilder addons = new StringBuilder();
        if (jRadioButton1.isSelected()) addons.append("Fabcon,");
        if (jRadioButton2.isSelected()) addons.append("Bleach,");
        if (jRadioButton3.isSelected()) addons.append("Extra Rinse,");
        String addonStr = addons.length() > 0 ? addons.substring(0, addons.length() - 1) : "";

        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            String sql = "UPDATE orders SET customer_name = ?, weight = ?, service = ?, addons = ?, weight_cost = ?, addon_cost = ?, total_amount = ? WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, customer);
            pst.setDouble(2, weightVal);
            pst.setString(3, serviceType);
            pst.setString(4, addonStr);
            pst.setDouble(5, weightCost);
            pst.setDouble(6, addonCost);
            pst.setDouble(7, total);
            pst.setInt(8, orderId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Order updated successfully!");
            clearFields();
            loadOrders();

            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void deleteActionPerformed(java.awt.event.ActionEvent evt) {
        if (!AuthorizationService.requirePermission(session, Permission.ORDER_DELETE, this)) return;
        int row = jTable1.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this order?", "Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int orderId = (int) jTable1.getValueAt(row, 0);

        try {
            Connection conn = DBconnection.getConnection();
            if (conn == null) return;

            String sql = "DELETE FROM orders WHERE id = ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, orderId);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Order deleted successfully!");
            clearFields();
            loadOrders();

            pst.close();
            conn.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void clearActionPerformed(java.awt.event.ActionEvent evt) {
        clearFields();
    }

    private void clearFields() {
        cusname.setText("");
        weight.setText("");
        service.setSelectedIndex(0);
        jRadioButton1.setSelected(false);
        jRadioButton2.setSelected(false);
        jRadioButton3.setSelected(false);
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(OrderForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                SessionGuard.openLogin();
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton add;
    private javax.swing.JButton back;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JButton clear;
    private javax.swing.JTextField cusname;
    private javax.swing.JButton delete;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JCheckBox jRadioButton1;
    private javax.swing.JCheckBox jRadioButton2;
    private javax.swing.JCheckBox jRadioButton3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JComboBox<String> service;
    private javax.swing.JButton update;
    private javax.swing.JTextField weight;
    // End of variables declaration//GEN-END:variables
}
