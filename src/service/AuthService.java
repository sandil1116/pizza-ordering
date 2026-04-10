package service;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    public enum Role { ADMIN, USER }

    // username -> password
    private final Map<String, String> adminUsers = new HashMap<String, String>();
    private final Map<String, String> normalUsers = new HashMap<String, String>();

    public AuthService() {
        // Demo accounts (you can change these)
        adminUsers.put("admin", "admin123");
        normalUsers.put("user", "user123");
    }

    public Role login(String username, String password) {
        if (username == null || password == null) return null;

        username = username.trim();

        // Check admin first
        if (adminUsers.containsKey(username) && adminUsers.get(username).equals(password)) {
            return Role.ADMIN;
        }

        // Check normal user
        if (normalUsers.containsKey(username) && normalUsers.get(username).equals(password)) {
            return Role.USER;
        }

        return null; // invalid
    }
}
