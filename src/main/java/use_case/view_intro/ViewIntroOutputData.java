package use_case.view_intro;

import java.util.ArrayList;
import java.util.List;

/**
 * The intro, ready to be read: who is explaining, and each page's title
 * and text with the player's name already filled in.
 *
 * The two lists line up: pageTitles.get(0) is the title of the page
 * whose text is pageTexts.get(0).
 */
public class ViewIntroOutputData {

    private final String guideName;
    private final List<String> pageTitles;
    private final List<String> pageTexts;
    private final boolean beforeNewGame;

    /**
     * @param beforeNewGame true if the last page should start a new game
     */
    public ViewIntroOutputData(String guideName, List<String> pageTitles, List<String> pageTexts,
                               boolean beforeNewGame) {
        this.guideName = guideName;
        this.pageTitles = new ArrayList<String>(pageTitles);
        this.pageTexts = new ArrayList<String>(pageTexts);
        this.beforeNewGame = beforeNewGame;
    }

    public String getGuideName() {
        return guideName;
    }

    public List<String> getPageTitles() {
        return pageTitles;
    }

    public List<String> getPageTexts() {
        return pageTexts;
    }

    public boolean isBeforeNewGame() {
        return beforeNewGame;
    }
}
