package frameworks_and_drivers;

import use_case.verification.EmailSender;
import com.mailjet.client.*;
import com.mailjet.client.errors.MailjetException;
import com.mailjet.client.resource.Emailv31;
import org.json.JSONArray;
import org.json.JSONObject;

public class MailjetEmailSender implements EmailSender {

    private final MailjetClient mailjetClient;
    private final String senderEmail;

    public MailjetEmailSender() {
        ClientOptions options = ClientOptions.builder()
                    .apiKey(System.getenv("MAILJET_API_KEY"))
                .apiSecretKey(System.getenv("MAILJET_SECRET_KEY"))
                .build();

        this.mailjetClient = new MailjetClient(options);
        this.senderEmail = System.getenv("MAILJET_SENDER_EMAIL");
    }

    @Override
    public void sendEmail(String email, String subject, String content){
        JSONObject message = new JSONObject()
                .put("From", new JSONObject().put("Email", senderEmail))
                .put("To", new JSONArray().put(new JSONObject().put("Email", email)))
                .put("Subject", subject)
                .put("TextPart", content);
        MailjetRequest request = new MailjetRequest(Emailv31.resource)
                .property("Messages", new JSONArray().put(message));

        try {
            MailjetResponse response = mailjetClient.post(request);

            if (response.getStatus() >= 300) {
                throw new IllegalStateException("Email sending failed");
            }

        } catch (MailjetException e) {
            throw new IllegalStateException("Email sending failed", e);
        }
    }
}
