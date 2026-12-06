package use_case.signUp;

import use_case.sign_up.SignUpInputData;

public class SignUpInputTest {
    public static void main(String[] args) {
        SignUpInputData input = new SignUpInputData(
                "carmenl",
                "sheep112",
                "carmen",
                "M5S 1A1",
                "CA",
                "sheep112"
        );

        check("username", "carmenl", input.getUsername());
        check("password", "sheep112", input.getPassword());
        check("name", "carmen", input.getName());
        check("postal code", "M5S 1A1", input.getZipCode());
        check("country code", "CA", input.getCountryCode());
        check("confirm password", "sheep112", input.getConfirmPassword());

        System.out.println("All checks passed!");
    }

    private static void check(String field, String expected,
                              String actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(field + " was stored incorrectly");
        }
    }
}