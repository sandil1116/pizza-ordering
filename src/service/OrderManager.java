package service;

import model.Order;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private final List<Order> orders = new ArrayList<Order>();
    private final Path storage = Paths.get("orders.txt"); // saved next to where you run the program

    public void addOrder(Order order) {
        if (order == null) throw new IllegalArgumentException("Order cannot be null");
        orders.add(order);
    }

    public List<Order> getOrders() {
        return new ArrayList<Order>(orders);
    }

    public void saveOrder(Order order) throws IOException {
        if (!Files.exists(storage)) {
            Files.createFile(storage);
        }
        try (BufferedWriter bw = Files.newBufferedWriter(
                storage,
                StandardCharsets.UTF_8,
                StandardOpenOption.APPEND
        )) {
            bw.write(order.receipt());
            bw.write("========================================");
        }
    }

    public String readAllOrders() throws IOException {
        if (!Files.exists(storage)) return "No stored orders yet.";
        byte[] bytes = Files.readAllBytes(storage);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
