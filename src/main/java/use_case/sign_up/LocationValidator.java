package use_case.sign_up;

/**
 * Defines the contract for validating user locations.
 */
public interface LocationValidator {

  boolean isValidCode(String zipCode, String countryCode);
}
