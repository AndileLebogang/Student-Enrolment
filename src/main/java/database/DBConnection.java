package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    
    private static final String URL = "jdbc:derby://localhost:1527/StudentEnrollSystem;create=true";
    private static final String USER = "Admin1";
    private static final String PASSWORD = "password";

    static {
        try {
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            System.out.println("Derby JDBC driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("Derby client driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("Connecting to: " + URL);
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        System.out.println("Database connection established successfully");
        return conn;
    }

    public static void testConnection() {
        System.out.println("=== DATABASE CONNECTION TEST ===");
        try (Connection conn = getConnection()) {
            System.out.println("Database connection test: PASSED");
            
            // Test if we can access the Students table
            String sql = "SELECT COUNT(*) as count FROM Students";
            try (var stmt = conn.prepareStatement(sql);
                 var rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    int count = rs.getInt("count");
                    System.out.println("Students table has " + count + " records");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Database connection test: FAILED - " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== END DATABASE TEST ===");
    }
}