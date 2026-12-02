import java.sql.*;

public class KoneksiDb {
    private static final String URL = "jdbc:mysql://localhost:3306/lab_kampus_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection bukaKoneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
