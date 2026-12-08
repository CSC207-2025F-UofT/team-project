package use_case.book_appointment;

import entity.Appointment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BookAppointmentInteractorTest {

    private static final LocalDateTime FUTURE = LocalDateTime.now().plusDays(1).withSecond(0).withNano(0);

    private FakeAppointmentDAO appointmentDAO;
    private FakeDoctorsDAO doctorDAO;
    private RecordingPresenter presenter;
    private BookAppointmentInteractor interactor;

    @BeforeEach
    void setUp() {
        appointmentDAO = new FakeAppointmentDAO();
        doctorDAO = new FakeDoctorsDAO(List.of("dr1", "dr2"));
        presenter = new RecordingPresenter();
        interactor = new BookAppointmentInteractor(appointmentDAO, doctorDAO, presenter);
    }

    private static BookAppointmentInputData input(String name, String email, String reason, String phone,
                                                  String doctor, LocalDateTime start) {
        return new BookAppointmentInputData(name, email, reason, phone, doctor, start);
    }

    private static BookAppointmentInputData validInput() {
        return input("Jane Doe", "jane@mail.com", "Checkup", "1234567890", "dr1", FUTURE);
    }

    private void assertFailedWith(String expectedMessage) {
        assertNull(presenter.successData, "Use case success is unexpected.");
        assertEquals(expectedMessage, presenter.errorMessage);
        assertTrue(appointmentDAO.saved.isEmpty(), "Nothing should be saved on failure.");
    }

  private static class FakeAppointmentDAO implements BookAppointmentDataAccessInterface {
    final List<Appointment> saved = new ArrayList<>();
    String failWith;

    @Override
    public void save(Appointment appointment) {
      if (failWith != null) {
        throw new RuntimeException(failWith);
      }
      saved.add(appointment);
    }
  }

  private static class FakeDoctorsDAO implements BookAppointmentUserDataAccessInterface {
    private final List<String> usernames;
    String failWith;

    FakeDoctorsDAO(List<String> usernames) {
      this.usernames = usernames;
    }

    @Override
    public List<String> getAllUsernames() {
      if (failWith != null) {
        throw new RuntimeException(failWith);
      }
      return usernames;
    }
  }

  private static class RecordingPresenter implements BookAppointmentOutputBoundary {
    BookAppointmentOutputData successData;
    String errorMessage;
    List<String> doctorList;

    @Override
    public void prepareSuccessView(BookAppointmentOutputData data) {
      successData = data;
    }

    @Override
    public void prepareFailView(String message) {
      errorMessage = message;
    }

    @Override
    public void prepareDoctorList(List<String> doctorUsernames) {
      doctorList = doctorUsernames;
    }
  }

    // Success Scenario: gets the right info and saves the right info
    @Test
    void successTest() {
        interactor.execute(validInput());

        assertNull(presenter.errorMessage, "Use case failure is unexpected.");
        assertNotNull(presenter.successData);
        assertEquals("Jane Doe", presenter.successData.getName());
        assertEquals("dr1", presenter.successData.getDoctorUsername());
        assertEquals(FUTURE, presenter.successData.getStartTime());

        assertEquals(1, appointmentDAO.saved.size());
        Appointment saved = appointmentDAO.saved.get(0);
        assertEquals("Jane Doe", saved.getPatientName());
        assertEquals("dr1", saved.getDoctorUsername());
        assertEquals(FUTURE, saved.getStartTime());
        assertEquals("jane@mail.com", saved.getPatientEmail());
        assertEquals("Checkup", saved.getVisitReason());
        assertEquals("1234567890", saved.getPhoneNumber());
    }

    // Tests for where an input is incorrect
    @Test
    void nullStartTimeTest() {
        interactor.execute(input("Jane Doe", "jane@mail.com", "Checkup", "1234567890",
                "dr1", null));
        assertFailedWith("Please choose a time first.");
    }

    @Test
    void emptyDoctorTest() {
        interactor.execute(input("Jane Doe", "jane@mail.com", "Checkup", "1234567890",
                "", FUTURE));
        assertFailedWith("Please choose a doctor.");
    }

    @Test
    void emptyNameTest() {
        interactor.execute(input("  ", "jane@mail.com", "Checkup", "1234567890",
                "dr1", FUTURE));
        assertFailedWith("Please enter your full name.");
    }

    @Test
    void emailWithoutAtSignTest() {
        interactor.execute(input("Jane Doe", "janemail.com", "Checkup", "1234567890",
                "dr1", FUTURE));
        assertFailedWith("Please enter a valid email address.");
    }

    @Test
    void emptyEmailTest() {
        interactor.execute(input("Jane Doe", "", "Checkup", "", "dr1", FUTURE));
        assertFailedWith("Please enter a valid email address.");
    }

    @Test
    void emptyReasonTest() {
        interactor.execute(input("Jane Doe", "jane@mail.com", "  ", "", "dr1", FUTURE));
        assertFailedWith("Please enter a reason for the visit.");
    }

    @Test
    void saveFailsTest() {
        appointmentDAO.failWith = "calendar API down";
        interactor.execute(validInput());

        assertNull(presenter.successData);
        assertEquals("Could not book appointment: calendar API down", presenter.errorMessage);
    }

    @Test
    void loadDoctorsSuccessTest() {
        interactor.loadDoctors();

        assertNull(presenter.errorMessage);
        assertEquals(List.of("dr1", "dr2"), presenter.doctorList);
    }

}