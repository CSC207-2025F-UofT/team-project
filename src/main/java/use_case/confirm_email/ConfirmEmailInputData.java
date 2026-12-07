package use_case.confirm_email;

public class ConfirmEmailInputData {
    private String code;

    public ConfirmEmailInputData(String code){
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
