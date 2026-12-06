package use_case.book_appointment;

import entity.Appointment;

import java.time.LocalDateTime;

public class BookAppointmentInteractor implements BookAppointmentInputBoundary {
    private static final int APPOINTMENT_MINUTES = 30;

    private final BookAppointmentDataAccessInterface bookAppointmentDataAccessObject;
    // Users are the doctors: only doctors have accounts
    private final BookAppointmentUserDataAccessInterface userDataAccessObject;
    private final BookAppointmentOutputBoundary bookAppointmentPresenter;

    public BookAppointmentInteractor(BookAppointmentDataAccessInterface bookAppointmentDataAccessObject,
                                     BookAppointmentUserDataAccessInterface userDataAccessObject,
                                     BookAppointmentOutputBoundary bookAppointmentPresenter) {
        this.bookAppointmentDataAccessObject = bookAppointmentDataAccessObject;
        this.userDataAccessObject = userDataAccessObject;
        this.bookAppointmentPresenter = bookAppointmentPresenter;
    }

    @Override
    public void loadDoctors() {
        try {
            bookAppointmentPresenter.prepareDoctorList(userDataAccessObject.getAllUsernames());
        }
        catch (RuntimeException e) {
            bookAppointmentPresenter.prepareFailView("Could not load doctors: " + e.getMessage());
        }
    }

    @Override
    public void execute(BookAppointmentInputData bookAppointmentInputData) {
        final String name = trim(bookAppointmentInputData.getName());
        final String email = trim(bookAppointmentInputData.getEmail());
        final String reason = trim(bookAppointmentInputData.getReason());
        final String phoneNumber = trim(bookAppointmentInputData.getPhoneNumber());
        final String doctorUsername = trim(bookAppointmentInputData.getDoctorUsername());
        final LocalDateTime startTime = bookAppointmentInputData.getStartTime();

        if (startTime == null) {
            bookAppointmentPresenter.prepareFailView("Please choose a time first.");
        }
        else if (!startTime.isAfter(LocalDateTime.now())) {
            bookAppointmentPresenter.prepareFailView("That time has already passed. Please choose another.");
        }
        else if (doctorUsername.isEmpty()) {
            bookAppointmentPresenter.prepareFailView("Please choose a doctor.");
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
            try {
                // The list on screen may be out of date (e.g. an account was removed since it loaded)
                if (!userDataAccessObject.getAllUsernames().contains(doctorUsername)) {
                    bookAppointmentPresenter.prepareFailView("That doctor is no longer available. Please choose another.");
                    return;
                }
                final Appointment appointment = new Appointment(name, doctorUsername, startTime,
                        startTime.plusMinutes(APPOINTMENT_MINUTES), email, reason, phoneNumber);
                bookAppointmentDataAccessObject.save(appointment);
                bookAppointmentPresenter.prepareSuccessView(
                        new BookAppointmentOutputData(name, doctorUsername, startTime));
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
