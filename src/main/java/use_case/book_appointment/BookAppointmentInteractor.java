package use_case.book_appointment;

import entity.Appointment;

import java.time.LocalDateTime;

public class BookAppointmentInteractor implements BookAppointmentInputBoundary {
    private static final int APPOINTMENT_MINUTES = 30;
    private static final String DOCTOR_USERNAME = "";

    private final BookAppointmentDataAccessInterface bookAppointmentDataAccessObject;
    private final BookAppointmentOutputBoundary bookAppointmentPresenter;

    public BookAppointmentInteractor(BookAppointmentDataAccessInterface bookAppointmentDataAccessObject,
                                     BookAppointmentOutputBoundary bookAppointmentPresenter) {
        this.bookAppointmentDataAccessObject = bookAppointmentDataAccessObject;
        this.bookAppointmentPresenter = bookAppointmentPresenter;
    }

    @Override
    public void execute(BookAppointmentInputData bookAppointmentInputData) {
        final String name = trim(bookAppointmentInputData.getName());
        final String email = trim(bookAppointmentInputData.getEmail());
        final String reason = trim(bookAppointmentInputData.getReason());
        final String phoneNumber = trim(bookAppointmentInputData.getPhoneNumber());
        final LocalDateTime startTime = bookAppointmentInputData.getStartTime();

        if (startTime == null) {
            bookAppointmentPresenter.prepareFailView("Please choose a time first.");
        }
        else if (!startTime.isAfter(LocalDateTime.now())) {
            bookAppointmentPresenter.prepareFailView("That time has already passed. Please choose another.");
        }
        else if (name.isEmpty()) {
            bookAppointmentPresenter.prepareFailView("Please enter your full name.");
        }
        else if (email.isEmpty() || !email.contains("@")) {
            bookAppointmentPresenter.prepareFailView("Please enter a valid email address.");
        }
        else if (reason.isEmpty()) {
            bookAppointmentPresenter.prepareFailView("Please enter a reason for the visit.");
        }
        else {
            final Appointment appointment = new Appointment(name, DOCTOR_USERNAME, startTime,
                    startTime.plusMinutes(APPOINTMENT_MINUTES), email, reason, phoneNumber);
            try {
                bookAppointmentDataAccessObject.save(appointment);
                bookAppointmentPresenter.prepareSuccessView(new BookAppointmentOutputData(name, startTime));
            }
            catch (RuntimeException e) {
                bookAppointmentPresenter.prepareFailView("Could not book appointment: " + e.getMessage());
            }
        }
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
