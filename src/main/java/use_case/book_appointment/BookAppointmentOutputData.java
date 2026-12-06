package use_case.book_appointment;

import java.time.LocalDateTime;

public class BookAppointmentOutputData {
    private final String name;
    private final String doctorUsername;
    private final LocalDateTime startTime;

    public BookAppointmentOutputData(String name, String doctorUsername, LocalDateTime startTime) {
        this.name = name;
        this.doctorUsername = doctorUsername;
        this.startTime = startTime;
    }

    public String getName() {
        return name;
    }

    public String getDoctorUsername() {
        return doctorUsername;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }
}
