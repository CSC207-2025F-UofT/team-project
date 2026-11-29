package use_case.confirm_email;

public interface ConfirmEmailInputBoundary {
    void execute(String code);
}
