package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.Test;

class LogoutInteractorTest {

    @Test
    void successTest() {
        InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
        userRepository.save(new User("Paul", "password"));
        userRepository.setCurrentUsername("Paul");
        final boolean[] successCalled = {false};

        LogoutOutputBoundary presenter = outputData -> {
            assertEquals("Paul", outputData.getUsername());
            successCalled[0] = true;
        };

        new LogoutInteractor(userRepository, presenter).execute();
        assertTrue(successCalled[0], "prepareSuccessView was not called.");
        assertNull(userRepository.getCurrentUsername());
    }
}
