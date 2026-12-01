package use_case.confirm_email;

import interface_adapter.confirm_email.ConfirmEmailController;

public class ConfirmEmailOutputData {
    private String message;

    public ConfirmEmailOutputData(String message){
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
