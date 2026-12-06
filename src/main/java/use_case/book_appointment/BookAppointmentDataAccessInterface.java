package use_case.book_appointment;

import entity.Appointment;

/**
 * DAO interface for the BookAppointment Use Case.
 */
public interface BookAppointmentDataAccessInterface {

    /**
     * Saves a new appointment.
     * @param appointment the appointment to book
     * @throws RuntimeException if the appointment could not be saved
     */
    void save(Appointment appointment);

}
