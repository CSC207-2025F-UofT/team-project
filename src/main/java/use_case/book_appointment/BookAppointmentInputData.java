package use_case.book_appointment;

import java.time.LocalDateTime;

public class BookAppointmentInputData {

    private final String name;
    private final String email;
    private final String reason;
    private final String phoneNumber;
    private final LocalDateTime startTime;

    public BookAppointmentInputData(String name, String email, String reason, String phoneNumber,
                                    LocalDateTime startTime) {
        this.name = name;
        this.email = email;
        this.reason = reason;
        this.phoneNumber = phoneNumber;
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

    public LocalDateTime getStartTime() {
        return startTime;
    }

}
