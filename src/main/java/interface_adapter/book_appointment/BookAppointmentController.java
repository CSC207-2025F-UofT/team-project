package interface_adapter.book_appointment;

import use_case.book_appointment.BookAppointmentInputBoundary;
import use_case.book_appointment.BookAppointmentInputData;

import java.time.LocalDateTime;

public class BookAppointmentController {
    private final BookAppointmentInputBoundary patientBookAppointmentUseCaseInteractor;

    public BookAppointmentController(BookAppointmentInputBoundary patientBookAppointmentUseCaseInteractor) {
        this.patientBookAppointmentUseCaseInteractor = patientBookAppointmentUseCaseInteractor;
    }

    public void execute(String name, String email, String reason, String phoneNumber,
                        String doctorUsername, LocalDateTime startTime) {
        final BookAppointmentInputData bookAppointmentInputData = new BookAppointmentInputData(
                name, email, reason, phoneNumber, doctorUsername, startTime);

        patientBookAppointmentUseCaseInteractor.execute(bookAppointmentInputData);

    }

    public void loadDoctors() {
        patientBookAppointmentUseCaseInteractor.loadDoctors();
    }
}
