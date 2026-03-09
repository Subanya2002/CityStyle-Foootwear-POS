package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private DefaultTableModel productModel;
    private JButton btnDelete;

    public InventoryPanel(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // Simple Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JLabel title = new JLabel("Complete Inventory List");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(title, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Refresh Table");
        UIUtils.styleButton(btnRefresh, UIUtils.ROYAL_BLUE);
        btnRefresh.addActionListener(e -> refreshData());
        topPanel.add(btnRefresh, BorderLayout.EAST);

        // Table
        productModel = new DefaultTableModel(
                new String[] { "ID", "Category", "Brand", "Model", "Price", "Disc%", "Stock Info" },
                0);
        JTable tbl = new JTable(productModel);
        UIUtils.setupTableHeader(tbl);

        // Delete Button (Managed by setManagerView)
        btnDelete = new JButton("Delete Selected Product");
        UIUtils.styleButton(btnDelete, UIUtils.CRIMSON_RED);
        btnDelete.addActionListener(e -> {
            int row = tbl.getSelectedRow();
            if (row != -1) {
                int pid = (int) productModel.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete this product and all its stock?", "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    inventoryDAO.deleteProduct(pid);
                    refreshData();
                    JOptionPane.showMessageDialog(this, "Product Deleted!");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product from the table to delete.");
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnDelete);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public void setManagerView(boolean isManager) {
        // managerControlsPanel was removed, so this is now empty or handles delete
        // button
        // Control visibility of the delete button based on manager status
        if (btnDelete != null) {
            btnDelete.setVisible(isManager);
        }
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            List<Product> products = inventoryDAO.getAllProducts();
            updateInventoryTable(products);
        });
    }

    public void updateInventoryTable(List<Product> list) {
        productModel.setRowCount(0);
        for (Product p : list) {
            StringBuilder stockInfo = new StringBuilder();
            for (StockItem si : p.getStockVariations()) {
                stockInfo.append("S:").append(si.getSize()).append(" C:").append(si.getColor()).append(" Q:")
                        .append(si.getQuantity()).append(" | ");
            }
            productModel.addRow(new Object[] {
                    p.getId(), p.getCategory().getName(), p.getBrand(), p.getModel(),
                    "Rs." + p.getPrice(), p.getDiscount() + "%", stockInfo.toString()
            });
        }
        repaint();
        revalidate();
    }
}


