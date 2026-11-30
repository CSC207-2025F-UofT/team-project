package use_case.doctor_calendar;

import entity.Appointment;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;

public class ViewDoctorCalendarOutputData {
    private final HashMap<LocalDate, List<String[]>> appointmentMap;
    private final YearMonth selectedMonth;


    public ViewDoctorCalendarOutputData(HashMap<LocalDate, List<String[]>> appointmentMap, YearMonth selectedMonth) {
        this.appointmentMap = appointmentMap;
        this.selectedMonth = selectedMonth;
    }

    public HashMap<LocalDate, List<String[]>> getDoctorAppointment(){
        return this.appointmentMap;
    }

    public YearMonth getSelectedMonth(){
        return this.selectedMonth;
    }
}
