package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order {

    private final String customerName;
    private final LocalDateTime createdAt;
    private final List<Pizza> pizzas = new ArrayList<>();

    public Order(String customerName) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        this.customerName = customerName.trim();
        this.createdAt = LocalDateTime.now();
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void addPizza(Pizza pizza) {
        if (pizza == null) throw new IllegalArgumentException("Pizza cannot be null");
        pizzas.add(pizza);
    }

    // ✅ NEW: Get pizza by index (for Edit Selected)
    public Pizza getPizza(int index) {
        if (index < 0 || index >= pizzas.size()) return null;
        return pizzas.get(index);
    }

    // ✅ NEW: Replace pizza at index (for Update Selected)
    public void replacePizza(int index, Pizza pizza) {
        if (pizza == null) throw new IllegalArgumentException("Pizza cannot be null");
        if (index < 0 || index >= pizzas.size()) throw new IndexOutOfBoundsException("Invalid pizza index");
        pizzas.set(index, pizza);
    }

    // ✅ NEW: Remove pizza at index (for Remove Selected)
    public void removePizza(int index) {
        if (index < 0 || index >= pizzas.size()) throw new IndexOutOfBoundsException("Invalid pizza index");
        pizzas.remove(index);
    }

    public List<Pizza> getPizzas() {
        return new ArrayList<>(pizzas);
    }

    public double total() {
        double sum = 0;
        for (Pizza p : pizzas) sum += p.calculatePrice();
        return sum;
    }

    public String receipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("Receipt - ").append(customerName).append("\n");
        sb.append("Date: ").append(createdAt).append("\n");
        sb.append("----------------------------------------\n");

        int i = 1;
        for (Pizza p : pizzas) {
            sb.append(i++).append(". ").append(p.displayOrder()).append("\n");
        }

        sb.append("----------------------------------------\n");
        sb.append(String.format("Total: LKR %.2f%n", total()));
        return sb.toString();
    }
}
