package com.example.sprint1.model;
import java.util.ArrayList;

public class Admin {
    private String adminID;
    private String email;
    private String password;
    //Array of users monitored by admin account
    private ArrayList<String> userIDs = new ArrayList<>();

    public Admin(String adminID, String email, String password) {
        this.email = email;
        this.password = password;
        this.adminID = adminID;
        userIDs.add(adminID); //Admin monitors its' own account so it is added to array
    }

    public void addUserID(String userID) {
        userIDs.add(userID);
    }
    // Getters and setters for Admin ID, Email and Name

    public void setAdmin(String adminID) {
        this.adminID = adminID;
    }
    public String getAdmin() {
        return adminID;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPassword(String password) {
        this.password = password; }
    public String getPassword() {
        return password;
    }

}