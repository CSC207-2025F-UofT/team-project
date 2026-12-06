package use_case.book_appointment;

import java.time.LocalDateTime;

public class BookAppointmentOutputData {
    private final String name;
    private final LocalDateTime startTime;

    public BookAppointmentOutputData(String name, LocalDateTime startTime) {
        this.name = name;
        this.startTime = startTime;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }
}
