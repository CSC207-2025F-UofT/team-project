
package use_case.register;

public class RegisterInputData {
    private final String username;
    private final String password;
    private final String repeatPassword;

    public RegisterInputData(String username, String password,
                             String repeatPassword) {
        this.username = username;
        this.password = password;
        this.repeatPassword = repeatPassword;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRepeatPassword() {
        return repeatPassword;
    }
}
