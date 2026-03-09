package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private UserDAO userDAO;
    private InventoryDAO inventoryDAO;
    private Runnable onInventoryChanged;
    private JComboBox<Category> comboCat;
    private Employee currentUser;
    private DefaultTableModel requestsModel;
    private DefaultTableModel returnRequestsModel;
    private DefaultTableModel suppliersModel;
    private JTabbedPane adminTabs;

    public AdminPanel(UserDAO userDAO, InventoryDAO inventoryDAO, Runnable onInventoryChanged) {
        this.userDAO = userDAO;
        this.inventoryDAO = inventoryDAO;
        this.onInventoryChanged = onInventoryChanged;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    public void setCurrentUser(Employee user) {
        this.currentUser = user;
    }

    private void initUI() {
        adminTabs = new JTabbedPane();

        adminTabs.addTab("User Accounts", new JScrollPane(createUserManagementPanel()));
        adminTabs.addTab("Categories & Pricing", new JScrollPane(createPricingPanel()));
        adminTabs.addTab("Inventory Controls", new JScrollPane(createInventoryControlPanel()));
        adminTabs.addTab("Discount Requests", new JScrollPane(createDiscountRequestsPanel()));
        adminTabs.addTab("Return Requests", new JScrollPane(createReturnRequestsPanel()));
        adminTabs.addTab("Manual Returns", new JScrollPane(createReturnsPanel()));

        add(adminTabs, BorderLayout.CENTER);
    }

    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panel.setBorder(BorderFactory.createTitledBorder("Manage Cashier Accounts"));

        JTextField uName = new JTextField(10);
        JTextField uPass = new JTextField(10);
        JTextField uFull = new JTextField(15);
        JButton btnCreateUser = new JButton("Create Cashier");
        UIUtils.styleButton(btnCreateUser, UIUtils.ROYAL_BLUE);

        btnCreateUser.addActionListener(e -> {
            if (uName.getText().isEmpty() || uPass.getText().isEmpty())
                return;
            userDAO.createCashier(uName.getText(), uPass.getText(), uFull.getText());
            JOptionPane.showMessageDialog(this, "Cashier account created successfully!");
            uName.setText("");
            uPass.setText("");
            uFull.setText("");
        });

        panel.add(new JLabel("Username:"));
        panel.add(uName);
        panel.add(new JLabel("Password:"));
        panel.add(uPass);
        panel.add(new JLabel("Full Name:"));
        panel.add(uFull);
        panel.add(btnCreateUser);
        return panel;
    }

    private JPanel createPricingPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Category Management
        JPanel catPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        catPanel.setBorder(BorderFactory.createTitledBorder("Manage Categories"));
        JTextField txtNewCat = new JTextField(15);
        JButton btnAddCat = new JButton("Add Category");
        UIUtils.styleButton(btnAddCat, UIUtils.ROYAL_BLUE);
        btnAddCat.addActionListener(e -> {
            if (txtNewCat.getText().isEmpty())
                return;
            inventoryDAO.addCategory(txtNewCat.getText());
            onInventoryChanged.run();
            JOptionPane.showMessageDialog(this, "Category Added!");
            txtNewCat.setText("");
        });
        catPanel.add(new JLabel("New Category:"));
        catPanel.add(txtNewCat);
        catPanel.add(btnAddCat);

        // Bulk Pricing
        JPanel pricingPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        pricingPanel.setBorder(BorderFactory.createTitledBorder("Bulk Promotional Pricing (Discount)"));
        comboCat = new JComboBox<>();
        refreshData();

        JTextField txtDisc = new JTextField(5);
        JButton btnApplyDisc = new JButton("Apply Discount %");
        UIUtils.styleButton(btnApplyDisc, UIUtils.EMERALD_GREEN);

        btnApplyDisc.addActionListener(e -> {
            Category c = (Category) comboCat.getSelectedItem();
            if (c == null || txtDisc.getText().isEmpty())
                return;
            double disc = Double.parseDouble(txtDisc.getText());
            inventoryDAO.bulkUpdateDiscount(c.getId(), disc);
            onInventoryChanged.run();
            JOptionPane.showMessageDialog(this, "Bulk Discount Applied to " + c.getName());
        });

        pricingPanel.add(new JLabel("Category:"));
        pricingPanel.add(comboCat);
        pricingPanel.add(new JLabel("Discount %:"));
        pricingPanel.add(txtDisc);
        pricingPanel.add(btnApplyDisc);

        panel.add(catPanel);
        panel.add(pricingPanel);
        return panel;
    }

    private JPanel createInventoryControlPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));

        // Stock & Threshold Adjustment
        JPanel adjustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        adjustPanel.setBorder(BorderFactory.createTitledBorder("Manual Stock & Threshold Adjustment"));

        JTextField txtStockId = new JTextField(5);
        JTextField txtNewQty = new JTextField(5);
        JTextField txtThreshold = new JTextField(5);
        JButton btnAdjust = new JButton("Update Stock & Threshold");
        UIUtils.styleButton(btnAdjust, UIUtils.ROYAL_BLUE);

        btnAdjust.addActionListener(e -> {
            try {
                int sid = Integer.parseInt(txtStockId.getText());
                if (!txtNewQty.getText().isEmpty()) {
                    inventoryDAO.adjustStock(sid, Integer.parseInt(txtNewQty.getText()));
                }
                if (!txtThreshold.getText().isEmpty()) {
                    inventoryDAO.updateReorderThreshold(sid, Integer.parseInt(txtThreshold.getText()));
                }
                onInventoryChanged.run();
                JOptionPane.showMessageDialog(this, "Inventory Updated!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Check Stock ID and values");
            }
        });

        adjustPanel.add(new JLabel("Stock Item ID:"));
        adjustPanel.add(txtStockId);
        adjustPanel.add(new JLabel("Qty:"));
        adjustPanel.add(txtNewQty);
        adjustPanel.add(new JLabel("Threshold:"));
        adjustPanel.add(txtThreshold);
        adjustPanel.add(btnAdjust);

        // Supplier Info
        JPanel supplierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        supplierPanel.setBorder(BorderFactory.createTitledBorder("Supplier Management"));
        JButton btnSupplier = new JButton("View Suppliers");
        UIUtils.styleButton(btnSupplier, UIUtils.ROYAL_BLUE);
        btnSupplier.addActionListener(e -> showSupplierManagementDialog());
        supplierPanel.add(btnSupplier);

        panel.add(adjustPanel);
        panel.add(supplierPanel);

        return panel;
    }

    private void showSupplierManagementDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Manage Suppliers", true);
        dialog.setLayout(new BorderLayout(10, 10));
        dialog.setSize(800, 500);
        dialog.setLocationRelativeTo(this);

        // Table
        suppliersModel = new DefaultTableModel(new String[] { "ID", "Name", "Contact", "Phone", "Email", "Address" },
                0);
        JTable tblSuppliers = new JTable(suppliersModel);
        UIUtils.setupTableHeader(tblSuppliers);
        refreshSuppliers();

        // Add Panel
        JPanel addPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Supplier"));
        JTextField txtName = new JTextField();
        JTextField txtContact = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAddr = new JTextField();
        JButton btnAdd = new JButton("Add Supplier");
        UIUtils.styleButton(btnAdd, UIUtils.EMERALD_GREEN);

        addPanel.add(new JLabel("Name:"));
        addPanel.add(txtName);
        addPanel.add(new JLabel("Contact Person:"));
        addPanel.add(txtContact);
        addPanel.add(new JLabel("Phone:"));
        addPanel.add(txtPhone);
        addPanel.add(new JLabel("Email:"));
        addPanel.add(txtEmail);
        addPanel.add(new JLabel("Address:"));
        addPanel.add(txtAddr);
        addPanel.add(new JLabel(""));
        addPanel.add(btnAdd);

        btnAdd.addActionListener(e -> {
            if (txtName.getText().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Name is required");
                return;
            }
            inventoryDAO.addSupplier(txtName.getText(), txtContact.getText(), txtPhone.getText(),
                    txtEmail.getText(), txtAddr.getText());
            refreshSuppliers();
            txtName.setText("");
            txtContact.setText("");
            txtPhone.setText("");
            txtEmail.setText("");
            txtAddr.setText("");
        });

        // Delete Button
        JButton btnDelete = new JButton("Delete Selected");
        UIUtils.styleButton(btnDelete, UIUtils.CRIMSON_RED);
        btnDelete.addActionListener(e -> {
            int row = tblSuppliers.getSelectedRow();
            if (row != -1) {
                int id = (int) suppliersModel.getValueAt(row, 0);
                inventoryDAO.deleteSupplier(id);
                refreshSuppliers();
            }
        });

        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.add(addPanel, BorderLayout.NORTH);
        rightPanel.add(btnDelete, BorderLayout.SOUTH);

        dialog.add(new JScrollPane(tblSuppliers), BorderLayout.CENTER);
        dialog.add(rightPanel, BorderLayout.EAST);
        dialog.setVisible(true);
    }

    private void refreshSuppliers() {
        if (suppliersModel != null) {
            suppliersModel.setRowCount(0);
            List<Supplier> suppliers = inventoryDAO.getAllSuppliers();
            for (Supplier s : suppliers) {
                suppliersModel.addRow(new Object[] { s.getId(), s.getName(), s.getContactPerson(), s.getPhone(),
                        s.getEmail(), s.getAddress() });
            }
        }
    }

    private JPanel createReturnsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        panel.setBorder(BorderFactory.createTitledBorder("Process Sale Return"));

        JTextField txtSaleId = new JTextField(5);
        JTextField txtStockId = new JTextField(5);
        JTextField txtQty = new JTextField(5);
        JTextField txtReason = new JTextField(20);
        JButton btnReturn = new JButton("Authorize Return");
        UIUtils.styleButton(btnReturn, UIUtils.CRIMSON_RED);

        btnReturn.addActionListener(e -> {
            if (currentUser == null)
                return;
            try {
                int sid = Integer.parseInt(txtSaleId.getText());
                int stid = Integer.parseInt(txtStockId.getText());
                int q = Integer.parseInt(txtQty.getText());
                if (inventoryDAO.processReturn(sid, stid, q, txtReason.getText(),
                        Integer.parseInt(currentUser.getId()))) {
                    onInventoryChanged.run();
                    JOptionPane.showMessageDialog(this, "Return Authorized and Stock Updated!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Input");
            }
        });

        panel.add(new JLabel("Sale ID:"));
        panel.add(txtSaleId);
        panel.add(new JLabel("Stock ID:"));
        panel.add(txtStockId);
        panel.add(new JLabel("Qty:"));
        panel.add(txtQty);
        panel.add(new JLabel("Reason:"));
        panel.add(txtReason);
        panel.add(btnReturn);

        return panel;
    }

    private JPanel createReturnRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Pending Return Requests from Cashiers"));

        returnRequestsModel = new DefaultTableModel(
                new String[] { "ID", "Cashier", "Sale ID", "Product", "Size/Col", "Qty", "Reason" }, 0);
        JTable tblReturns = new JTable(returnRequestsModel);
        UIUtils.setupTableHeader(tblReturns);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnApprove = new JButton("Approve & Update Stock");
        JButton btnReject = new JButton("Reject");
        UIUtils.styleButton(btnApprove, UIUtils.EMERALD_GREEN);
        UIUtils.styleButton(btnReject, UIUtils.CRIMSON_RED);

        btnApprove.addActionListener(e -> {
            int row = tblReturns.getSelectedRow();
            if (row != -1) {
                int id = (int) returnRequestsModel.getValueAt(row, 0);
                if (inventoryDAO.approveReturnRequest(id, Integer.parseInt(currentUser.getId()), "APPROVED")) {
                    onInventoryChanged.run();
                    JOptionPane.showMessageDialog(this, "Return Approved and Stock Restored.");
                }
            }
        });

        btnReject.addActionListener(e -> {
            int row = tblReturns.getSelectedRow();
            if (row != -1) {
                int id = (int) returnRequestsModel.getValueAt(row, 0);
                inventoryDAO.approveReturnRequest(id, Integer.parseInt(currentUser.getId()), "REJECTED");
                onInventoryChanged.run();
                JOptionPane.showMessageDialog(this, "Return Request Rejected.");
            }
        });

        btnPanel.add(btnApprove);
        btnPanel.add(btnReject);

        panel.add(new JScrollPane(tblReturns), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDiscountRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Pending Discount Requests from Cashiers"));

        requestsModel = new DefaultTableModel(
                new String[] { "ID", "Cashier", "Product", "Size/Color", "Disc%", "Message" }, 0);
        JTable tblRequests = new JTable(requestsModel);
        UIUtils.setupTableHeader(tblRequests);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnApprove = new JButton("Approve (Apply to Cart)");
        JButton btnReject = new JButton("Reject");
        UIUtils.styleButton(btnApprove, UIUtils.EMERALD_GREEN);
        UIUtils.styleButton(btnReject, UIUtils.CRIMSON_RED);

        btnApprove.addActionListener(e -> {
            int row = tblRequests.getSelectedRow();
            if (row != -1) {
                int id = (int) requestsModel.getValueAt(row, 0);
                inventoryDAO.approveDiscountRequest(id, Integer.parseInt(currentUser.getId()), "APPROVED");
                onInventoryChanged.run();
                JOptionPane.showMessageDialog(this, "Request APPROVED. Cashier should refresh their cart.");
            }
        });

        btnReject.addActionListener(e -> {
            int row = tblRequests.getSelectedRow();
            if (row != -1) {
                int id = (int) requestsModel.getValueAt(row, 0);
                inventoryDAO.approveDiscountRequest(id, Integer.parseInt(currentUser.getId()), "REJECTED");
                onInventoryChanged.run();
                JOptionPane.showMessageDialog(this, "Request REJECTED.");
            }
        });

        btnPanel.add(btnApprove);
        btnPanel.add(btnReject);

        panel.add(new JScrollPane(tblRequests), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            if (comboCat != null) {
                comboCat.removeAllItems();
                List<Category> categories = inventoryDAO.getAllCategories();
                for (Category c : categories)
                    comboCat.addItem(c);
            }
            if (requestsModel != null) {
                requestsModel.setRowCount(0);
                List<Object[]> requests = inventoryDAO.getPendingDiscountRequests();
                for (Object[] r : requests)
                    requestsModel.addRow(r);

                if (returnRequestsModel != null) {
                    returnRequestsModel.setRowCount(0);
                    List<Object[]> returnRequests = inventoryDAO.getPendingReturnRequests();
                    for (Object[] r : returnRequests)
                        returnRequestsModel.addRow(r);

                    updateTabBadges(requests.size(), returnRequests.size());
                } else {
                    updateTabBadges(requests.size(), 0);
                }
            }
            repaint();
            revalidate();
        });
    }

    private void updateTabBadges(int discCount, int returnCount) {
        for (int i = 0; i < adminTabs.getTabCount(); i++) {
            String title = adminTabs.getTitleAt(i);
            if (title.contains("Discount Requests")) {
                if (discCount > 0) {
                    adminTabs.setTitleAt(i,
                            "<html>Discount Requests <font color='red'>(<b>" + discCount + "</b>)</font></html>");
                } else {
                    adminTabs.setTitleAt(i, "Discount Requests");
                }
            } else if (title.contains("Return Requests")) {
                if (returnCount > 0) {
                    adminTabs.setTitleAt(i,
                            "<html>Return Requests <font color='red'>(<b>" + returnCount + "</b>)</font></html>");
                } else {
                    adminTabs.setTitleAt(i, "Return Requests");
                }
            }
        }
    }
}


