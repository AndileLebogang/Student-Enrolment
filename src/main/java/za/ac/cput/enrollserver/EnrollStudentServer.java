package za.ac.cput.enrollserver;

import domain.AdminDAO;
import domain.CourseDAO;
import domain.EnrollmentDAO;
import domain.StudentDAO;
import server.model.Student;
import server.model.Course;
import server.model.Admin;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollStudentServer
{
    private Socket clientSocket;

    public EnrollStudentServer(Socket socket)
    {
        this.clientSocket = clientSocket;
    }

    public static void main(String[] args)
    {
        final int PORT = 11;

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT + ". Waiting for clients...");

            while (true)
            {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected from: " + clientSocket.getInetAddress());

                // Handle a single client sequentially — no threads
                Client(clientSocket);
            }
        } catch (Exception e)
        {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void runEnrollStudentServer()
    {
        try (
            ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream());
        ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream());
        ) {
            System.out.println("Handling client: " + clientSocket.getInetAddress());

            // Example logic — customize for your use case
            String command = (String)input.readObject();
            if ("LOGIN".equalsIgnoreCase(command))
            {
                String username = (String)input.readObject();
                String password = (String)input.readObject();
                System.out.println("User: " + username + " trying to log in.");
                output.writeObject("SUCCESS");
            }
            else
            {
                output.writeObject("Unknown command");
            }

        } catch (Exception e)
        {
            System.err.println("Handler error: " + e.getMessage());
        }
        finally
        {
            try
            {
                clientSocket.close();
            }
            catch (IOException e)
            {
                System.err.println("Failed to close client socket");
            }
        }
    }

    private static void Client(Socket clientSocket)
    {
        StudentDAO studentDAO = new StudentDAO();
        AdminDAO adminDAO = new AdminDAO();
        CourseDAO courseDAO = new CourseDAO();
        EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

        try (ObjectOutputStream output = new ObjectOutputStream(clientSocket.getOutputStream());
        ObjectInputStream input = new ObjectInputStream(clientSocket.getInputStream())) {

            System.out.println("Client connected: " + clientSocket.getInetAddress());

            while (true)
            {
                String command = (String)input.readObject();
                System.out.println("Received command: " + command);

                // ===== LOGIN =====
                if (command.equals("LOGIN"))
                {
                    try
                    {
                        Object[] credentials = (Object[])input.readObject();
                        String username = (String)credentials[0];
                        String password = (String)credentials[1];
                        System.out.println("Login attempt for user: " + username);

                        Student s = studentDAO.authenticate(username, password);
                        if (s != null)
                        {
                            System.out.println("Login SUCCESS for: " + username);
                            Object[] studentData = {
                                s.getStudentNumber(),
                                s.getName(),
                                s.getUsername()
                            };
                            output.writeObject(studentData);
                        }
                        else
                        {
                            System.out.println("Login FAILED for: " + username);
                            output.writeObject("FAIL");
                        }
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in LOGIN: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== ADMIN LOGIN =====
                else if (command.equals("ADMIN_LOGIN"))
                {
                    try
                    {
                        Object[] credentials = (Object[])input.readObject();
                        String username = (String)credentials[0];
                        String password = (String)credentials[1];

                        Admin admin = adminDAO.authenticate(username, password);
                        if (admin != null)
                        {
                            System.out.println("Admin Login SUCCESS for: " + username);
                            Object[] adminData = {
                                admin.getAdminId(),
                                admin.getName(),
                                admin.getUsername()
                            };
                            output.writeObject(adminData);
                        }
                        else
                        {
                            System.out.println("Admin Login FAILED for: " + username);
                            output.writeObject("FAIL");
                        }
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in ADMIN_LOGIN: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== GET ALL STUDENTS =====
                else if (command.equals("GET_STUDENTS"))
                {
                    try
                    {
                        List<Student> students = studentDAO.getAllStudents();
                        List<Object[]> studentArrays = new ArrayList<>();
                        for (Student student : students)
                        {
                            studentArrays.add(new Object[]{
                                student.getStudentNumber(),
                                student.getName(),
                                student.getUsername()
                            });
                        }
                        output.writeObject(studentArrays);
                        output.flush();
                        System.out.println("Sent " + studentArrays.size() + " students");
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in GET_STUDENTS: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== GET ALL COURSES =====
                else if (command.equals("GET_COURSES"))
                {
                    try
                    {
                        List<Course> courses = courseDAO.getAllCourses();
                        List<Object[]> courseArrays = new ArrayList<>();
                        for (Course course : courses)
                        {
                            courseArrays.add(new Object[]{
                                course.getCourseCode(),
                                course.getTitle(),
                                course.getDescription(),
                                course.getCredits()
                            });
                        }
                        output.writeObject(courseArrays);
                        output.flush();
                        System.out.println("Sent " + courseArrays.size() + " courses");
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in GET_COURSES: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== ADD STUDENT =====
                else if (command.equals("ADD_STUDENT_DATA"))
                {
                    try
                    {
                        Object[] studentData = (Object[])input.readObject();
                        int studentNumber = (Integer)studentData[0];
                        String name = (String)studentData[1];
                        String username = (String)studentData[2];
                        String password = (String)studentData[3];

                        if (studentDAO.studentNumberExists(studentNumber))
                        {
                            output.writeObject("STUDENT_NUMBER_EXISTS");
                            output.flush();
                            continue;
                        }
                        if (studentDAO.usernameExists(username))
                        {
                            output.writeObject("USERNAME_EXISTS");
                            output.flush();
                            continue;
                        }

                        Student newStudent = new Student(studentNumber, name, username, password);
                        boolean success = studentDAO.addStudent(newStudent);
                        output.writeObject(success ? "STUDENT_ADDED" : "STUDENT_ADD_FAILED");
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in ADD_STUDENT_DATA: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== ADD COURSE =====
                else if (command.equals("ADD_COURSE_DATA"))
                {
                    try
                    {
                        Object[] courseData = (Object[])input.readObject();
                        String courseCode = (String)courseData[0];
                        String title = (String)courseData[1];
                        String description = (String)courseData[2];
                        int credits = (Integer)courseData[3];

                        Course newCourse = new Course(courseCode, title, description, credits);
                        boolean success = courseDAO.addCourse(newCourse);
                        output.writeObject(success ? "COURSE_ADDED" : "COURSE_ADD_FAILED");
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in ADD_COURSE_DATA: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== ENROLL STUDENT =====
                else if (command.equals("ENROLL"))
                {
                    try
                    {
                        Object[] enrollmentData = (Object[])input.readObject();
                        int studentNumber = (Integer)enrollmentData[0];
                        String courseCode = (String)enrollmentData[1];

                        if (enrollmentDAO.isEnrolled(studentNumber, courseCode))
                        {
                            output.writeObject("ALREADY_ENROLLED");
                        }
                        else
                        {
                            boolean success = enrollmentDAO.enrollStudent(studentNumber, courseCode);
                            output.writeObject(success ? "ENROLLED" : "ENROLL_FAILED");
                        }
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in ENROLL: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== UNENROLL STUDENT =====
                else if (command.equals("UNENROLL"))
                {
                    try
                    {
                        Object[] unenrollData = (Object[])input.readObject();
                        int studentNumber = (Integer)unenrollData[0];
                        String courseCode = (String)unenrollData[1];

                        boolean success = enrollmentDAO.unenrollStudent(studentNumber, courseCode);
                        output.writeObject(success ? "UNENROLLED" : "UNENROLL_FAILED");
                        output.flush();
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in UNENROLL: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== GET STUDENT ENROLLMENTS =====
                else if (command.equals("GET_STUDENT_ENROLLMENTS"))
                {
                    try
                    {
                        int studentNumber = (Integer)input.readObject();
                        List<Course> enrollments = enrollmentDAO.getStudentEnrollments(studentNumber);
                        List<Object[]> enrollmentArrays = new ArrayList<>();

                        for (Course course : enrollments)
                        {
                            enrollmentArrays.add(new Object[]{
                                course.getCourseCode(),
                                course.getTitle(),
                                course.getDescription(),
                                course.getCredits()
                            });
                        }

                        output.writeObject(enrollmentArrays);
                        output.flush();
                        System.out.println("Sent " + enrollmentArrays.size() + " enrollments");
                    }
                    catch (Exception e)
                    {
                        System.err.println("Error in GET_STUDENT_ENROLLMENTS: " + e.getMessage());
                        output.writeObject("ERROR: " + e.getMessage());
                        output.flush();
                    }
                }

                // ===== EXIT =====
                else if (command.equals("EXIT"))
                {
                    System.out.println("Client disconnected.");
                    break;
                }

                // ===== UNKNOWN =====
                else
                {
                    System.out.println("Unknown command: " + command);
                    output.writeObject("UNKNOWN_COMMAND");
                    output.flush();
                }
            }

        } catch (EOFException eof)
        {
            System.out.println("Client closed connection.");
        }
        catch (Exception e)
        {
            System.err.println("Handler error: " + e.getMessage());
            e.printStackTrace();
        }
        finally
        {
            try
            {
                if (studentDAO != null) studentDAO.closeConnection();
                if (courseDAO != null) courseDAO.closeConnection();
                if (enrollmentDAO != null) enrollmentDAO.closeConnection();
                if (clientSocket != null && !clientSocket.isClosed()) clientSocket.close();
            }
            catch (Exception e)
            {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
}
