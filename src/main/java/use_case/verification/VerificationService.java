package use_case.verification;
import java.security.SecureRandom;

public class VerificationService {

    private String code;
    private final EmailSender mailjetEmailSender;
    public enum ConfirmationPurpose{
        REGISTER,
        FORGOT_PASSWORD
    };
    private ConfirmationPurpose confirmationPurpose;

    public VerificationService(EmailSender mailjetEmailSender) {
        this.mailjetEmailSender = mailjetEmailSender;
    }

    public void generateCode(){
        SecureRandom random = new SecureRandom();
        code = String.valueOf(100000 + random.nextInt(899999));
    }

    public void sendCode(String email){
        mailjetEmailSender.sendEmail(email, "Verification Code", "Your code is: " + code);
    }

    public boolean verifyCode(String code){
        return this.code.equals(code);
    }

    public void setPurpose(ConfirmationPurpose confirmationPurpose){
        this.confirmationPurpose = confirmationPurpose;
    }

    public  ConfirmationPurpose getPurpose(){
        return this.confirmationPurpose;
    }

    public void reset(){
        this.code = null;
        this.confirmationPurpose = null;
    }
}
