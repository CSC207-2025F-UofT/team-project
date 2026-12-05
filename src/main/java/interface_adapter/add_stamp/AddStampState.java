package interface_adapter.add_stamp;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything the Add Stamp screen needs to draw itself.
 */
public class AddStampState {
    private String userId = "";
    private List<DishSuggestion> suggestions = new ArrayList<>();
    private boolean manualMode;
    private Map<String, String> countries = new LinkedHashMap<>();
    private String errorMessage = "";
    private String successMessage = "";
    private String passportSummary = "";
    private boolean clearForm;

    /**
     * Returns the logged-in user's id.
     *
     * @return the logged-in user's id
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Returns the dishes shown in the search results.
     *
     * @return the dishes shown in the search results
     */
    public List<DishSuggestion> getSuggestions() {
        return suggestions;
    }

    /**
     * Returns whether the user is entering the dish manually.
     *
     * @return true if the user is entering the dish manually
     */
    public boolean isManualMode() {
        return manualMode;
    }

    /**
     * Returns every country the user can pick.
     *
     * @return every country the user can pick, ISO code to display name
     */
    public Map<String, String> getCountries() {
        return countries;
    }

    /**
     * Returns the error message to show.
     *
     * @return the error message to show, or an empty string if none
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns the success message to show.
     *
     * @return the success message to show, or an empty string if none
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Returns the passport summary line.
     *
     * @return the passport summary line, e.g. "Passport: 3 stamps · 2 countries"
     */
    public String getPassportSummary() {
        return passportSummary;
    }

    /**
     * Returns whether the view should empty the form on its next redraw.
     *
     * @return true if the view should empty the form on its next redraw
     */
    public boolean isClearForm() {
        return clearForm;
    }

    /**
     * Sets the logged-in user's id.
     *
     * @param userId the logged-in user's id
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Sets the dishes shown in the search results.
     *
     * @param suggestions the dishes to show
     */
    public void setSuggestions(List<DishSuggestion> suggestions) {
        this.suggestions = suggestions;
    }

    /**
     * Sets whether the user is entering the dish manually.
     *
     * @param manualMode true if the user is entering the dish manually
     */
    public void setManualMode(boolean manualMode) {
        this.manualMode = manualMode;
    }

    /**
     * Sets every country the user can pick.
     *
     * @param countries every country the user can pick, ISO code to display name
     */
    public void setCountries(Map<String, String> countries) {
        this.countries = countries;
    }

    /**
     * Sets the error message to show.
     *
     * @param errorMessage the error message, or an empty string to show none
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Sets the success message to show.
     *
     * @param successMessage the success message, or an empty string to show none
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    /**
     * Sets the passport summary line.
     *
     * @param passportSummary the passport summary line, e.g. "Passport: 3 stamps · 2 countries"
     */
    public void setPassportSummary(String passportSummary) {
        this.passportSummary = passportSummary;
    }

    /**
     * Sets whether the view should empty the form on its next redraw.
     *
     * @param clearForm true if the view should empty the form on its next redraw
     */
    public void setClearForm(boolean clearForm) {
        this.clearForm = clearForm;
    }
}