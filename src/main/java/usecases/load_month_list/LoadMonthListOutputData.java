package usecases.load_month_list;

import java.util.ArrayList;

public class LoadMonthListOutputData {
    private final ArrayList<String> monthList;
    private final boolean success;

    public LoadMonthListOutputData(ArrayList<String> monthList, boolean success) {
        this.monthList = monthList;
        this.success = success;
    }

    /**
     * Returns the list of months in an ArrayList of Strings.
     * @return The list of months represented with Strings.
     */
    public ArrayList<String> getMonthList() {
        return monthList;
    }

    /**
     * Returns whether the load was successful.
     * @return True if a monthList was successfully loaded, false otherwise.
     */
    public boolean isSuccess() {
        return success;
    }
}
