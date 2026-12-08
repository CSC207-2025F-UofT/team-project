package UseCases.Core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import Entities.User;
import org.junit.Test;

public class UserContainerTest {
    @Test
    public void exposesUserQuestionnaireAndMatchingData() {
        User user = User.UserFactory("alice", "password", null);
        UserQuestionnaireData questionnaire = new UserQuestionnaireData("alice");
        UserMatchingData matching = new UserMatchingData("alice");
        UserContainer container = new UserContainer(user, questionnaire, matching, null);

        assertSame(user, container.getUser());
        assertEquals("alice", container.getUsername());
        assertSame(questionnaire, container.getUserQuestionnaireData());
        assertSame(matching, container.getUserMatchingData());
    }
}
