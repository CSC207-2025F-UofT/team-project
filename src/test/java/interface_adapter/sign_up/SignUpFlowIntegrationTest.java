package interface_adapter.sign_up;

import data_access.InMemoryUserDataAccess;
import entity.Country;
import entity.StudentTaskUser;
import entity.StudentUserFactory;
import org.junit.jupiter.api.Test;
import use_case.sign_up.SignUpInteractor;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the controller, interactor, presenter, view model and shared DAO together. */
class SignUpFlowIntegrationTest {

    @Test
    void publishesRegistrationResultAndMakesAccountAvailableToSharedStore() {
        InMemoryUserDataAccess userDao = new InMemoryUserDataAccess();
        StudentUserFactory userFactory = new StudentUserFactory(userDao.getNextUniqueId());
        SignUpViewModel viewModel = new SignUpViewModel();
        SignUpController controller = new SignUpController(
                new SignUpInteractor(userDao, new SignUpPresenter(viewModel), userFactory));
        AtomicInteger notifications = new AtomicInteger();
        viewModel.addListener(event -> {
            assertEquals(SignUpViewModel.SIGN_UP_RESULT, event.getPropertyName());
            notifications.incrementAndGet();
        });

        controller.signUp("student", "test-password", Country.CA);

        StudentTaskUser savedUser = userDao.findByUsername("student").orElseThrow();
        assertEquals(savedUser.getUniqueUserId(), viewModel.getCreatedUser().getUniqueUserId());
        assertEquals("student", viewModel.getCreatedUser().getUsername());
        assertEquals(Country.CA, savedUser.getCountryCode());
        assertEquals(2, userDao.getNextUniqueId());
        assertEquals(1, notifications.get());

        controller.signUp("student", "another-test-password", Country.US);
        controller.signUp("student", "another-test-password", Country.US);

        assertNull(viewModel.getCreatedUser());
        assertEquals("Username already exists.", viewModel.getMessage());
        assertSame(savedUser, userDao.findByUsername("student").orElseThrow());
        assertEquals(2, userDao.getNextUniqueId());
        assertEquals(3, notifications.get());
    }
}
