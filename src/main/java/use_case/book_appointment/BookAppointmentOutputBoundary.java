package use_case.book_appointment;

import java.util.List;

public interface BookAppointmentOutputBoundary {
    void prepareSuccessView(BookAppointmentOutputData bookAppointmentOutputData);

    void prepareFailView(String errorMessage);

    void prepareDoctorList(List<String> doctorUsernames);
}
