package interface_adapter.doctor_calendar;

import entity.Appointment;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class DoctorCalendarState {
    HashMap<LocalDate, List<String[]>> appointmentMap = new HashMap<>();
    private String userError = null;
    private YearMonth currentMonth= YearMonth.now();

    public YearMonth getCurrentMonth() {
        return currentMonth;
    }

    public void setCurrentMonth(YearMonth currentMonth) {
        this.currentMonth = currentMonth;
    }

    public HashMap<LocalDate, List<String[]>> getAppointmentMap() {
        return appointmentMap;
    }

    public void setAppointmentMap(HashMap<LocalDate, List<String[]>> appointmentMap) {
        this.appointmentMap = appointmentMap;
    }

    public String getUserError() {
        return userError;
    }

    public void setUserError(String userError) {
        this.userError = userError;
    }
}
