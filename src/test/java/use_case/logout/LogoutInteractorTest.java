package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryStudentDataAccessObject;
import entity.Student;
import entity.StudentFactory;
import org.junit.jupiter.api.Test;

class LogoutInteractorTest {

  @Test
  void successTest() {
    InMemoryStudentDataAccessObject userRepository = new InMemoryStudentDataAccessObject();

    // For the success test, we need to add Paul to the data access repository before we log in.
    StudentFactory factory = new StudentFactory();
    Student student = factory.create("Paul", "password");
    userRepository.save(student);
    userRepository.setCurrentUsername("Paul");

    // This creates a successPresenter that tests whether the test case is as we expect.
    LogoutOutputBoundary successPresenter =
        new LogoutOutputBoundary() {
          @Override
          public void prepareSuccessView(LogoutOutputData user) {
            assertEquals("Paul", user.getUsername());
            assertNull(userRepository.getCurrentUsername());
          }
        };

    LogoutInputBoundary interactor = new LogoutInteractor(userRepository, successPresenter);
    interactor.execute();
    assertNull(userRepository.getCurrentUsername());
  }
}
