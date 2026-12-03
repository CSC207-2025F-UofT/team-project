package UseCases.MatchingSystem;

import Entities.User;
import UseCases.Core.MatchedCandidate;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;

import java.util.*;

public class BasicMatching implements MatchingSystemInterface {
    @Override
    public UserContainer[] suggest(UserContainer source, MatchingSystemConfig config) {
        HashSet<String> seen = source.getUserMatchingData().getSeenOthers();
        UserContainer[] result = new UserContainer[0];
        PriorityQueue<MatchedCandidate> winners = new PriorityQueue<>(
                Comparator.comparingInt(MatchedCandidate::getScore)
        );
        HashMap<String, User> coworkers = source.getUser()
                .getCoworkers(config.isEnforceSameDepartment());

        int limit = config.getLimit();
        for (User coworker : coworkers.values()) {
            String coworkerUsername = coworker.getUsername();
            if (seen.contains(coworkerUsername)) {
                continue;
            }
            UserContainer coworkerContainer = UseCaseManager.getInstance().getUserContainer(coworkerUsername);
            int score = calcScore(source, coworkerContainer);
            if (winners.size() < limit) {
                winners.add(new MatchedCandidate(coworkerContainer, score));
                continue;
            }
            if (winners.peek().getScore() < score) {
                winners.poll();
                winners.add(new MatchedCandidate(coworkerContainer, score));
            }
        }
        return transformWinners(winners);
    }

    private Integer calcScore(UserContainer source, UserContainer other) {
        int matches = 0;
        HashMap<String, Object> sourceData = source.getUserQuestionnaireData().getData();
        HashMap<String, Object> otherData = other.getUserQuestionnaireData().getData();
        for (String key : sourceData.keySet()) {
            if (sourceData.get(key).equals(otherData.get(key))) {
                matches += 1;
            }
        }
        return matches;
    }

    private UserContainer[] transformWinners(PriorityQueue<MatchedCandidate> winners) {
        MatchedCandidate[] winnersArray = winners.toArray(new MatchedCandidate[0]);
        Arrays.sort(winnersArray,
                Comparator.comparingInt(MatchedCandidate::getScore).reversed()
        );
        return Arrays.stream(winnersArray)
                .map(MatchedCandidate::getCandidate)
                .toArray(UserContainer[]::new);
    }
}
