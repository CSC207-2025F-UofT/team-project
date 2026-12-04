package entity.user;

public class UserSession {

    private String currentUsername;

    public void login(String username){
        this.currentUsername = username;
    }

    public String getCurrentUsername(){
        return currentUsername;
    }

    public boolean isLoggedIn(){
        return currentUsername != null;
    }

    public void logout(){
        currentUsername = null;
    }
}

