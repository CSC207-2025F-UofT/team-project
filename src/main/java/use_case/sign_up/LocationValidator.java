package use_case.sign_up;

public interface LocationValidator {

  boolean isValidCode(String zipCode, String countryCode);
}
