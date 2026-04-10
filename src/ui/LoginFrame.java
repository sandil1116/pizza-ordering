package ui;

import service.UserDAO;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    private final UserDAO dao = new UserDAO();

    public LoginFrame() {
        super("Login - Pizza Ordering System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 230);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        JButton loginBtn = new JButton("Login");
        JButton newUserBtn = new JButton("New User");
        JButton clearBtn = new JButton("Clear");

        panel.add(loginBtn);
        panel.add(newUserBtn);

        panel.add(clearBtn);
        //panel.add(new JLabel("Admin: admin / admin123"));

        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        add(panel);

        loginBtn.addActionListener(e -> doLogin());
        newUserBtn.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
        clearBtn.addActionListener(e -> {
            usernameField.setText("");
            passwordField.setText("");
        });
    }

    private void doLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());

        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password!");
            return;
        }

        String role = dao.loginRole(u, p); // ADMIN / USER / null

        if (role == null) {
            JOptionPane.showMessageDialog(this, "Invalid login!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if ("ADMIN".equalsIgnoreCase(role)) {
            new AdminFrame().setVisible(true);
        } else {
            new PizzaOrderFrame().setVisible(true);
        }
        dispose();
    }
}
