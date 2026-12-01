package Entities;

import java.util.HashMap;

public class Organization {
    private String name;
    private String logoURL = null;
    private final HashMap<String, Department> departments;
    private final HashMap<String, User> members;
    private final HashMap<String, HashMap<String, Department>> membersToDepartments;
    private final HashMap<String, HashMap<String, User>> departmentsToUsers;

    private Organization(String name, String logoURL) {
        this.name = name;
        this.logoURL = logoURL;
        this.departments = new HashMap<String, Department>();
        this.members = new HashMap<String, User>();
        this.membersToDepartments = new HashMap<String, HashMap<String, Department>>();
        this.departmentsToUsers = new HashMap<String, HashMap<String, User>>();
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
        membersToDepartments.get(username).put(departmentName, department);
        departmentsToUsers.get(departmentName).put(username, member);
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
        membersToDepartments.get(username).remove(departmentName);
        departmentsToUsers.get(departmentName).remove(username);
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

    public HashMap<String, Department> getDepartments(User member) {
        String username = member.getUsername();
        if (members.get(username) != member) {
            return new HashMap<String, Department>();
        }
        return membersToDepartments.get(username);
    }

    public HashMap<String, User> getMembers() {
        return members;
    }

    public HashMap<String, User> getMembers(Department department) {
        String departmentName = department.getName();
        if (departments.get(departmentName) != department) {
            return new HashMap<String, User>();
        }
        return departmentsToUsers.get(departmentName);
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
        membersToDepartments.put(username, new HashMap<String, Department>());
        return true;
    }

    /**
     * @param member the user to remove from this organization
     * @return whether the user is successfully removed
     */
    public boolean removeMember(User member) {
        String username = member.getUsername();
        if (members.get(username) != member) {
            return false;
        }

        HashMap<String, Department> dependentDepartments = membersToDepartments.get(username);
        for (String departmentName : dependentDepartments.keySet()) {
            departmentsToUsers.get(departmentName).remove(username);
        }

        members.remove(username);
        membersToDepartments.remove(username);
        return true;
    }

    /**
     * @param department the department to add
     * @return whether the department is successfully added
     */
    public boolean addDepartment(Department department) {
        String departmentName = department.getName();
        if (departments.containsKey(departmentName)) {
            return false;
        }
        departments.put(departmentName, department);
        departmentsToUsers.put(departmentName, new HashMap<String, User>());
        return true;
    }

    /**
     * @param department the department to be removed (must be exact memory reference)
     * @return whether the department is successfully removed
     */
    public boolean removeDepartment(Department department) {
        String departmentName = department.getName();
        if (departments.get(departmentName) != department) {
            return false;
        }

        HashMap<String, User> dependentMembers = departmentsToUsers.get(departmentName);
        for (String username : dependentMembers.keySet()) {
            membersToDepartments.get(username).remove(departmentName);
        }

        departments.remove(departmentName);
        departmentsToUsers.remove(departmentName);
        return true;
    }

    public boolean renameDepartment(Department department, String newName) {
        String departmentName = department.getName();
        if (departments.get(departmentName) != department) {
            return false;
        }
        HashMap<String, User> dependentUsers = departmentsToUsers.get(departmentName);
        User[] usersArray = dependentUsers.values().toArray(new User[0]);
        if (!removeDepartment(department)) {
            return false;
        }
        department.overrideName(newName);
        addDepartment(department);
        Department[] thisDep = {department};
        assignDepartment(usersArray, thisDep);
        return true;
    }
}