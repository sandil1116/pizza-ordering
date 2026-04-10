package ui;

import model.NonVegPizza;
import model.Order;
import model.Pizza;
import model.VegPizza;
import service.OrderManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.List;

public class PizzaOrderFrame extends JFrame {

    private static final Color CHEESE = new Color(255, 239, 213);
    private static final Color TOMATO = new Color(198, 40, 40);
    private static final Color OLIVE = new Color(46, 125, 50);
    private static final Color DARK = new Color(33, 33, 33);

    private final JTextField customerNameField = new JTextField(18);

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Veg", "Non-Veg"});
    private final JComboBox<Pizza.Size> sizeCombo = new JComboBox<>(Pizza.Size.values());
    private final JComboBox<Pizza.Spiciness> spiceCombo = new JComboBox<>(Pizza.Spiciness.values());

    private final JList<String> leftToppingsList = new JList<>(availableToppings());
    private final JList<String> rightToppingsList = new JList<>(availableToppings());

    private final DefaultListModel<String> orderListModel = new DefaultListModel<>();
    private final JList<String> orderList = new JList<>(orderListModel);

    private final JTextArea receiptArea = new JTextArea(10, 30);

    private final JLabel selectedPizzaPriceLabel = new JLabel("Pizza Price: Rs. 0.00");
    private final JLabel totalLabel = new JLabel("Total: Rs. 0.00");
    private final JLabel editModeLabel = new JLabel(" ");

    private final OrderManager orderManager = new OrderManager();
    private Order currentOrder = null;

    private int editingIndex = -1;

    private final JButton addOrUpdateBtn = new JButton("Add Pizza");
    private final JButton saveOrderBtn = new JButton("Save Order");
    private final JButton editSelectedBtn = new JButton("Edit Selected");
    private final JButton removeSelectedBtn = new JButton("Remove Selected");

    public PizzaOrderFrame() {
        super("Pizza Palace - Order Now");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);

        setUIFont(new Font("Segoe UI", Font.PLAIN, 13));

        // ----- Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CHEESE);
        header.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("PIZZA PALACE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TOMATO);

        JLabel subtitle = new JLabel("Fresh • Hot • Delicious", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        subtitle.setForeground(DARK);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(subtitle);

        header.add(titleBox, BorderLayout.CENTER);

        // ----- Top bar
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topBar.setBackground(CHEESE);
        topBar.setBorder(new EmptyBorder(0, 12, 8, 12));

        JLabel nameLabel = new JLabel("Customer Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton logoutBtn = new JButton("Logout");
        styleButton(logoutBtn, DARK, Color.WHITE);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        topBar.add(nameLabel);
        topBar.add(customerNameField);
        topBar.add(Box.createHorizontalStrut(10));
        topBar.add(logoutBtn);

        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(topBar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // ----- Left: pizza config
        JPanel configPanel = new JPanel();
        configPanel.setBackground(Color.WHITE);
        configPanel.setLayout(new BoxLayout(configPanel, BoxLayout.Y_AXIS));
        configPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel buildPanel = new JPanel(new GridBagLayout());
        buildPanel.setBackground(Color.WHITE);
        buildPanel.setBorder(new TitledBorder("Build Your Pizza"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        buildPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        buildPanel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        buildPanel.add(new JLabel("Size:"), gbc);
        gbc.gridx = 1;
        buildPanel.add(sizeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        buildPanel.add(new JLabel("Spiciness:"), gbc);
        gbc.gridx = 1;
        buildPanel.add(spiceCombo, gbc);

        configPanel.add(buildPanel);
        configPanel.add(Box.createVerticalStrut(10));

        JPanel halvesPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        halvesPanel.setBackground(Color.WHITE);
        halvesPanel.setBorder(new TitledBorder("Half-and-Half Toppings (Left / Right)"));

        leftToppingsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        rightToppingsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        halvesPanel.add(wrapWithTitle(new JScrollPane(leftToppingsList), "Left Half"));
        halvesPanel.add(wrapWithTitle(new JScrollPane(rightToppingsList), "Right Half"));

        configPanel.add(halvesPanel);
        configPanel.add(Box.createVerticalStrut(10));

        // Buttons row
        styleButton(addOrUpdateBtn, TOMATO, Color.WHITE);
        addOrUpdateBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addOrUpdateBtn.addActionListener(this::handleAddOrUpdatePizza);

        styleButton(saveOrderBtn, OLIVE, Color.WHITE);
        saveOrderBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveOrderBtn.addActionListener(this::handleSaveOrder);

        selectedPizzaPriceLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLabel.setForeground(OLIVE);

        editModeLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        editModeLabel.setForeground(TOMATO);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(Color.WHITE);
        btnRow.add(addOrUpdateBtn);
        btnRow.add(selectedPizzaPriceLabel);
        btnRow.add(Box.createHorizontalStrut(10));
        btnRow.add(saveOrderBtn);
        btnRow.add(totalLabel);

        configPanel.add(btnRow);
        configPanel.add(Box.createVerticalStrut(6));
        configPanel.add(editModeLabel);

        // ----- Middle: order list + edit/remove buttons
        JPanel orderPanel = new JPanel(new BorderLayout());
        orderPanel.setBackground(Color.WHITE);
        orderPanel.setBorder(new TitledBorder("Current Order Items"));

        orderList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        orderList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        orderPanel.add(new JScrollPane(orderList), BorderLayout.CENTER);

        JPanel orderActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        orderActions.setBackground(Color.WHITE);

        styleButton(editSelectedBtn, new Color(25, 118, 210), Color.WHITE);
        styleButton(removeSelectedBtn, new Color(97, 97, 97), Color.WHITE);

        editSelectedBtn.addActionListener(e -> handleEditSelected());
        removeSelectedBtn.addActionListener(e -> handleRemoveSelected());

        editSelectedBtn.setEnabled(false);
        removeSelectedBtn.setEnabled(false);

        orderActions.add(editSelectedBtn);
        orderActions.add(removeSelectedBtn);

        orderPanel.add(orderActions, BorderLayout.SOUTH);

        // ✅ Enable buttons when item selected
        orderList.addListSelectionListener(e -> {
            int idx = orderList.getSelectedIndex();
            boolean hasSel = idx != -1;
            editSelectedBtn.setEnabled(hasSel);
            removeSelectedBtn.setEnabled(hasSel);
        });

        // ----- Right: receipt
        receiptArea.setEditable(false);
        receiptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        receiptArea.setBackground(new Color(250, 250, 250));
        receiptArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel receiptPanel = new JPanel(new BorderLayout());
        receiptPanel.setBackground(Color.WHITE);
        receiptPanel.setBorder(new TitledBorder("Receipt Preview"));
        receiptPanel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        JSplitPane midSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, orderPanel, receiptPanel);
        midSplit.setResizeWeight(0.45);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, configPanel, midSplit);
        mainSplit.setResizeWeight(0.35);

        add(mainSplit, BorderLayout.CENTER);

        attachPriceUpdateListeners();
        updateSelectedPizzaPriceLabel();
    }

    private void attachPriceUpdateListeners() {
        typeCombo.addActionListener(e -> updateSelectedPizzaPriceLabel());
        sizeCombo.addActionListener(e -> updateSelectedPizzaPriceLabel());
        spiceCombo.addActionListener(e -> updateSelectedPizzaPriceLabel());

        leftToppingsList.addListSelectionListener(e -> updateSelectedPizzaPriceLabel());
        rightToppingsList.addListSelectionListener(e -> updateSelectedPizzaPriceLabel());
    }

    private void updateSelectedPizzaPriceLabel() {
        try {
            Pizza preview = buildPizzaFromSelection();
            double price = (preview != null) ? preview.calculatePrice() : 0.0;
            selectedPizzaPriceLabel.setText("Pizza Price: Rs. " + String.format("%.2f", price));
        } catch (Exception ex) {
            selectedPizzaPriceLabel.setText("Pizza Price: Rs. 0.00");
        }
    }

    private Pizza buildPizzaFromSelection() {
        Pizza.Size size = (Pizza.Size) sizeCombo.getSelectedItem();
        Pizza.Spiciness spice = (Pizza.Spiciness) spiceCombo.getSelectedItem();
        List<String> left = leftToppingsList.getSelectedValuesList();
        List<String> right = rightToppingsList.getSelectedValuesList();

        String type = (String) typeCombo.getSelectedItem();
        if (type != null && type.toLowerCase().contains("non")) {
            return new NonVegPizza(size, spice, left, right);
        }
        return new VegPizza(size, spice, left, right);
    }

    private void handleAddOrUpdatePizza(ActionEvent e) {
        String customer = customerNameField.getText().trim();
        if (customer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter customer name first!");
            return;
        }

        if (currentOrder == null) {
            currentOrder = new Order(customer);
        }

        Pizza pizza;
        try {
            pizza = buildPizzaFromSelection();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please select valid pizza options!");
            return;
        }

        if (editingIndex >= 0) {
            int idxToUpdate = editingIndex; // keep before exitEditMode
            currentOrder.replacePizza(idxToUpdate, pizza);
            orderListModel.set(idxToUpdate, pizza.displayOrder());

            exitEditMode();

            // ✅ KEEP SELECTION after update so Edit/Remove remain clickable
            orderList.setSelectedIndex(idxToUpdate);
            orderList.ensureIndexIsVisible(idxToUpdate);

        } else {
            currentOrder.addPizza(pizza);
            orderListModel.addElement(pizza.displayOrder());

            int lastIndex = orderListModel.getSize() - 1;
            orderList.setSelectedIndex(lastIndex);
            orderList.ensureIndexIsVisible(lastIndex);
        }

        receiptArea.setText(currentOrder.receipt());
        totalLabel.setText("Total: Rs. " + String.format("%.2f", currentOrder.total()));
        updateSelectedPizzaPriceLabel();
    }

    private void handleEditSelected() {
        try {
            if (currentOrder == null) {
                JOptionPane.showMessageDialog(this, "No active order yet.");
                return;
            }

            int idx = orderList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select an item to edit.");
                return;
            }

            Pizza p = currentOrder.getPizza(idx);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Selected item not found!");
                return;
            }

            if (p instanceof NonVegPizza) typeCombo.setSelectedItem("Non-Veg");
            else typeCombo.setSelectedItem("Veg");

            sizeCombo.setSelectedItem(p.getSize());
            spiceCombo.setSelectedItem(p.getSpiciness());

            setSelections(leftToppingsList, p.getLeftHalfToppings() == null ? List.of() : p.getLeftHalfToppings());
            setSelections(rightToppingsList, p.getRightHalfToppings() == null ? List.of() : p.getRightHalfToppings());

            editingIndex = idx;
            addOrUpdateBtn.setText("Update Selected");
            editModeLabel.setText("Editing item #" + (idx + 1) + " (Click 'Update Selected' to save changes)");

            updateSelectedPizzaPriceLabel();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Edit failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private void handleRemoveSelected() {
        try {
            if (currentOrder == null) {
                JOptionPane.showMessageDialog(this, "No active order yet.");
                return;
            }

            int idx = orderList.getSelectedIndex();
            if (idx < 0) {
                JOptionPane.showMessageDialog(this, "Select an item to remove.");
                return;
            }

            int ok = JOptionPane.showConfirmDialog(this,
                    "Remove selected item?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) return;

            currentOrder.removePizza(idx);
            orderListModel.remove(idx);

            if (editingIndex == idx) exitEditMode();
            else if (editingIndex > idx) editingIndex--;

            receiptArea.setText(currentOrder.receipt());
            totalLabel.setText("Total: Rs. " + String.format("%.2f", currentOrder.total()));

            if (!orderListModel.isEmpty()) {
                int newIndex = Math.min(idx, orderListModel.getSize() - 1);
                orderList.setSelectedIndex(newIndex);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Remove failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // ✅ UPDATED: Do NOT clear selection anymore
    private void exitEditMode() {
        editingIndex = -1;
        addOrUpdateBtn.setText("Add Pizza");
        editModeLabel.setText(" ");
        // ❌ removed: orderList.clearSelection();
    }

    private void handleSaveOrder(ActionEvent e) {
        if (currentOrder == null || currentOrder.getPizzas().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No pizzas in current order!");
            return;
        }

        try {
            orderManager.saveOrder(currentOrder);

            JOptionPane.showMessageDialog(
                    this,
                    "Thank you for ordering!\n\nOrder saved! Total: Rs. " +
                            String.format("%.2f", currentOrder.total()),
                    "Order Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            currentOrder = null;
            orderListModel.clear();
            receiptArea.setText("");
            selectedPizzaPriceLabel.setText("Pizza Price: Rs. 0.00");
            totalLabel.setText("Total: Rs. 0.00");
            editModeLabel.setText(" ");
            editingIndex = -1;
            addOrUpdateBtn.setText("Add Pizza");

            customerNameField.setText("");
            leftToppingsList.clearSelection();
            rightToppingsList.clearSelection();

        } catch (IOException io) {
            JOptionPane.showMessageDialog(this, "Failed to save order: " + io.getMessage(),
                    "I/O Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void setSelections(JList<String> list, List<String> selectedValues) {
        if (selectedValues == null || selectedValues.isEmpty()) {
            list.clearSelection();
            return;
        }

        ListModel<String> model = list.getModel();
        java.util.ArrayList<Integer> idxs = new java.util.ArrayList<>();

        for (int i = 0; i < model.getSize(); i++) {
            String item = model.getElementAt(i);
            for (String val : selectedValues) {
                if (item.equals(val) || item.endsWith(val)) {
                    idxs.add(i);
                }
            }
        }

        int[] indices = idxs.stream().distinct().mapToInt(Integer::intValue).toArray();
        list.setSelectedIndices(indices);
    }

    private static String[] availableToppings() {
        return new String[]{
                "Onion", "Tomato", "Capsicum", "Olives", "Mushroom",
                "Corn", "Pineapple", "Jalapeno", "Extra Cheese", "BBQ Sauce"
        };
    }

    private static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static JPanel wrapWithTitle(JComponent comp, String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new TitledBorder(title));
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static void setUIFont(Font f) {
        UIManager.put("Label.font", f);
        UIManager.put("Button.font", f);
        UIManager.put("ComboBox.font", f);
        UIManager.put("TextField.font", f);
        UIManager.put("List.font", f);
        UIManager.put("TitledBorder.font", new Font(f.getName(), Font.BOLD, f.getSize()));
    }
}
