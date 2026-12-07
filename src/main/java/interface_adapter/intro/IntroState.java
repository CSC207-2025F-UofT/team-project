package interface_adapter.intro;

import java.util.ArrayList;
import java.util.List;

/**
 * What the intro screen shows: who is explaining and the pages to read.
 *
 * The two lists line up: pageTitles.get(0) is the title of the page
 * whose text is pageTexts.get(0).
 *
 * Mutable on purpose (like the other state classes): the presenter fills
 * it in and the view reads it.
 */
public class IntroState {

    private String guideName = "";
    private List<String> pageTitles = new ArrayList<String>();
    private List<String> pageTexts = new ArrayList<String>();
    private boolean beforeNewGame = false;

    public String getGuideName() {
        return guideName;
    }

    public void setGuideName(String guideName) {
        this.guideName = guideName;
    }

    public List<String> getPageTitles() {
        return pageTitles;
    }

    public void setPageTitles(List<String> pageTitles) {
        this.pageTitles = pageTitles;
    }

    public List<String> getPageTexts() {
        return pageTexts;
    }

    public void setPageTexts(List<String> pageTexts) {
        this.pageTexts = pageTexts;
    }

    /** True if the last page starts a new game; false if it goes back to the menu. */
    public boolean isBeforeNewGame() {
        return beforeNewGame;
    }

    public void setBeforeNewGame(boolean beforeNewGame) {
        this.beforeNewGame = beforeNewGame;
    }
}
