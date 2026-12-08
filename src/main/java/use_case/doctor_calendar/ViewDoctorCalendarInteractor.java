package use_case.doctor_calendar;

import entity.Appointment;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;

public class ViewDoctorCalendarInteractor implements ViewDoctorCalendarInputBoundary{
    private final ViewDoctorCalendarDataAccessInterface viewDoctorCalendarDataAccessObject;
    private final ViewDoctorCalendarOutputBoundary viewDoctorCalendarPresenter;

    public ViewDoctorCalendarInteractor(ViewDoctorCalendarDataAccessInterface viewDoctorCalendarDataAccessObject,
                                        ViewDoctorCalendarOutputBoundary viewDoctorCalendarPresenter) {
        this.viewDoctorCalendarDataAccessObject = viewDoctorCalendarDataAccessObject;
        this.viewDoctorCalendarPresenter = viewDoctorCalendarPresenter;
    }

    @Override
    public void execute(ViewDoctorCalendarInputData viewDoctorCalendarInputData) {
        if (!viewDoctorCalendarDataAccessObject.existsAppointment(
                viewDoctorCalendarInputData.getDoctorUsername())){
            viewDoctorCalendarPresenter.prepareFailView("No appointment yet");
        }
        else{
            String DoctorUsername = viewDoctorCalendarInputData.getDoctorUsername();
            YearMonth selectedMonth = viewDoctorCalendarInputData.getSelectedMonth();
            HashMap<LocalDate, List<String[]>> appointments = viewDoctorCalendarDataAccessObject
                    .getAppointmentMap(DoctorUsername, selectedMonth);
            ViewDoctorCalendarOutputData outputData = new
                    ViewDoctorCalendarOutputData(appointments, selectedMonth);
            viewDoctorCalendarPresenter.prepareSuccessView(outputData);
        }
    }
}
