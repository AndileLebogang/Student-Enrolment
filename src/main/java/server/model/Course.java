package server.model;

import java.io.Serializable;

public class Course implements Serializable {
    private static final long serialVersionUID = 1L;
    private String courseCode;
    private String title;
    private String description;
    private int credits;

    public Course() {
    }

    public Course(String courseCode, String title, String description, int credits) {
        this.courseCode = courseCode;
        this.title = title;
        this.description = description;
        this.credits = credits;
    }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    @Override
    public String toString() {
        return courseCode + " - " + title + " (" + credits + " credits)";
    }
}