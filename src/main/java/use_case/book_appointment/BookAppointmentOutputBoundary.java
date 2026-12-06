package use_case.book_appointment;

public interface BookAppointmentOutputBoundary {
    void prepareSuccessView(BookAppointmentOutputData bookAppointmentOutputData);

    void prepareFailView(String errorMessage);
}
