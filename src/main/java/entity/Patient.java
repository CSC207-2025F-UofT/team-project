package entity;

public class Patient {
    private final String patientName;
    private final String patientEmail;
    private final String visitReason;
    private final String phoneNumber;

    public Patient(String patientName, String patientEmail, String visitReason, String phoneNumber) {
        this.patientName = patientName;
        this.patientEmail = patientEmail;
        this.visitReason = visitReason;
        this.phoneNumber = phoneNumber;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientEmail() {
        return patientEmail;
    }

    public String getVisitReason() {
        return visitReason;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}