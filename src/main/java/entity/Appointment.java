package entity;

import java.time.LocalDate;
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

    public String getDetail(){
        DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("HH:mm");
        DateTimeFormatter formatter2 = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        String startMinutes = this.startTime.format(formatter1);
        String endMinutes = this.endTime.format(formatter1);
        String date = this.startTime.format(formatter2);
        return "<html>Patient: " + this.patientName + "<br>" +
                "Patient's Phone Number: " + this.patientPhoneNumber + "<br>" +
                "Date: " + date + "<br>" +
                "Start Time: " + startMinutes + "<br>" +
                "End Time: " + endMinutes + "<br>" +
                "Visit Reason: " + this.visitReason + "</html>";
    }

    public LocalDate getDate(){
        return this.startTime.toLocalDate();
    }
}
