package usecases.load_user;

import java.util.ArrayList;

public class LoadUserOutputData {
    private final ArrayList<String> monthList;
    private final boolean success;
    private final boolean sameUser;

    public LoadUserOutputData(ArrayList<String> monthList, boolean success, boolean sameUser) {
        this.monthList = monthList;
        this.success = success;
        this.sameUser = sameUser;
    }

    public ArrayList<String> getMonthList() {
        return monthList;
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isSameUser() {
        return sameUser;
    }
}
