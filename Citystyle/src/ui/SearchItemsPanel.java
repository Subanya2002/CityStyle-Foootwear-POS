package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchItemsPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private DefaultTableModel searchModel;
    private JComboBox<Category> categoryFilterDropdown;
    private JTextField fBrand, fSize, fColor, fMinPrice, fMaxPrice;

    public SearchItemsPanel(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        // Search Filter Panel
        JPanel filterPanel = new JPanel(new GridBagLayout());
        filterPanel.setBorder(BorderFactory.createTitledBorder(null, "Search & Filter Options", 0, 0,
                new Font("Segoe UI", Font.BOLD, 14), UIUtils.PRIMARY_NAVY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        categoryFilterDropdown = new JComboBox<>();
        fBrand = new JTextField(12);
        fSize = new JTextField(5);
        fColor = new JTextField(10);
        fMinPrice = new JTextField(7);
        fMaxPrice = new JTextField(7);

        JButton btnSearch = new JButton("Search Inventory");
        UIUtils.styleButton(btnSearch, UIUtils.ROYAL_BLUE);
        JButton btnClear = new JButton("Clear Filters");
        UIUtils.styleButton(btnClear, Color.GRAY);

        // Layout Filters
        gbc.gridx = 0;
        gbc.gridy = 0;
        filterPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(categoryFilterDropdown, gbc);
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Brand:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(fBrand, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        filterPanel.add(new JLabel("Size:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(fSize, gbc);
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Color:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(fColor, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        filterPanel.add(new JLabel("Min Price:"), gbc);
        gbc.gridx = 1;
        filterPanel.add(fMinPrice, gbc);
        gbc.gridx = 2;
        filterPanel.add(new JLabel("Max Price:"), gbc);
        gbc.gridx = 3;
        filterPanel.add(fMaxPrice, gbc);

        gbc.gridx = 3;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnClear);
        btnPanel.add(btnSearch);
        filterPanel.add(btnPanel, gbc);

        // Result Table
        searchModel = new DefaultTableModel(
                new String[] { "ID", "Category", "Brand", "Model", "Price", "Disc%", "Stock Info" }, 0);
        JTable tbl = new JTable(searchModel);
        UIUtils.setupTableHeader(tbl);

        btnSearch.addActionListener(e -> {
            try {
                Category cat = (Category) categoryFilterDropdown.getSelectedItem();
                String catName = (cat != null && cat.getId() != -1) ? cat.getName() : null;
                Double minP = fMinPrice.getText().isEmpty() ? null : Double.parseDouble(fMinPrice.getText());
                Double maxP = fMaxPrice.getText().isEmpty() ? null : Double.parseDouble(fMaxPrice.getText());

                List<Product> filtered = inventoryDAO.searchProducts(catName, fBrand.getText(), fSize.getText(),
                        fColor.getText(), minP, maxP);
                updateTable(filtered);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for prices.");
            }
        });

        btnClear.addActionListener(e -> {
            fBrand.setText("");
            fSize.setText("");
            fColor.setText("");
            fMinPrice.setText("");
            fMaxPrice.setText("");
            categoryFilterDropdown.setSelectedIndex(0);
            searchModel.setRowCount(0);
        });

        add(filterPanel, BorderLayout.NORTH);
        add(new JScrollPane(tbl), BorderLayout.CENTER);
    }

    private void updateTable(List<Product> list) {
        searchModel.setRowCount(0);
        for (Product p : list) {
            StringBuilder stock = new StringBuilder();
            for (StockItem si : p.getStockVariations()) {
                stock.append(si.getSize()).append("/").append(si.getColor()).append("(").append(si.getQuantity())
                        .append(") ");
            }
            searchModel.addRow(new Object[] {
                    p.getId(), p.getCategory().getName(), p.getBrand(), p.getModel(),
                    "Rs." + p.getPrice(), p.getDiscount() + "%", stock.toString()
            });
        }
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            List<Category> categories = inventoryDAO.getAllCategories();
            categoryFilterDropdown.removeAllItems();
            categoryFilterDropdown.addItem(new Category(-1, "All Categories"));
            for (Category c : categories)
                categoryFilterDropdown.addItem(c);
        });
    }
}


