package interface_adapter.book_appointment;

import use_case.book_appointment.BookAppointmentInputBoundary;
import use_case.book_appointment.BookAppointmentInputData;

public class BookAppointmentController {
    private final BookAppointmentInputBoundary patientBookAppointmentUseCaseInteractor;

    public BookAppointmentController(BookAppointmentInputBoundary patientBookAppointmentUseCaseInteractor) {
        this.patientBookAppointmentUseCaseInteractor = patientBookAppointmentUseCaseInteractor;
    }

    public void execute(String name, String reason, String phoneNumber) {
        final BookAppointmentInputData bookAppointmentInputData = new BookAppointmentInputData(
                name, reason, phoneNumber);

        patientBookAppointmentUseCaseInteractor.execute(bookAppointmentInputData);

    }
}
