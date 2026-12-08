package use_case.view_intro;

import java.util.List;

import entity.IntroPage;

/** Where the intro's pages come from. */
public interface IntroDataAccessInterface {

    /** @return who is explaining the game, e.g. "Sam, your residence don" */
    String getGuideName();

    /** @return the pages in the order they are read; there is always at least one */
    List<IntroPage> getPages();
}
