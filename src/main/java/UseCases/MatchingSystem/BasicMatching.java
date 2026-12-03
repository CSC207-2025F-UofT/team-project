package UseCases.MatchingSystem;

import Entities.User;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserContainer;

import java.util.*;

public class BasicMatching implements MatchingSystemInterface {
    static class Candidate {
        public final Integer score;
        public final UserContainer userContainer;

        public Candidate(Integer score, UserContainer userContainer) {
            this.score = score;
            this.userContainer = userContainer;
        }

        public Integer getScore() {
            return score;
        }

        public UserContainer getUserContainer() {
            return userContainer;
        }
    }

    @Override
    public UserContainer[] suggest(UserContainer source, HashSet<String> seen, MatchingSystemConfig config) {
        UserContainer[] result = new UserContainer[0];
        PriorityQueue<Candidate> winners = new PriorityQueue<>(
                Comparator.comparingInt(Candidate::getScore)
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
                winners.add(new Candidate(score, coworkerContainer));
                continue;
            }
            if (winners.peek().score < score) {
                winners.poll();
                winners.add(new Candidate(score, coworkerContainer));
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

    private UserContainer[] transformWinners(PriorityQueue<Candidate> winners) {
        Candidate[] winnersArray = winners.toArray(new Candidate[0]);
        Arrays.sort(winnersArray,
                Comparator.comparingInt(Candidate::getScore).reversed()
        );
        return Arrays.stream(winnersArray)
                .map(Candidate::getUserContainer)
                .toArray(UserContainer[]::new);
    }
}
