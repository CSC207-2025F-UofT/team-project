package Entities;

import java.util.HashMap;

public class Organization {
    private String name;
    private String logoURL = null;
    private HashMap<String, Department> departments;
    private HashMap<String, User> members;

    private Organization(String name, String logoURL) {
        this.name = name;
        this.logoURL = logoURL;
        this.departments = new HashMap<String, Department>();
        this.members = new HashMap<String, User>();
    }

    public static Organization OrganizationFactory(String name, String logoURL) throws IllegalArgumentException {
        if (name == null) {
            throw new IllegalArgumentException("Organization name is required.");
        }

        return new Organization(name, logoURL);
    }

    public boolean assignDepartment(User member, Department department) {
        String username = member.getUsername();
        if (members.get(username) != member) {
            return false;
        }
        String departmentName = department.getName();
        if (departments.get(departmentName) != department) {
            return false;
        }
        department.addMember(member);
        member.addDepartment(department);
        return true;
    }

    public boolean assignDepartment(User[] members, Department[] departments) {
        boolean successful = true;
        for (User member : members) {
            for (Department department : departments) {
                successful = assignDepartment(member, department) && successful;
            }
        }
        return successful;
    }

    public boolean unassignDepartment(User member, Department department) {
        String username = member.getUsername();
        if (members.get(username) != member) {
            return false;
        }
        String departmentName = department.getName();
        if (departments.get(departmentName) != department) {
            return false;
        }
        department.removeMember(member);
        member.removeDepartment(department);
        return true;
    }

    public boolean unassignDepartment(User[] members, Department[] departments) {
        boolean successful = true;
        for (User member : members) {
            for (Department department : departments) {
                successful = unassignDepartment(member, department) && successful;
            }
        }
        return successful;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLogoURL() {
        return logoURL;
    }

    public void setLogoURL(String logoURL) {
        this.logoURL = logoURL;
    }

    public HashMap<String, Department> getDepartments() {
        return departments;
    }

    public void setDepartments(HashMap<String, Department> departments) {
        this.departments = departments;
    }

    public HashMap<String, User> getMembers() {
        return members;
    }

    public void setMembers(HashMap<String, User> members) {
        this.members = members;
    }

    /**
     * @param member the user to add to this organization
     * @return whether the user is successfully added
     */
    public boolean addMember(User member) {
        String username = member.getUsername();
        if (members.containsKey(username)) {
            return false;
        }
        members.put(username, member);
        return true;
    }

    /**
     * @param member the user to remove from this organization
     * @return whether the user is successfully removed
     */
    public boolean removeMember(User member) {
        String username = member.getUsername();
        if (members.containsKey(username)) {
            return false;
        }
        members.remove(username);
        return true;
    }
}