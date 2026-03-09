package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private Employee currentUser;
    private List<SaleItem> cart = new ArrayList<>();
    private DefaultTableModel cartModel;
    private DefaultTableModel searchModel;
    private JLabel lblTotal;
    private JButton btnOverride;
    private Runnable onSaleProcessed;
    private Timer notificationTimer;

    public BillingPanel(InventoryDAO inventoryDAO, Runnable onSaleProcessed) {
        this.inventoryDAO = inventoryDAO;
        this.onSaleProcessed = onSaleProcessed;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    public void setCurrentUser(Employee user) {
        this.currentUser = user;
        if (btnOverride != null) {
            if (currentUser instanceof Manager) {
                btnOverride.setText("Override Discount");
            } else {
                btnOverride.setText("Request Discount");
                startNotificationTimer();
            }
        }
    }

    private void initUI() {
        // LEFT SIDE: Search & Select
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setPreferredSize(new Dimension(500, 0));

        JPanel searchBox = new JPanel(new BorderLayout(5, 5));
        searchBox.setBorder(BorderFactory.createTitledBorder("Search Shoe (Brand/Model)"));
        JTextField txtBillSearch = new JTextField();
        JButton btnBillSearch = new JButton("Search");
        UIUtils.styleButton(btnBillSearch, UIUtils.ROYAL_BLUE);
        searchBox.add(txtBillSearch, BorderLayout.CENTER);
        searchBox.add(btnBillSearch, BorderLayout.EAST);

        searchModel = new DefaultTableModel(
                new String[] { "Select", "Stock ID", "Product", "Size", "Color", "Price", "Stock" }, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        JTable tblSearchResults = new JTable(searchModel);
        tblSearchResults.setAutoCreateRowSorter(true);
        UIUtils.setupTableHeader(tblSearchResults);

        btnBillSearch.addActionListener(e -> {
            String q = txtBillSearch.getText();
            List<Product> results = inventoryDAO.searchProducts(null, q, null, null, null, null);
            updateSearchResultTable(results);
        });

        JButton btnBillAdd = new JButton("Add Selected to Bill");
        UIUtils.styleButton(btnBillAdd, UIUtils.EMERALD_GREEN);
        btnBillAdd.addActionListener(e -> {
            boolean itemsAdded = false;
            for (int i = 0; i < searchModel.getRowCount(); i++) {
                Boolean isSelected = (Boolean) searchModel.getValueAt(i, 0);
                if (isSelected != null && isSelected) {
                    int stockId = (int) searchModel.getValueAt(i, 1);
                    String name = (String) searchModel.getValueAt(i, 2);
                    String size = (String) searchModel.getValueAt(i, 3);
                    String color = (String) searchModel.getValueAt(i, 4);
                    double price = Double.parseDouble(searchModel.getValueAt(i, 5).toString().replace("Rs.", ""));
                    int stockQty = (int) searchModel.getValueAt(i, 6);

                    // For multi-select, we'll default to 1 and let user edit later or just prompt
                    // once per item
                    String input = JOptionPane.showInputDialog(this,
                            "Enter Quantity for " + name + " (" + size + " " + color + ")\nAvailable: " + stockQty,
                            "1");

                    if (input != null && !input.isEmpty()) {
                        try {
                            int qty = Integer.parseInt(input);
                            if (qty > 0 && qty <= stockQty) {
                                SaleItem existing = null;
                                for (SaleItem item : cart) {
                                    if (item.getStockId() == stockId) {
                                        existing = item;
                                        break;
                                    }
                                }
                                if (existing != null) {
                                    existing.setQuantity(existing.getQuantity() + qty);
                                } else {
                                    cart.add(new SaleItem(stockId, name, size, color, qty, price));
                                }
                                itemsAdded = true;
                                searchModel.setValueAt(false, i, 0); // Uncheck after adding
                            } else {
                                JOptionPane.showMessageDialog(this, "Check stock for " + name);
                            }
                        } catch (NumberFormatException ex) {
                        }
                    }
                }
            }
            if (itemsAdded) {
                updateCartTable();
            } else {
                JOptionPane.showMessageDialog(this, "Please check 'Select' box for item(s) to add.");
            }
        });

        leftPanel.add(searchBox, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(tblSearchResults), BorderLayout.CENTER);
        leftPanel.add(btnBillAdd, BorderLayout.SOUTH);

        // RIGHT SIDE: Cart & Checkout
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        cartModel = new DefaultTableModel(new String[] { "Product", "Size", "Color", "Price", "Qty", "Subtotal" }, 0);
        JTable tblCart = new JTable(cartModel);
        tblCart.setAutoCreateRowSorter(true);
        UIUtils.setupTableHeader(tblCart);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Total & Payment on the Left
        JPanel totalAndPayment = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        lblTotal = new JLabel("<html>Total:<br>Rs.0.00</html>");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JComboBox<String> paymentMethod = new JComboBox<>(new String[] { "Cash", "Card" });
        paymentMethod.setPreferredSize(new Dimension(80, 30));
        totalAndPayment.add(lblTotal);
        totalAndPayment.add(paymentMethod);

        // Actions on the Right
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnClear = new JButton("Clear Cart");
        JButton btnCheckout = new JButton("<html><center>Print Bill &<br>Checkout</center></html>");
        btnOverride = new JButton("Override Discount");

        btnCheckout.setPreferredSize(new Dimension(160, 50));
        btnClear.setPreferredSize(new Dimension(110, 50));
        btnOverride.setPreferredSize(new Dimension(150, 50));

        UIUtils.styleButton(btnOverride, UIUtils.ROYAL_BLUE);
        UIUtils.styleButton(btnClear, UIUtils.CRIMSON_RED);
        UIUtils.styleButton(btnCheckout, UIUtils.EMERALD_GREEN);

        btnOverride.addActionListener(e -> {
            int row = tblCart.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select an item in the cart first.");
                return;
            }
            int modelRow = tblCart.convertRowIndexToModel(row);
            SaleItem item = cart.get(modelRow);

            String prompt = (currentUser instanceof Manager) ? "Enter New Discount %" : "Request New Discount %";
            String title = (currentUser instanceof Manager) ? "Manager Override" : "Cashier Request";

            String input = JOptionPane.showInputDialog(this, prompt + " for " + item.getProductName(), title,
                    JOptionPane.PLAIN_MESSAGE);
            if (input == null || input.isEmpty())
                return;

            try {
                double newDisc = Double.parseDouble(input);
                if (currentUser instanceof Manager) {
                    item.setPrice(item.getPrice() * (1 - newDisc / 100.0));
                    updateCartTable();
                    JOptionPane.showMessageDialog(this, "Discount manually overridden by Manager.");
                } else {
                    String message = JOptionPane.showInputDialog(this, "Enter reason for discount request:",
                            "Discount Request Message", JOptionPane.QUESTION_MESSAGE);
                    inventoryDAO.requestDiscount(item.getStockId(), Integer.parseInt(currentUser.getId()), newDisc,
                            message != null ? message : "");
                    item.setPendingDiscount(true);
                    JOptionPane.showMessageDialog(this, "Request sent to Manager! Please wait for approval.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Discount Value");
            }
        });

        btnClear.addActionListener(e -> {
            if (cart.isEmpty())
                return;
            int confirm = JOptionPane.showConfirmDialog(this, "Clear all items from cart?", "Confirm",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                cart.clear();
                updateCartTable();
            }
        });

        btnCheckout.addActionListener(e -> {
            if (cart.isEmpty())
                return;

            // If cashier, check for pending discounts
            if (!(currentUser instanceof Manager)) {
                boolean hasPending = false;
                for (SaleItem item : cart) {
                    if (item.isPendingDiscount()) {
                        String result = inventoryDAO.checkDiscountApproval(Integer.parseInt(currentUser.getId()),
                                item.getStockId());
                        if (result.startsWith("APPROVED:")) {
                            double discPerc = Double.parseDouble(result.split(":")[1]);
                            item.setPrice(item.getOriginalPrice() * (1 - discPerc / 100.0));
                            item.setPendingDiscount(false);
                            inventoryDAO.markRequestAsProcessed(Integer.parseInt(currentUser.getId()),
                                    item.getStockId());
                        } else if ("REJECTED".equalsIgnoreCase(result)) {
                            JOptionPane.showMessageDialog(this,
                                    "Discount for " + item.getProductName() + " was REJECTED by Manager.");
                            item.setPendingDiscount(false);
                            inventoryDAO.markRequestAsProcessed(Integer.parseInt(currentUser.getId()),
                                    item.getStockId());
                        } else {
                            hasPending = true;
                        }
                    }
                }
                if (hasPending) {
                    JOptionPane.showMessageDialog(this,
                            "Cannot Checkout: Waiting for Manager approval on some discounts.");
                    updateCartTable();
                    return;
                }
                updateCartTable();
            }

            double total = cart.stream().mapToDouble(SaleItem::getSubtotal).sum();
            String method = (String) paymentMethod.getSelectedItem();
            printReceipt(method, total);
            int userId = Integer.parseInt(currentUser.getId());
            if (inventoryDAO.processSale(userId, cart, method, total)) {
                cart.clear();
                updateCartTable();
                onSaleProcessed.run();
                JOptionPane.showMessageDialog(this, "Sale Completed!");
            }
        });

        actions.add(btnOverride);
        actions.add(btnClear);
        actions.add(btnCheckout);

        bottomPanel.add(totalAndPayment, BorderLayout.WEST);
        bottomPanel.add(actions, BorderLayout.EAST);

        rightPanel.add(new JScrollPane(tblCart), BorderLayout.CENTER);
        rightPanel.add(bottomPanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(500);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }

    public void updateSearchResultTable(List<Product> list) {
        if (searchModel == null)
            return;
        searchModel.setRowCount(0);
        for (Product p : list) {
            double finalPrice = p.getPrice() * (1 - p.getDiscount() / 100.0);
            for (StockItem si : p.getStockVariations()) {
                searchModel.addRow(new Object[] {
                        false,
                        si.getId(),
                        p.getBrand() + " " + p.getModel(),
                        si.getSize(),
                        si.getColor(),
                        "Rs." + String.format("%.2f", finalPrice),
                        si.getQuantity()
                });
            }
        }
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        double total = 0;
        for (SaleItem item : cart) {
            cartModel.addRow(new Object[] {
                    item.getProductName(), item.getSize(), item.getColor(),
                    "Rs." + String.format("%.2f", item.getPrice()),
                    item.getQuantity(), "Rs." + String.format("%.2f", item.getSubtotal())
            });
            total += item.getSubtotal();
        }
        lblTotal.setText("<html>Total:<br>Rs." + String.format("%.2f", total) + "</html>");
    }

    private void printReceipt(String method, double total) {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("         CITYSTYLE FOOTWEAR RECEIPT       \n");
        sb.append("==========================================\n");
        sb.append("Date: ").append(new java.util.Date()).append("\n");
        sb.append("Served by: ").append(currentUser != null ? currentUser.getName() : "Unknown").append("\n");
        sb.append("------------------------------------------\n");
        sb.append(String.format("%-20s %-8s %-5s %-10s\n", "Item", "Size/Col", "Qty", "Subtotal"));

        double totalDiscount = 0;
        for (SaleItem item : cart) {
            String details = item.getSize() + "/" + item.getColor();
            sb.append(String.format("%-20s %-8s %-5d Rs.%-10.2f\n",
                    item.getProductName(), details, item.getQuantity(), item.getSubtotal()));

            if (item.getPrice() < item.getOriginalPrice()) {
                double discountPerItem = item.getOriginalPrice() - item.getPrice();
                double itemDiscount = discountPerItem * item.getQuantity();
                totalDiscount += itemDiscount;
                sb.append(String.format("   (Discount: -Rs.%.2f)\n", itemDiscount));
            }
        }

        sb.append("------------------------------------------\n");
        if (totalDiscount > 0) {
            sb.append(String.format("Gross Total:  Rs.%.2f\n", total + totalDiscount));
            sb.append(String.format("Discount:     -Rs.%.2f\n", totalDiscount));
        }
        sb.append(String.format("NET TOTAL:    Rs.%.2f\n", total));
        sb.append("Payment Method: ").append(method).append("\n");
        sb.append("==========================================\n");
        sb.append("        THANK YOU FOR SHOPPING AT CITYSTYLE \n");
        sb.append("==========================================\n");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), "Digital Receipt",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            List<Product> products = inventoryDAO.getAllProducts();
            updateSearchResultTable(products);
            repaint();
            revalidate();
        });
    }

    private void startNotificationTimer() {
        if (notificationTimer != null && notificationTimer.isRunning())
            return;
        notificationTimer = new Timer(7000, e -> checkApprovalStatus());
        notificationTimer.start();
    }

    private void checkApprovalStatus() {
        if (currentUser == null || currentUser instanceof Manager)
            return;

        for (SaleItem item : cart) {
            if (item.isPendingDiscount()) {
                String result = inventoryDAO.checkDiscountApproval(Integer.parseInt(currentUser.getId()),
                        item.getStockId());
                if (result.startsWith("APPROVED:")) {
                    double discPerc = Double.parseDouble(result.split(":")[1]);
                    item.setPrice(item.getOriginalPrice() * (1 - discPerc / 100.0));
                    item.setPendingDiscount(false);
                    inventoryDAO.markRequestAsProcessed(Integer.parseInt(currentUser.getId()), item.getStockId());
                    updateCartTable();
                    JOptionPane.showMessageDialog(this,
                            "MANAGER APPROVED: " + discPerc + "% discount for " + item.getProductName());
                } else if ("REJECTED".equalsIgnoreCase(result)) {
                    item.setPendingDiscount(false);
                    inventoryDAO.markRequestAsProcessed(Integer.parseInt(currentUser.getId()), item.getStockId());
                    JOptionPane.showMessageDialog(this, "MANAGER REJECTED discount for " + item.getProductName());
                }
            }
        }
    }
}


