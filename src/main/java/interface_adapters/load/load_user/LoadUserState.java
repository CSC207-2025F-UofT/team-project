package interface_adapters.load.load_user;

import interface_adapters.DefaultViewstate;

import java.awt.*;

public class LoadUserState extends DefaultViewstate {
    private boolean failFlag;
    private boolean sameUser;
    private String username = "";
    private String message = "";
    private final String usernameInfo = "Chess.com Username";
    private final String loadButtonText = "Load Archives";

    public boolean isFailFlag() {
        return failFlag;
    }

    public void setFailFlag(boolean failFlag) {
        this.failFlag = failFlag;
    }

    public boolean isSameUser() {
        return sameUser;
    }

    public void setSameUser(boolean sameUser) {
        this.sameUser = sameUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUsernameInfo() {
        return usernameInfo;
    }

    public String getLoadButtonText() {
        return loadButtonText;
    }
}
