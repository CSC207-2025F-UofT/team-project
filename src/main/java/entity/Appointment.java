package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Appointment {
    private final int appointmentID;
    private final String patientID;
    private final String patientName;
    private final User doctor;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String patientPhoneNumber;
    private final String visitReason;

    public Appointment(int appointmentID, String patientID, String patientName, User doctor,
                       LocalDateTime startTime, LocalDateTime endTime, String patientPhoneNumber,
                       String visitReason){
        this.appointmentID = appointmentID;
        this.patientID = patientID;
        this.patientName = patientName;
        this.doctor = doctor;
        this.startTime = startTime;
        this.endTime = endTime;
        this.patientPhoneNumber = patientPhoneNumber;
        this.visitReason = visitReason;
    }

    public String getTitle(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String startMinutes = this.startTime.format(formatter);
        String endMinutes = this.endTime.format(formatter);
        return startMinutes + "-" + endMinutes;
    }

    public int getAppointmentID() {
        return appointmentID;
    }

    public String getPatientID() {
        return patientID;
    }

    public String getPatientName() {
        return patientName;
    }

    public User getDoctor() {
        return doctor;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getPatientPhoneNumber() {
        return patientPhoneNumber;
    }

    public String getVisitReason() {
        return visitReason;
    }
}
