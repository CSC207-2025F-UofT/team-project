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
    private String error;
    private String message;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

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

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
