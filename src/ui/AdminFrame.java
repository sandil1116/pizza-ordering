package ui;

import service.OrderManager;

import javax.swing.*;
import java.awt.*;

public class AdminFrame extends JFrame {

    private final JTextArea textArea = new JTextArea();
    private final OrderManager manager = new OrderManager();

    public AdminFrame() {
        super("Admin Panel - Pizza Ordering System");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 520);
        setLocationRelativeTo(null);

        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JButton loadBtn = new JButton("Load Saved Orders");
        JButton logoutBtn = new JButton("Logout");

        loadBtn.addActionListener(e -> {
            try {
                textArea.setText(manager.readAllOrders());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error reading orders: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(loadBtn);
        top.add(logoutBtn);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }
}
