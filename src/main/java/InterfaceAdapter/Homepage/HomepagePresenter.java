package InterfaceAdapter.Homepage;

import UseCases.ViewHomepage.ViewHomepageOutputBoundary;
import UseCases.ViewHomepage.ViewHomepageOutputData;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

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
        state.setMatches(toCards(outputData.getMatches(), outputData.getMatchProfilePictureUrls()));
        state.setSuggestedMatches(toCards(
                outputData.getSuggestedMatches(),
                outputData.getSuggestedMatchProfilePictureUrls()));
        homepageViewModel.notifyStateChanged();
    }

    private Set<HomepageState.MatchCard> toCards(Set<String> usernames, Map<String, String> profilePictureUrls) {
        Set<HomepageState.MatchCard> cards = new HashSet<>();
        for (String username : usernames) {
            cards.add(new HomepageState.MatchCard(username, profilePictureUrls.get(username)));
        }
        return cards;
    }
}
