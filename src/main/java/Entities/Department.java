package Entities;

import java.util.HashMap;

public class Department {
    private String name;
    private HashMap<String, User> members;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Department(String name) {
        setName(name);
    }

    public HashMap<String, User> getMembers() {
        return members;
    }

    public void setMembers(HashMap<String, User> members) {
        this.members = members;
    }

    public boolean addMember(User member) {
        String username = member.getUsername();
        if (members.containsKey(username)) {
            return false;
        }
        members.put(username, member);
        return true;
    }

    public boolean removeMember(User member) {
        String username = member.getUsername();
        if (!members.containsKey(username)) {
            return false;
        }
        members.remove(username);
        return true;
    }
}
