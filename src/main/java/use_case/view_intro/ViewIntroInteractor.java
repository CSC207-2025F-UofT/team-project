package use_case.view_intro;

import entity.IntroPage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Reading the intro (Story 15): the residence don explains what the week
 * is about, either just before a new game or from the main menu's
 * "How to play".
 *
 * The pages are written once, for everybody. This class makes them
 * personal by putting the player's username wherever a page says {name}.
 */
public class ViewIntroInteractor implements ViewIntroInputBoundary {

    /** What a page writes where the player's name should go. */
    public static final String NAME_PLACEHOLDER = "{name}";
    /** What the don calls a player whose name is not known. */
    public static final String NAME_WHEN_UNKNOWN = "there";

    private final IntroDataAccessInterface introDataAccess;
    private final ViewIntroOutputBoundary presenter;
    private final Supplier<String> username;

    /**
     * @param username gives the username of whoever is logged in, or null if nobody is
     */
    public ViewIntroInteractor(IntroDataAccessInterface introDataAccess,
                               ViewIntroOutputBoundary presenter, Supplier<String> username) {
        this.introDataAccess = introDataAccess;
        this.presenter = presenter;
        this.username = username;
    }

    @Override
    public void execute(ViewIntroInputData inputData) {
        String name = username.get();
        if (name == null || name.trim().isEmpty()) {
            name = NAME_WHEN_UNKNOWN;
        }

        List<String> titles = new ArrayList<String>();
        List<String> texts = new ArrayList<String>();
        for (IntroPage page : introDataAccess.getPages()) {
            titles.add(page.getTitle());
            texts.add(page.getText().replace(NAME_PLACEHOLDER, name));
        }

        presenter.prepareIntroView(new ViewIntroOutputData(introDataAccess.getGuideName(),
                titles, texts, inputData.isBeforeNewGame()));
    }

    @Override
    public void leave() {
        presenter.prepareMenuView();
    }
}
