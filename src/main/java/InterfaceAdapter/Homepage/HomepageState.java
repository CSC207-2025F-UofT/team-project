package InterfaceAdapter.Homepage;

import InterfaceAdapter.State;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class HomepageState implements State {
    private String username = "";
    private String profilePictureUrl;
    private Set<String> suggestedMatches = new HashSet<>();
    private Map<String, String> suggestedMatchProfilePictureUrls = new HashMap<>();
    private Set<String> matches = new HashSet<>();
    private Map<String, String> matchProfilePictureUrls = new HashMap<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public Set<String> getSuggestedMatches() {
        return suggestedMatches;
    }

    public void setSuggestedMatches(Set<String> suggestedMatches) {
        this.suggestedMatches = new HashSet<>(suggestedMatches);
    }

    public Map<String, String> getSuggestedMatchProfilePictureUrls() {
        return suggestedMatchProfilePictureUrls;
    }

    public void setSuggestedMatchProfilePictureUrls(Map<String, String> profilePictureUrls) {
        this.suggestedMatchProfilePictureUrls = new HashMap<>(profilePictureUrls);
    }

    public Set<String> getMatches() {
        return matches;
    }

    public void setMatches(Set<String> matches) {
        this.matches = new HashSet<>(matches);
    }

    public Map<String, String> getMatchProfilePictureUrls() {
        return matchProfilePictureUrls;
    }

    public void setMatchProfilePictureUrls(Map<String, String> profilePictureUrls) {
        this.matchProfilePictureUrls = new HashMap<>(profilePictureUrls);
    }
}
