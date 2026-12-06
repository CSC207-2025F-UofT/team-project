package use_case.book_appointment;

public interface BookAppointmentInputBoundary {

    void execute(BookAppointmentInputData bookAppointmentInputData);

    /**
     * Loads the doctors a patient can choose from.
     */
    void loadDoctors();
}
