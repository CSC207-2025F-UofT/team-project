package use_case.change_password;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.UserFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ChangePasswordInteractorTest {

  private InMemoryUserDataAccessObject userRepository;
  private RecordingPresenter presenter;
  private ChangePasswordInputBoundary interactor;

  @BeforeEach
  void setUp() {
    userRepository = new InMemoryUserDataAccessObject();
    userRepository.save(new UserFactory().create("Paul", "oldPassword"));
    presenter = new RecordingPresenter();
    interactor = new ChangePasswordInteractor(userRepository, presenter, new UserFactory());
  }

  @Test
  void successChangesThePasswordAndReportsTheUsername() {
    interactor.execute(new ChangePasswordInputData("newPassword", "Paul"));

    assertEquals("Paul", presenter.successUsername);
    assertNull(presenter.error);
    assertEquals("newPassword", userRepository.get("Paul").getPassword());
  }

  @Test
  void failureEmptyPasswordKeepsTheOldPassword() {
    interactor.execute(new ChangePasswordInputData("", "Paul"));

    assertEquals("New password cannot be empty", presenter.error);
    assertNull(presenter.successUsername);
    assertEquals("oldPassword", userRepository.get("Paul").getPassword());
  }

  /** Records what the interactor sent, so each test can check it afterwards. */
  private static final class RecordingPresenter implements ChangePasswordOutputBoundary {
    private String successUsername;
    private String error;

    @Override
    public void prepareSuccessView(ChangePasswordOutputData outputData) {
      successUsername = outputData.getUsername();
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }
}
