package com.cse.oop.launchmanagementsystem;

import java.io.Serializable;

public abstract class User implements Serializable {
    protected int userID;
    protected String name;
    protected String phone;
    protected String password;

    public User(int userID, String name, String phone, String password) {
        this.userID = userID;
        this.name = name;
        this.phone = phone;
        this.password = password;
    }

    public boolean login(int id, String password) {
        return this.userID == id && this.password.equals(password);
    }

    public void logout() {
        HelloApplication.loggedInUser = null;
    }

    public abstract String getRole();

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        return userID + " - " + name + " (" + getRole() + ")";
    }
}
