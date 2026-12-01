package Entities;

import java.util.HashMap;

public class Department {
    private String name;
    private final Organization organization;

    public Department(String name, Organization organization) {
        this.name = name;
        this.organization = organization;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HashMap<String, User> getMembers() {
        return organization.getMembers(this);
    }

    public boolean addMember(User member) {
        return organization.assignDepartment(member, this);
    }

    public boolean removeMember(User member) {
        return organization.unassignDepartment(member, this);
    }

    public Organization getOrganization() {
        return organization;
    }
}
