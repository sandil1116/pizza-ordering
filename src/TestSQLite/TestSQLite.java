import service.DB;

public class TestSQLite {
    public static void main(String[] args) {
        DB.init();
        System.out.println("DB Ready");
    }
}
