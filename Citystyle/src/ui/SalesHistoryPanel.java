package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SalesHistoryPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private DefaultTableModel salesHistoryModel;

    public SalesHistoryPanel(InventoryDAO inventoryDAO) {
        this.inventoryDAO = inventoryDAO;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        initUI();
    }

    private void initUI() {
        salesHistoryModel = new DefaultTableModel(
                new String[] { "Sale ID", "Date", "Item", "Size", "Color", "Qty", "Price", "Method" }, 0);
        JTable tblHistory = new JTable(salesHistoryModel);
        UIUtils.setupTableHeader(tblHistory);

        add(new JLabel("Real-time Sales Item History", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(tblHistory), BorderLayout.CENTER);
    }

    public void refreshData() {
        if (salesHistoryModel == null)
            return;
        SwingUtilities.invokeLater(() -> {
            salesHistoryModel.setRowCount(0);
            List<Object[]> history = inventoryDAO.getSaleHistory();
            for (Object[] row : history) {
                salesHistoryModel.addRow(row);
            }
            repaint();
            revalidate();
        });
    }
}


