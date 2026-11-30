package use_case.doctor_calendar;

import entity.Appointment;

import java.time.YearMonth;

/**
 * DAO interface for the ViewDoctorCalendar Use Case.
 */
public interface ViewDoctorCalendarDataAccessInterface {

    /**
     * Returns the array of all the appointment of a doctor.
     *@param doctorUsername the username of a doctor
     * @return the array of all the appointment of a doctor in the selected month
     */
    Appointment[]  getAppointment(String doctorUsername, YearMonth selectedMonth);

    /**
     * Check if the doctor has any appointment.
     *@param doctorUsername the username of a doctor
     * @return True if the doctor has any upcoming appointments
     */
    Boolean  existsAppointment(String doctorUsername);
}