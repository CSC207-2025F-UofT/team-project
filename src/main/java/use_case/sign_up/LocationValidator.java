package use_case.sign_up;

public interface LocationValidator {

    boolean IsValidCode(String zipCode, String countryCode);
}
