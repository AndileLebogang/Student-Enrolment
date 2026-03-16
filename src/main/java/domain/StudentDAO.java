package domain;

import database.DBConnection;
import server.model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private Connection connection;
    
    public StudentDAO() {
        try {
            this.connection = DBConnection.getConnection();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }
    }
   public boolean addStudent(Student student) {
    String sql = "INSERT INTO Students (studentNumber, name, username, password) VALUES (?, ?, ?, ?)";
    System.out.println("=== ADD STUDENT DEBUG ===");
    System.out.println("SQL: " + sql);
    System.out.println("Student data: " + student.getStudentNumber() + ", " + student.getName() + ", " + student.getUsername() + ", " + student.getPassword());
    
    try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
        preparedStatement.setInt(1, student.getStudentNumber());
        preparedStatement.setString(2, student.getName());
        preparedStatement.setString(3, student.getUsername());
        preparedStatement.setString(4, student.getPassword());
        
        System.out.println("PreparedStatement created successfully");
        
        int rowsAffected = preparedStatement.executeUpdate();
        System.out.println("Rows affected: " + rowsAffected);
        
        return rowsAffected > 0;
        
    } catch (SQLException e) {
        System.err.println("Error adding student: " + e.getMessage());
        System.err.println("SQL State: " + e.getSQLState());
        System.err.println("Error Code: " + e.getErrorCode());
        e.printStackTrace();
        return false;
    }
}
    public Student authenticate(String username, String password) {
        String sql = "SELECT * FROM Students WHERE username = ? AND password = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                int studentNumber = resultSet.getInt("studentNumber");
                String name = resultSet.getString("name");
                String foundUsername = resultSet.getString("username");
                String foundPassword = resultSet.getString("password");
                return new Student(studentNumber, name, foundUsername, foundPassword);
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating student: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public Student getStudentByNumber(int studentNumber) {
        String sql = "SELECT * FROM Students WHERE studentNumber = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                String name = resultSet.getString("name");
                String username = resultSet.getString("username");
                String password = resultSet.getString("password");
                int foundStudentNumber = resultSet.getInt("studentNumber");
                return new Student(foundStudentNumber, name, username, password);
            }
        } catch (SQLException e) {
            System.err.println("Error getting student by number: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    public Student getStudentByUsername(String username) {
        String sql = "SELECT * FROM Students WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                int studentNumber = resultSet.getInt("studentNumber");
                String name = resultSet.getString("name");
                String foundUsername = resultSet.getString("username");
                String password = resultSet.getString("password");
                return new Student(studentNumber, name, foundUsername, password);
            }
        } catch (SQLException e) {
            System.err.println("Error getting student by username: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
   public List<Student> getAllStudents() {
    List<Student> students = new ArrayList<>();
    String selectQuery = "SELECT * FROM Students ORDER BY studentNumber";
    
    System.out.println("=== GET ALL STUDENTS DEBUG ===");
    System.out.println("SQL: " + selectQuery);
    
    try (PreparedStatement preparedStatement = connection.prepareStatement(selectQuery);
         ResultSet resultSet = preparedStatement.executeQuery()) {
        
        System.out.println("Query executed successfully");
        
        int count = 0;
        while (resultSet.next()) {
            int studentNumber = resultSet.getInt("studentNumber");
            String name = resultSet.getString("name");
            String username = resultSet.getString("username");
            String password = resultSet.getString("password");
            
            System.out.println("Found student: " + studentNumber + " - " + name);
            students.add(new Student(studentNumber, name, username, password));
            count++;
        }
        
        System.out.println("Total students retrieved: " + count);
        
    } catch (SQLException e) {
        System.err.println("Error getting all students: " + e.getMessage());
        System.err.println("SQL State: " + e.getSQLState());
        System.err.println("Error Code: " + e.getErrorCode());
        e.printStackTrace();
    }
    return students;
}
    public boolean updateStudent(Student student) {
        String updateQuery = "UPDATE Students SET name = ?, username = ?, password = ? WHERE studentNumber = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {
            preparedStatement.setString(1, student.getName());
            preparedStatement.setString(2, student.getUsername());
            preparedStatement.setString(3, student.getPassword());
            preparedStatement.setInt(4, student.getStudentNumber());
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteStudent(int studentNumber) {
        String deleteQuery = "DELETE FROM Students WHERE studentNumber = ?";
        try (PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery)) {
            preparedStatement.setInt(1, studentNumber);
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean studentNumberExists(int studentNumber) {
        String sql = "SELECT COUNT(*) FROM Students WHERE studentNumber = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentNumber);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking student number existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean usernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM Students WHERE username = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking username existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    public int getStudentCount() {
        String sql = "SELECT COUNT(*) FROM Students";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting student count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    public List<Student> searchStudentsByName(String name) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM Students WHERE name LIKE ? ORDER BY studentNumber";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, "" + name + "");
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                int studentNumber = resultSet.getInt("studentNumber");
                String studentName = resultSet.getString("name");
                String username = resultSet.getString("username");
                String password = resultSet.getString("password");
                students.add(new Student(studentNumber, studentName, username, password));
            }
        } catch (SQLException e) {
            System.err.println("Error searching students by name: " + e.getMessage());
            e.printStackTrace();
        }
        return students;
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}