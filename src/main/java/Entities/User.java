package Entities;

import java.util.HashMap;

public class User {
    private final String username;
    private final String password;
    private UserProfile profile;
    private Organization organization;

    private User(String username, String password, UserProfile profile) {
        this.username = username;
        this.password = password;
        this.profile = profile;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserProfile getUserProfile() {
        return profile;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public HashMap<String, Department> getDepartments() {
        return organization.getDepartments(this);
    }

    public boolean addDepartment(Department department) {
        return organization.assignDepartment(this, department);
    }

    public boolean removeDepartment(Department department) {
        return organization.unassignDepartment(this, department);
    }

    public static User UserFactory(String username, String password, UserProfile profile) throws IllegalArgumentException {
        if (username == null) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null) {
            throw new IllegalArgumentException("Password is required.");
        }

        return new User(username, password, profile);
    }

}