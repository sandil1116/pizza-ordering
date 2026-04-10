package service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DB {
    private static final String URL = "jdbc:sqlite:pizza.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        try (Connection con = getConnection();
             Statement st = con.createStatement()) {

            st.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "username TEXT UNIQUE NOT NULL,"
                    + "password TEXT NOT NULL,"
                    + "role TEXT NOT NULL"
                    + ")");

            // default admin
            st.execute("INSERT OR IGNORE INTO users(username,password,role) "
                    + "VALUES ('admin','admin123','ADMIN')");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
