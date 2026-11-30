package use_case.sign_up;

import entity.Country;

/** Holds the username, password and selected country submitted by the user. */
public class SignUpInputData {
    private final String username;
    private final String password;
    private final Country countryCode;

    public SignUpInputData(String username, String password, Country countryCode) {
        this.username = username;
        this.password = password;
        this.countryCode = countryCode;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Country getCountryCode() {
        return countryCode;
    }
}
