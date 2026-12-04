package use_case.book_appointment;

public class BookAppointmentInputData {

    private final String name;
    private final String reason;
    private final String phoneNumber;

    public BookAppointmentInputData(String name, String reason, String phoneNumber) {
        this.name = name;
        this.reason = reason;
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public String getReason() {
        return reason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

}
