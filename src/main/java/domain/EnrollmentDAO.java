package domain;

import database.DBConnection;
import server.model.Course;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    private Connection connection;
    
    public EnrollmentDAO() {
        try {
            this.connection = DBConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public boolean enrollStudent(int studentNumber, String courseCode) {
        String sql = "INSERT INTO Enrollments (studentNumber, courseCode) VALUES (?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, studentNumber);
            preparedStatement.setString(2, courseCode);
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error enrolling student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Course> getStudentEnrollments(int studentNumber) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.* FROM Courses c JOIN Enrollments e ON c.courseCode = e.courseCode WHERE e.studentNumber = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, studentNumber);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String courseCode = resultSet.getString("courseCode");
                String title = resultSet.getString("title");
                String description = resultSet.getString("description");
                int credits = resultSet.getInt("credits");
                courses.add(new Course(courseCode, title, description, credits));
            }
        } catch (SQLException e) {
            System.err.println("Error getting student enrollments: " + e.getMessage());
            e.printStackTrace();
        }
        return courses;
    }
    
    public boolean isEnrolled(int studentNumber, String courseCode) {
        String sql = "SELECT COUNT(*) FROM Enrollments WHERE studentNumber = ? AND courseCode = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentNumber);
            statement.setString(2, courseCode);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking enrollment: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean unenrollStudent(int studentNumber, String courseCode) {
        String sql = "DELETE FROM Enrollments WHERE studentNumber = ? AND courseCode = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, studentNumber);
            preparedStatement.setString(2, courseCode);
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error unenrolling student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}