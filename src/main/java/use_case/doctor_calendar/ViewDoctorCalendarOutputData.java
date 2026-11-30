package use_case.doctor_calendar;

import entity.Appointment;

import java.time.YearMonth;

public class ViewDoctorCalendarOutputData {
    private final Appointment[] doctorAppointment;
    private final YearMonth selectedMonth;


    public ViewDoctorCalendarOutputData(Appointment[] doctorAppointment, YearMonth selectedMonth) {
        this.doctorAppointment = doctorAppointment;
        this.selectedMonth = selectedMonth;
    }

    public Appointment[] getDoctorAppointment(){
        return this.doctorAppointment;
    }

    public YearMonth getSelectedMonth(){
        return this.selectedMonth;
    }
}
