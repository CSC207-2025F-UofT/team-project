package InterfaceAdapter.Homepage;

import UseCases.ViewHomepage.ViewHomepageOutputBoundary;
import UseCases.ViewHomepage.ViewHomepageOutputData;

public class HomepagePresenter implements ViewHomepageOutputBoundary {
    private final HomepageViewModel homepageViewModel;

    public HomepagePresenter(HomepageViewModel homepageViewModel) {
        this.homepageViewModel = homepageViewModel;
    }

    @Override
    public void prepareSuccessView(ViewHomepageOutputData outputData) {
        HomepageState state = homepageViewModel.getState();
        state.setUsername(outputData.getUsername());
        state.setProfilePictureUrl(outputData.getProfilePictureUrl());
        state.setMatches(outputData.getMatches());
        state.setMatchProfilePictureUrls(outputData.getMatchProfilePictureUrls());
        state.setSuggestedMatches(outputData.getSuggestedMatches());
        state.setSuggestedMatchProfilePictureUrls(outputData.getSuggestedMatchProfilePictureUrls());
        homepageViewModel.notifyStateChanged();
    }
}
