package Entities;

import java.util.HashMap;

public class User {
    private String username;
    private String password;
    private UserProfile profile;
    private Organization organization;
    private HashMap<String, Department> departments;

    private User(String username, String password, UserProfile profile) {
        this.username = username;
        this.password = password;
        this.profile = profile;
        this.departments = new HashMap<String, Department>();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
        return departments;
    }

    public void setDepartments(HashMap<String, Department> departments) {
        this.departments = departments;
    }

    public boolean addDepartment(Department department) {
        String departmentName = department.getName();
        if(departments.containsKey(departmentName)) {
            return false;
        }
        departments.put(departmentName, department);
        return true;
    }

    public boolean removeDepartment(Department department) {
        String departmentName = department.getName();
        if(!departments.containsKey(departmentName)) {
            return false;
        }
        departments.remove(departmentName);
        return true;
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