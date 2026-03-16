package server.model;

import java.io.Serializable;


public class Admin implements Serializable {

    private static final long serialVersionUID = 1L;

    private int adminId;
    private String name;
    private String username;
    private String password;

    // --- CONSTRUCTOR ---
    public Admin(int adminId, String name, String username, String password) {
        this.adminId = adminId;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return "Admin{"
                + "adminId=" + adminId
                + ", name='" + name + '\''
                + ", username='" + username + '\''
                + '}';
    }
}
