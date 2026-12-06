package interface_adapter.book_appointment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookAppointmentState {
    private String name = "";
    private String email = "";
    private String reason = "";
    private String phoneNumber = "";
    private String doctorUsername = "";
    private List<String> doctorUsernames = new ArrayList<>();
    private LocalDateTime selectedTime;
    private String errorMessage;
    private String successMessage;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getDoctorUsername() {
        return doctorUsername;
    }

    public void setDoctorUsername(String doctorUsername) {
        this.doctorUsername = doctorUsername;
    }

    public List<String> getDoctorUsernames() {
        return doctorUsernames;
    }

    public void setDoctorUsernames(List<String> doctorUsernames) {
        this.doctorUsernames = doctorUsernames;
    }

    public LocalDateTime getSelectedTime() {
        return selectedTime;
    }

    public void setSelectedTime(LocalDateTime selectedTime) {
        this.selectedTime = selectedTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }
}
