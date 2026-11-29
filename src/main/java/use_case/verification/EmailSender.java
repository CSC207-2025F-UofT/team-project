package use_case.verification;

public interface EmailSender {
    void sendEmail(String email, String subject, String content);
}
