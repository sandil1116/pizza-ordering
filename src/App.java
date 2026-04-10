import service.DB;
import ui.LoginFrame;

public class App {
    public static void main(String[] args) {

        DB.init(); // SQLite tables + default admin

        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
