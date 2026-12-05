package interface_adapter.discover_dishes;

import javax.swing.JPanel;

/** The state for the DiscoverDishesViewModel. */
public class DiscoverDishesState {
    private String searchTarget = ""; // initialize as "" to prevent null
    private Boolean isSearchByDish = false; // initialize as false to prevent null
    private int page = 1;
    private final JPanel[] currentDishPanel = new JPanel[6];

    /**
     * Identifies the current dish-name or country query.
     *
     * @return the search target
     */
    public String getSearchTarget() {
        return searchTarget;
    }

    /**
     * Records the dish name or country code used for the next search.
     *
     * @param searchTarget dish name or country code, according to search mode
     */
    public void setSearchTarget(String searchTarget) {
        this.searchTarget = searchTarget;
    }

    /**
     * Identifies the requested results page.
     *
     * @return the one-based page number
     */
    public int getPage() {
        return page;
    }

    /**
     * Updates the results page requested by the search controls.
     *
     * @param page one-based results page number
     */
    public void setPage(int page) {
        this.page = page;
    }

    /**
     * Identifies which kind of query the search target contains.
     *
     * @return true for a dish-name query, false for a country query
     */
    public Boolean getSearchByDish() {
        return isSearchByDish;
    }

    /**
     * Selects dish-name or country-code search mode.
     *
     * @param searchByDish true for a dish-name query, false for a country-code query
     */
    public void setSearchByDish(Boolean searchByDish) {
        isSearchByDish = searchByDish;
    }

    /**
     * Exposes the components occupying the current page.
     *
     * @return the array of result slots
     */
    public JPanel[] getCurrentDish() {
        return currentDishPanel;
    }

    /**
     * Stores a result component at its position on the page.
     *
     * @param index zero-based position on the results page
     * @param currentDish component to display in the result slot
     */
    public void setCurrentDish(int index, JPanel currentDish) {
        this.currentDishPanel[index] = currentDish;
    }

    /**
     * Clears the component reference for a result slot.
     *
     * @param index zero-based position on the results page
     */
    public void setCurrentDish(int index) {
        this.currentDishPanel[index] = null;
    }

    /**
     * Summarizes the current search for diagnostics.
     *
     * @return the query and page as text
     */
    @Override
    public String toString() {
        return "SignupState{"
                + "searchTarget='"
                + searchTarget
                + '\''
                + ", page='"
                + page
                + '\''
                + '}';
    }
}
