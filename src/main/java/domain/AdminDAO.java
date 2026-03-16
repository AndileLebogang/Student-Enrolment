package domain;

import database.DBConnection;
import server.model.Admin;
import java.sql.*;

public class AdminDAO {

    private Connection connection;

    public AdminDAO() {
        try {

            this.connection = DBConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("ERROR: Failed to initialize AdminDAO connection.");
            e.printStackTrace();
            // In a production app, you'd re-throw a RuntimeException here.
        }
    }

    public Admin authenticate(String username, String password) {

        String sql = "SELECT * FROM Admin WHERE username = ? AND password = ?";
        Admin admin = null;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    int adminId = resultSet.getInt("adminId");
                    String name = resultSet.getString("name");
                    String foundUsername = resultSet.getString("username");
                    String foundPassword = resultSet.getString("password");

                    // Assuming the server.model.Admin constructor takes these parameters
                    admin = new Admin(adminId, name, foundUsername, foundPassword);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating admin: " + e.getMessage());
            e.printStackTrace();
        }
        return admin;
    }

    /**
     * Adds a new administrator record to the database.
     */
    public boolean addAdmin(Admin admin) {
        String sql = "INSERT INTO Admin (adminId, name, username, password) VALUES (?, ?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, admin.getAdminId());
            preparedStatement.setString(2, admin.getName());
            preparedStatement.setString(3, admin.getUsername());
            preparedStatement.setString(4, admin.getPassword());

            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding admin: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("AdminDAO database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing AdminDAO connection: " + e.getMessage());
        }
    }
}
