package interface_adapter.intro;

import interface_adapter.ViewManagerModel;
import use_case.view_intro.ViewIntroOutputBoundary;
import use_case.view_intro.ViewIntroOutputData;

/**
 * Shows what the intro use case did: fills in the intro screen and
 * opens it, or goes back to the main menu.
 */
public class ViewIntroPresenter implements ViewIntroOutputBoundary {

    private final IntroViewModel introViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String menuViewName;

    /**
     * @param menuViewName the card name of the main menu, passed in by
     *                     AppBuilder so this presenter does not depend on the view layer
     */
    public ViewIntroPresenter(IntroViewModel introViewModel, ViewManagerModel viewManagerModel,
                              String menuViewName) {
        this.introViewModel = introViewModel;
        this.viewManagerModel = viewManagerModel;
        this.menuViewName = menuViewName;
    }

    @Override
    public void prepareIntroView(ViewIntroOutputData outputData) {
        // Start from a fresh state so the intro always opens at page one.
        IntroState state = new IntroState();
        state.setGuideName(outputData.getGuideName());
        state.setPageTitles(outputData.getPageTitles());
        state.setPageTexts(outputData.getPageTexts());
        state.setBeforeNewGame(outputData.isBeforeNewGame());
        introViewModel.setState(state);
        introViewModel.firePropertyChanged();

        viewManagerModel.show(introViewModel.getViewName());
    }

    @Override
    public void prepareMenuView() {
        viewManagerModel.show(menuViewName);
    }
}
