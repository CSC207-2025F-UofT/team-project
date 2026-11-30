package data_access;

import entity.Appointment;
import use_case.doctor_calendar.ViewDoctorCalendarDataAccessInterface;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;

public class CalendarDataAccessObject implements ViewDoctorCalendarDataAccessInterface {
    @Override
    public HashMap<LocalDate, List<String[]>> getAppointmentMap(String doctorUsername, YearMonth selectedMonth) {
        return new HashMap<>();
    }

    @Override
    public Boolean existsAppointment(String doctorUsername) {
        return null;
    }
}
