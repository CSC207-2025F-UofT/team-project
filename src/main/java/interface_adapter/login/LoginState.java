package interface_adapter.login;

public class LoginState {
    private String username = "";
    private String password = "";
    private String errorMessage = "";

    public enum LoginViewActions{
            CLEAR_FIELDS,
            MESSAGE,
            NONE
    };

    private LoginViewActions action = LoginViewActions.NONE;

    //Getters
    public LoginViewActions getAction(){
        return action;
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

    //Setters
    public void setAction(LoginViewActions action){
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
}
