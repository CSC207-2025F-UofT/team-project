package interface_adapter.doctor_calendar;

import entity.Appointment;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class DoctorCalendarState {
    private List<Appointment> appointments = new ArrayList<>();
    private String userError = null;
    private YearMonth currentMonth= YearMonth.now();

    public YearMonth getCurrentMonth() {
        return currentMonth;
    }

    public void setCurrentMonth(YearMonth currentMonth) {
        this.currentMonth = currentMonth;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void setAppointments(List<Appointment> appointments) {
        this.appointments = appointments;
    }

    public String getUserError() {
        return userError;
    }

    public void setUserError(String userError) {
        this.userError = userError;
    }
}
