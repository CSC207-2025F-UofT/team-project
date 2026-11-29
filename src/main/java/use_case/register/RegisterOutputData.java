package use_case.register;

public class RegisterOutputData {
    private String error;

    public RegisterOutputData(String error){
        this.error = error;
    }

    public String getError() {
        return error;
    }
}
