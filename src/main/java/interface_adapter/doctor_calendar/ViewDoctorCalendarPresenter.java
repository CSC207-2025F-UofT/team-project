package interface_adapter.doctor_calendar;

import entity.Appointment;
import interface_adapter.ViewManagerModel;
import use_case.doctor_calendar.ViewDoctorCalendarOutputBoundary;
import use_case.doctor_calendar.ViewDoctorCalendarOutputData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ViewDoctorCalendarPresenter implements ViewDoctorCalendarOutputBoundary {

    private final CalendarViewModel calendarViewModel;
    private final ViewManagerModel viewManagerModel;

    public ViewDoctorCalendarPresenter(CalendarViewModel calendarViewModel, ViewManagerModel viewManagerModel) {
        this.calendarViewModel = calendarViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(ViewDoctorCalendarOutputData response) {
        final DoctorCalendarState doctorCalendarState = calendarViewModel.getState();

        HashMap<LocalDate, List<String[]>> appointmentMap = new HashMap<>();
        Appointment[] appointments = response.getDoctorAppointment();
        for (Appointment appointment : appointments){
            LocalDate date = appointment.getDate();
            String title = appointment.getTitle();
            String details = appointment.getDetail();
            String[] info_appointment = {title, details};
            if (!appointmentMap.containsKey(date)){
                List<String[]> appointmentListDate = new ArrayList<>();
                appointmentListDate.add(info_appointment);
                appointmentMap.put(date, appointmentListDate);
            }
            else{
                appointmentMap.get(date).add(info_appointment);
            }
        }

        doctorCalendarState.setAppointmentMap(appointmentMap);
        doctorCalendarState.setCurrentMonth(response.getSelectedMonth());

        calendarViewModel.notifyStateChanged();

        viewManagerModel.setState(CalendarViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DoctorCalendarState doctorCalendarState = calendarViewModel.getState();
        doctorCalendarState.setUserError(errorMessage);
        calendarViewModel.notifyStateChanged();
    }
}
