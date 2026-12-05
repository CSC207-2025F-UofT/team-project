package interface_adapter.profile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Adapted from the CSC207 ca-login example (LoggedIn* classes):
 * https://github.com/annie-yts/ca-login
 * Changes: renamed LoggedIn to Profile for Food Passport's profile screen;
 * replaced the change-password fields with the profile stats.
 */

/**
 * The state of the Profile screen: the username and the stats, ready to display.
 */
public class ProfileState {
    private String username = "";
    private boolean hasStamps;
    private String countriesLine = "";
    private List<String> continentLines = new ArrayList<>();
    private List<String> monthLines = new ArrayList<>();
    private List<String> topRatedLines = new ArrayList<>();
    private Map<String, List<String>> dishesByCountry = new LinkedHashMap<>();
    private Map<String, Map<String, String>> stampLabelsByCountry = new LinkedHashMap<>();
    private Map<String, List<String>> stampDetails = new LinkedHashMap<>();
    private boolean refreshNeeded;
    private String error;
    private String message;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns whether the user has any stamps yet.
     *
     * @return true if the passport has at least one stamp
     */
    public boolean hasStamps() {
        return hasStamps;
    }

    public void setHasStamps(boolean hasStamps) {
        this.hasStamps = hasStamps;
    }

    public String getCountriesLine() {
        return countriesLine;
    }

    public void setCountriesLine(String countriesLine) {
        this.countriesLine = countriesLine;
    }

    public List<String> getContinentLines() {
        return continentLines;
    }

    public void setContinentLines(List<String> continentLines) {
        this.continentLines = continentLines;
    }

    public List<String> getMonthLines() {
        return monthLines;
    }

    public void setMonthLines(List<String> monthLines) {
        this.monthLines = monthLines;
    }

    public List<String> getTopRatedLines() {
        return topRatedLines;
    }

    public void setTopRatedLines(List<String> topRatedLines) {
        this.topRatedLines = topRatedLines;
    }

    public Map<String, List<String>> getDishesByCountry() {
        return dishesByCountry;
    }

    public void setDishesByCountry(Map<String, List<String>> dishesByCountry) {
        this.dishesByCountry = dishesByCountry;
    }

    /**
     * The stamp tree: each country's name with its stamps, each stamp ID mapped to its label
     * (e.g. "Biryani · Nov 3").
     *
     * @return countries A to Z, stamps oldest first
     */
    public Map<String, Map<String, String>> getStampLabelsByCountry() {
        return stampLabelsByCountry;
    }

    public void setStampLabelsByCountry(Map<String, Map<String, String>> stampLabelsByCountry) {
        this.stampLabelsByCountry = stampLabelsByCountry;
    }

    /**
     * Each stamp's details, ready to show: stamp ID to lines like "Date: Nov 3, 2026".
     *
     * @return the details of every stamp, by stamp ID
     */
    public Map<String, List<String>> getStampDetails() {
        return stampDetails;
    }

    public void setStampDetails(Map<String, List<String>> stampDetails) {
        this.stampDetails = stampDetails;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    /**
     * Whether the Profile should reload its stats from storage (e.g. after a stamp was deleted).
     *
     * @return true if the Profile is out of date
     */
    public boolean isRefreshNeeded() {
        return refreshNeeded;
    }

    public void setRefreshNeeded(boolean refreshNeeded) {
        this.refreshNeeded = refreshNeeded;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
