package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addDoctorCalendarView()
                .addStartView()
                .addPatientCalendarView()
                .addViewTimesView()
                .addBookAppointmentView()
                .addLoginUseCase()
                .addSignupUseCase()
                .addViewDoctorCalendarUseCase()
                .addViewTimesUseCase()
                .addBookAppointmentUseCase()
                .addLogoutUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}