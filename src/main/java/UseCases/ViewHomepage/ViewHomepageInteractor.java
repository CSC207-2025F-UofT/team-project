package UseCases.ViewHomepage;

import UseCases.Core.MatchingManager;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class ViewHomepageInteractor implements ViewHomepageInputBoundary {
    private final ViewHomepageOutputBoundary presenter;

    public ViewHomepageInteractor(ViewHomepageOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        UseCaseManager useCaseManager = UseCaseManager.getInstance();
        UserContainer userContainer = useCaseManager.getUserContainer();
        Set<String> suggestedMatches = new HashSet<>();
        for (MatchedCandidate candidate : MatchingManager.getInstance().getCandidates()) {
            suggestedMatches.add(candidate.getCandidate().getUsername());
        }
        Set<String> matches = userContainer.getUserMatchingData().getCollisions();

        ViewHomepageOutputData outputData = new ViewHomepageOutputData(
                userContainer.getUsername(),
                userContainer.getUser().getUserProfile().getProfilePictureUrl(),
                matches,
                getProfilePictureUrls(useCaseManager, matches),
                suggestedMatches,
                getProfilePictureUrls(useCaseManager, suggestedMatches));
        presenter.prepareSuccessView(outputData);
    }

    private Map<String, String> getProfilePictureUrls(UseCaseManager useCaseManager, Set<String> usernames) {
        Map<String, String> profilePictureUrls = new HashMap<>();
        for (String username : usernames) {
            UserContainer user = Objects.requireNonNull(
                    useCaseManager.getUserContainer(username),
                    "No user data found for match: " + username);
            String profilePictureUrl = Objects.requireNonNull(
                    user.getUser().getUserProfile(),
                    "No profile found for match: " + username).getProfilePictureUrl();
            profilePictureUrls.put(username, profilePictureUrl);
        }
        return profilePictureUrls;
    }
}
