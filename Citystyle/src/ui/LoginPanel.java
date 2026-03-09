package ui;

import attributes.*;
import data.*;
import database.*;
import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private UserDAO userDAO;
    private Consumer<Employee> onLoginSuccess;

    public LoginPanel(UserDAO userDAO, Consumer<Employee> onLoginSuccess) {
        this.userDAO = userDAO;
        this.onLoginSuccess = onLoginSuccess;
        setLayout(new GridBagLayout());
        setBackground(new Color(242, 244, 244));
        initUI();
    }

    private void initUI() {
        JPanel loginCard = new JPanel();
        loginCard.setLayout(new BoxLayout(loginCard, BoxLayout.Y_AXIS));
        loginCard.setBackground(Color.WHITE);
        loginCard.setPreferredSize(new Dimension(380, 500));
        loginCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(40, 40, 40, 40)));

        JLabel title = new JLabel("CityStyle Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField uField = new JTextField("");
        uField.setBorder(BorderFactory.createTitledBorder("Username"));
        uField.setMaximumSize(new Dimension(300, 55));

        JPasswordField pField = new JPasswordField("");
        pField.setBorder(BorderFactory.createTitledBorder("Password"));
        pField.setMaximumSize(new Dimension(300, 55));

        JButton btnLogin = new JButton("LOGIN");
        UIUtils.styleButton(btnLogin, UIUtils.ROYAL_BLUE);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(300, 45));

        btnLogin.addActionListener(e -> {
            String u = uField.getText();
            String p = new String(pField.getPassword());
            try {
                Employee currentUser = userDAO.login(u, p);
                if (currentUser != null) {
                    onLoginSuccess.accept(currentUser);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Failed",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Database Connection Error: " + ex.getMessage() +
                        "\n\nMake sure PostgreSQL is running and your password in DatabaseManager.java is correct.",
                        "System Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
            uField.setText("");
            pField.setText("");
        });

        loginCard.add(title);
        loginCard.add(Box.createVerticalStrut(40));
        loginCard.add(uField);
        loginCard.add(Box.createVerticalStrut(20));
        loginCard.add(pField);
        loginCard.add(Box.createVerticalStrut(40));
        loginCard.add(btnLogin);
        add(loginCard);
    }
}


