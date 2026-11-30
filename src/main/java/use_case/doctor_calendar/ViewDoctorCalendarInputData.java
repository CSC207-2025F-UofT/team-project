package use_case.doctor_calendar;

import java.time.YearMonth;

public class ViewDoctorCalendarInputData {

    private final String doctorUsername;
    private final YearMonth selectedMonth;

    public ViewDoctorCalendarInputData(String doctorUsername, YearMonth selectedMonth) {
        this.doctorUsername = doctorUsername;
        this.selectedMonth = selectedMonth;
    }

    String getDoctorUsername(){
        return this.doctorUsername;
    }

    YearMonth getSelectedMonth(){return this.selectedMonth; }
}
