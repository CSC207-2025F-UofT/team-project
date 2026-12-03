
package use_case.register;

public class RegisterOutputData {
    private final String username;

    public RegisterOutputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
