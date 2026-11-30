package interface_adapter.doctor_calendar;

import use_case.doctor_calendar.ViewDoctorCalendarInputBoundary;
import use_case.doctor_calendar.ViewDoctorCalendarInputData;

import java.time.YearMonth;

/**
 * Controller for the ViewDoctorCalendar Use Case.
 */

public class ViewDoctorCalendarController {

    private final ViewDoctorCalendarInputBoundary viewDoctorCalendarInteractor;

    public ViewDoctorCalendarController(ViewDoctorCalendarInputBoundary viewDoctorCalendarInteractor) {
        this.viewDoctorCalendarInteractor = viewDoctorCalendarInteractor;
    }

    /**
     * Executes the ViewDoctorCalendar Use Case.
     * @param doctorUsername the username of the doctor
     */
    public void execute(String doctorUsername, YearMonth selectedMonth){
        final ViewDoctorCalendarInputData calendarInputData = new ViewDoctorCalendarInputData(doctorUsername, selectedMonth);
        viewDoctorCalendarInteractor.execute(calendarInputData);
    }
}
