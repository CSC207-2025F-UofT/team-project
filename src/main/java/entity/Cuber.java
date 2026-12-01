package entity;

public class Cuber {
    private final String name;
    private final String password;

    public Cuber(String name, String password) {
        this.name = name;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }
}
