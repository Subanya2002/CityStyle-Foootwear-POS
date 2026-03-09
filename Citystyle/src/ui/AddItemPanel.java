package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddItemPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private Runnable onItemAdded;
    private JComboBox<Category> categoryAddDropdown;
    private JTextField addBrand, addModel, addPrice, addSize, addColor, addQty, addDiscount;

    public AddItemPanel(InventoryDAO inventoryDAO, Runnable onItemAdded) {
        this.inventoryDAO = inventoryDAO;
        this.onItemAdded = onItemAdded;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        initUI();
    }

    private void initUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Add New Stock to Inventory", 0, 0, new Font("Segoe UI", Font.BOLD, 18), UIUtils.PRIMARY_NAVY));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        categoryAddDropdown = new JComboBox<>();
        addBrand = new JTextField(15);
        addModel = new JTextField(15);
        addPrice = new JTextField(10);
        addSize = new JTextField(5);
        addColor = new JTextField(10);
        addQty = new JTextField(5);
        addDiscount = new JTextField(5);

        JButton btnAdd = new JButton("Save Item to Database");
        UIUtils.styleButton(btnAdd, UIUtils.EMERALD_GREEN);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setPreferredSize(new Dimension(200, 40));

        JButton btnClear = new JButton("Clear Form");
        UIUtils.styleButton(btnClear, UIUtils.CRIMSON_RED);

        // Layout
        int row = 0;
        addFormField(formPanel, "Category:", categoryAddDropdown, gbc, row++);
        addFormField(formPanel, "Brand Name:", addBrand, gbc, row++);
        addFormField(formPanel, "Model Name:", addModel, gbc, row++);
        addFormField(formPanel, "Unit Price (Rs):", addPrice, gbc, row++);
        addFormField(formPanel, "Shoe Size:", addSize, gbc, row++);
        addFormField(formPanel, "Color:", addColor, gbc, row++);
        addFormField(formPanel, "Quantity:", addQty, gbc, row++);
        addFormField(formPanel, "Discount %:", addDiscount, gbc, row++);

        gbc.gridx = 1;
        gbc.gridy = row;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnClear);
        btnPanel.add(btnAdd);
        formPanel.add(btnPanel, gbc);

        btnAdd.addActionListener(e -> {
            try {
                Category c = (Category) categoryAddDropdown.getSelectedItem();
                if (c == null) {
                    JOptionPane.showMessageDialog(this, "Please select a category.");
                    return;
                }
                double disc = addDiscount.getText().isEmpty() ? 0.0 : Double.parseDouble(addDiscount.getText());
                Product p = new Product(0, addBrand.getText(), addModel.getText(), c,
                        Double.parseDouble(addPrice.getText()), disc);
                inventoryDAO.addProduct(p, Integer.parseInt(addSize.getText()), addColor.getText(),
                        Integer.parseInt(addQty.getText()));

                clearFields();
                onItemAdded.run();
                JOptionPane.showMessageDialog(this, "Product Added Successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: Please check if all fields are filled correctly.");
            }
        });

        btnClear.addActionListener(e -> clearFields());

        add(formPanel, BorderLayout.NORTH);

        // Information Panel
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        infoPanel.add(new JLabel(
                "<html><body style='width: 400px;'><b>Tip:</b> If the product already exists (Brand + Model), the new size/color variation will be added to it. Otherwise, a new product entry will be created.</body></html>"));
        add(infoPanel, BorderLayout.CENTER);
    }

    private void addFormField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void clearFields() {
        addBrand.setText("");
        addModel.setText("");
        addPrice.setText("");
        addSize.setText("");
        addColor.setText("");
        addQty.setText("");
        addDiscount.setText("");
        if (categoryAddDropdown.getItemCount() > 0)
            categoryAddDropdown.setSelectedIndex(0);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            List<Category> categories = inventoryDAO.getAllCategories();
            categoryAddDropdown.removeAllItems();
            for (Category c : categories)
                categoryAddDropdown.addItem(c);
        });
    }
}


