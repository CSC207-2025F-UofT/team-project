package entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Appointment {
    private final String patientName;
    private final String doctorUsername;
    private final LocalDateTime startTime;
    private final LocalDateTime endTime;
    private final String patientEmail;
    private final String visitReason;
    private final String phoneNumber;

    public Appointment(String patientName, String doctorUsername,
                       LocalDateTime startTime, LocalDateTime endTime, String patientEmail,
                       String visitReason){
        this(patientName, doctorUsername, startTime, endTime, patientEmail, visitReason, "");
    }

    public Appointment(String patientName, String doctorUsername,
                       LocalDateTime startTime, LocalDateTime endTime, String patientEmail,
                       String visitReason, String phoneNumber){
        this.patientName = patientName;
        this.doctorUsername = doctorUsername;
        this.startTime = startTime;
        this.endTime = endTime;
        this.patientEmail = patientEmail;
        this.visitReason = visitReason;
        this.phoneNumber = phoneNumber;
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
                "Patient's Email: " + this.patientEmail + "<br>" +
                "Date: " + date + "<br>" +
                "Start Time: " + startMinutes + "<br>" +
                "End Time: " + endMinutes + "<br>" +
                "Visit Reason: " + this.visitReason + "</html>";
    }

    public LocalDateTime getDateTime(){
        return this.startTime;
    }

    public LocalDateTime getEndTime() {return endTime;}

    public String getDoctorUsername() {return doctorUsername;}

    public String getPatientName() {return patientName;}

    public String getPatientEmail() {return patientEmail;}

    public String getVisitReason() {return visitReason;}

    public String getPhoneNumber() {return phoneNumber;}
}
