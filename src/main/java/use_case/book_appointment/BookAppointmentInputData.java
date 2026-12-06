package use_case.book_appointment;

import java.time.LocalDateTime;

public class BookAppointmentInputData {

    private final String name;
    private final String email;
    private final String reason;
    private final String phoneNumber;
    private final String doctorUsername;
    private final LocalDateTime startTime;

    public BookAppointmentInputData(String name, String email, String reason, String phoneNumber,
                                    String doctorUsername, LocalDateTime startTime) {
        this.name = name;
        this.email = email;
        this.reason = reason;
        this.phoneNumber = phoneNumber;
        this.doctorUsername = doctorUsername;
        this.startTime = startTime;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getReason() {
        return reason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getDoctorUsername() {
        return doctorUsername;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

}
