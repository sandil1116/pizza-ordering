package service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    public boolean register(String username, String password) {
        String sql = "INSERT INTO users(username,password,role) VALUES(?,?,'USER')";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            return false; // username exists etc.
        }
    }

    public String loginRole(String username, String password) {
        String sql = "SELECT role FROM users WHERE username=? AND password=?";
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString("role"); // ADMIN / USER
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
