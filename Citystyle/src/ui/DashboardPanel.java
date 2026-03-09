package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private InventoryDAO inventoryDAO;
    private UserDAO userDAO;
    private Runnable onLogout;

    private JTabbedPane mainTabs;
    private InventoryPanel inventoryPanel;
    private SearchItemsPanel searchItemsPanel;
    private AddItemPanel addItemPanel;
    private BillingPanel billingPanel;
    private SalesHistoryPanel salesHistoryPanel;
    private AdminPanel adminPanel;
    private StockViewPanel stockViewPanel;
    private ReturnRequestPanel returnRequestPanel;
    private Timer notificationTimer;

    private Employee currentUser;
    private JLabel lblBrand;

    public DashboardPanel(InventoryDAO inventoryDAO, UserDAO userDAO, Runnable onLogout) {
        this.inventoryDAO = inventoryDAO;
        this.userDAO = userDAO;
        this.onLogout = onLogout;

        setLayout(new BorderLayout());

        // Initialize Sub-Panels
        inventoryPanel = new InventoryPanel(this.inventoryDAO);
        searchItemsPanel = new SearchItemsPanel(this.inventoryDAO);
        addItemPanel = new AddItemPanel(this.inventoryDAO, this::refreshAllData);
        billingPanel = new BillingPanel(this.inventoryDAO, this::refreshAllData);
        salesHistoryPanel = new SalesHistoryPanel(this.inventoryDAO);
        adminPanel = new AdminPanel(this.userDAO, this.inventoryDAO, this::refreshAllData);
        stockViewPanel = new StockViewPanel(this.inventoryDAO);
        returnRequestPanel = new ReturnRequestPanel(this.inventoryDAO);

        initUI();
    }

    private void initUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIUtils.PRIMARY_NAVY);
        header.setPreferredSize(new Dimension(0, 70));

        lblBrand = new JLabel("  CITYSTYLE FOOTWEAR SYSTEM");
        lblBrand.setForeground(UIUtils.TEXT_WHITE);
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.add(lblBrand, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        UIUtils.styleButton(btnLogout, UIUtils.CRIMSON_RED);
        btnLogout.addActionListener(e -> onLogout.run());

        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        logoutWrapper.setOpaque(false);
        logoutWrapper.add(btnLogout);
        header.add(logoutWrapper, BorderLayout.EAST);

        // Tabbed Pane
        mainTabs = new JTabbedPane();

        add(header, BorderLayout.NORTH);
        add(mainTabs, BorderLayout.CENTER);
    }

    public void setUser(Employee user) {
        this.currentUser = user;
        boolean isManager = currentUser instanceof Manager;

        billingPanel.setCurrentUser(user);
        inventoryPanel.setManagerView(isManager);
        addItemPanel.refreshData(); // Populate categories
        adminPanel.setCurrentUser(user);
        returnRequestPanel.setCurrentUser(user);

        // Reset tabs to avoid duplicates or missing tabs from previous session
        mainTabs.removeAll();
        mainTabs.addTab("Full Inventory", inventoryPanel);
        mainTabs.addTab("Search Items", searchItemsPanel);
        mainTabs.addTab("Add New Items", addItemPanel);
        mainTabs.addTab("Billing & Checkout", billingPanel);
        mainTabs.addTab("Stock Status", stockViewPanel);
        mainTabs.addTab("Sales History", salesHistoryPanel);
        mainTabs.addTab("Product Returns", returnRequestPanel);

        if (isManager) {
            mainTabs.addTab("Management", adminPanel);
        }

        lblBrand.setText("  CITYSTYLE | Welcome, " + user.getName());
        refreshAllData();
        if (isManager) {
            startNotificationTimer();
        }
    }

    public void refreshAllData() {
        inventoryPanel.refreshData();
        searchItemsPanel.refreshData();
        addItemPanel.refreshData();
        billingPanel.refreshData();
        salesHistoryPanel.refreshData();
        adminPanel.refreshData();
        stockViewPanel.refreshData();
        updateNotificationBadge();
    }

    private void updateNotificationBadge() {
        if (currentUser instanceof Manager) {
            int pendingDiscounts = inventoryDAO.getPendingDiscountRequests().size();
            int pendingReturns = inventoryDAO.getPendingReturnRequests().size();
            int totalPending = pendingDiscounts + pendingReturns;

            for (int i = 0; i < mainTabs.getTabCount(); i++) {
                if (mainTabs.getComponentAt(i) == adminPanel) {
                    if (totalPending > 0) {
                        mainTabs.setTitleAt(i,
                                "<html>Management <font color='red'>(<b>" + totalPending + "</b>)</font></html>");
                    } else {
                        mainTabs.setTitleAt(i, "Management");
                    }
                    break;
                }
            }
        }
    }

    private void startNotificationTimer() {
        if (notificationTimer != null && notificationTimer.isRunning()) {
            notificationTimer.stop();
        }
        notificationTimer = new Timer(5000, e -> updateNotificationBadge());
        notificationTimer.start();
    }
}


