package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StockViewPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private DefaultTableModel stockModel;

    public StockViewPanel(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("Live Inventory Stock Status");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh Stock");
        UIUtils.styleButton(btnRefresh, UIUtils.ROYAL_BLUE);
        btnRefresh.addActionListener(e -> refreshData());
        topPanel.add(btnRefresh, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        stockModel = new DefaultTableModel(
                new String[] { "Stock ID", "Category", "Product", "Size", "Color", "Stock Qty", "Price", "Status" }, 0);
        JTable tblStock = new JTable(stockModel);
        tblStock.setAutoCreateRowSorter(true);
        UIUtils.setupTableHeader(tblStock);

        add(new JScrollPane(tblStock), BorderLayout.CENTER);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            stockModel.setRowCount(0);
            List<Product> products = inventoryDAO.getAllProducts();
            for (Product p : products) {
                for (StockItem si : p.getStockVariations()) {
                    String status = si.getQuantity() <= si.getReorderThreshold() ? "LOW STOCK" : "IN STOCK";
                    stockModel.addRow(new Object[] {
                            si.getId(),
                            p.getCategory().getName(),
                            p.getBrand() + " " + p.getModel(),
                            si.getSize(),
                            si.getColor(),
                            si.getQuantity(),
                            "Rs." + String.format("%.2f", p.getPrice()),
                            status
                    });
                }
            }
            repaint();
            revalidate();
        });
    }
}


