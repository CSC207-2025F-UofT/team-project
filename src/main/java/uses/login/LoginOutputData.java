package uses.login;

import java.util.HashMap;
import java.util.HashSet;

public class LoginOutputData {
    private final String username;
    private final HashMap<String, HashSet<String>> outfitList;

    public LoginOutputData(String username, HashMap<String, HashSet<String>> outfitList) {
        this.username = username;
        this.outfitList = outfitList;
    }

    public String getUsername() {
        return username;
    }

    public HashMap<String, HashSet<String>> getOutfitList() {
        return outfitList;
    }

}
