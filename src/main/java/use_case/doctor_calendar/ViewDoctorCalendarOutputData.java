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

    Appointment[] getDoctorAppointment(){
        return this.doctorAppointment;
    }

    YearMonth getSelectedMonth(){
        return this.selectedMonth;
    }
}
