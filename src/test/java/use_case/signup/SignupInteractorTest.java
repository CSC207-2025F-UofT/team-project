package use_case.signup;

import entity.User;
import entity.UserFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class SignupInteractorTest {

    private final UserFactory userFactory = new UserFactory();

    @Test
    public void testUserCreation() {
        final User user = userFactory.createUser(
                "TestUser",
                "Testing123!",
                "dummy@utoronto.ca",
                false
        );

        assertEquals("TestUser", user.getUsername());
        assertEquals("Testing123!", user.getPassword());
        assertEquals("dummy@utoronto.ca", user.getEmail());
        assertFalse(user.isAdmin());
    }
}