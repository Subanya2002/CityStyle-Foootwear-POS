package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import java.awt.*;

public class ReturnRequestPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private Employee currentUser;

    public ReturnRequestPanel(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        initUI();
    }

    public void setCurrentUser(Employee user) {
        this.currentUser = user;
    }

    private void initUI() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(),
                "Request Product Return (Awaiting Manager Approval)", 0, 0, new Font("Segoe UI", Font.BOLD, 16),
                Color.DARK_GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtSaleId = new JTextField(20);
        JTextField txtStockId = new JTextField(20);
        JTextField txtQty = new JTextField(20);
        JTextArea txtReason = new JTextArea(4, 20);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(txtReason);

        JButton btnSubmit = new JButton("Submit Return Request");
        UIUtils.styleButton(btnSubmit, UIUtils.ROYAL_BLUE);

        // Layout
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Sale ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtSaleId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Stock Item ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtStockId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Quantity to Return:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtQty, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        formPanel.add(new JLabel("Reason for Return:"), gbc);
        gbc.gridx = 1;
        formPanel.add(reasonScroll, gbc);

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(btnSubmit, gbc);

        btnSubmit.addActionListener(e -> {
            if (currentUser == null)
                return;
            try {
                String sid = txtSaleId.getText();
                String stid = txtStockId.getText();
                String q = txtQty.getText();
                String r = txtReason.getText();

                if (sid.isEmpty() || stid.isEmpty() || q.isEmpty() || r.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields.");
                    return;
                }

                inventoryDAO.requestReturn(Integer.parseInt(sid), Integer.parseInt(stid),
                        Integer.parseInt(q), r, Integer.parseInt(currentUser.getId()));

                JOptionPane.showMessageDialog(this, "Success: Return Request sent to Manager for approval.");
                txtSaleId.setText("");
                txtStockId.setText("");
                txtQty.setText("");
                txtReason.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Error: Sale ID, Stock ID, and Quantity must be numbers.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(formPanel, BorderLayout.NORTH);

        // Help panel
        JPanel helpPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        helpPanel.add(new JLabel(
                "<html><i>Note: Once submitted, the manager will review the request in the Management panel. <br>Approved returns will automatically update the stock levels.</i></html>"));
        add(helpPanel, BorderLayout.SOUTH);
    }
}


