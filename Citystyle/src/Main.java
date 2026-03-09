import ui.*;
import data.*;
import attributes.*;
import database.*;
import javax.swing.*;
import java.awt.*;

public class Main extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainContainer = new JPanel(cardLayout);
    private DashboardPanel dashboardPanel;
    private InventoryDAO inventoryDAO = new InventoryDAO();
    private UserDAO userDAO = new UserDAO();

    public Main() {
        setTitle("CityStyle | Enterprise POS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(800, 600)); // Lowered minimum size
        setSize(1100, 750); // Set a smaller default size
        setLocationRelativeTo(null);

        // Dashboard setup (hidden until login)
        dashboardPanel = new DashboardPanel(inventoryDAO, userDAO, this::logout);

        // Adding main components to CardLayout
        mainContainer.add(new LoginPanel(userDAO, this::onLoginSuccess), "LOGIN");
        mainContainer.add(dashboardPanel, "DASHBOARD");

        add(mainContainer);
    }

    private void onLoginSuccess(Employee user) {
        dashboardPanel.setUser(user);
        cardLayout.show(mainContainer, "DASHBOARD");
    }

    private void logout() {
        cardLayout.show(mainContainer, "LOGIN");
    }

    public static void main(String[] args) {
        setModernLookAndFeel();
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    private static void setModernLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }
}