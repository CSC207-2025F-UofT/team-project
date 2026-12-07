package interface_adapter.register;

public class RegisterState {
    private String username = "";
    private String password = "";
    private String email = "";
    private String errorMessage = "";

    public enum RegisterViewActions {
        CLEAR_FIELDS,
        MESSAGE,
        NONE
    };

    private RegisterViewActions action = RegisterViewActions.NONE;

    public RegisterState(){}

    // Getters
    public RegisterState.RegisterViewActions getAction() {
        return action;
    }

    public String getEmail(){
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword(){
        return password;
    }

    public String getErrorMessage(){
        return errorMessage;
    }

    // Setters
    public void setAction(RegisterViewActions action){
        this.action = action;
    }

    public void setUsername(String username){
        this.username = username;
    }

    public void setPassword(String password){
        this.password = password;
    }

    public void setErrorMessage(String errorMessage){
        this.errorMessage = errorMessage;
    }

    public void setEmail(String email){
        this.email = email;
    }
}
