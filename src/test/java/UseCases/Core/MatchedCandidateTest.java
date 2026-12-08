package UseCases.Core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import Entities.User;
import org.junit.Test;

public class MatchedCandidateTest {
    @Test
    public void exposesCandidateAndScore() {
        UserContainer container = new UserContainer(
                User.UserFactory("bob", "password", null),
                new UserQuestionnaireData("bob"),
                new UserMatchingData("bob"),
                null);
        MatchedCandidate candidate = new MatchedCandidate(container, 42);

        assertSame(container, candidate.getCandidate());
        assertEquals(Integer.valueOf(42), candidate.getScore());
    }
}
