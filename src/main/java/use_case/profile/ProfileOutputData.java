package use_case.profile;

public class ProfileOutputData {
    private final String username;
    private final String name;
    private final String zipCode;
    private final String countryCode;

    public ProfileOutputData(String username, String name, String zipCode, String countryCode){
        this.username = username;
        this.name = name;
        this.zipCode = zipCode;
        this.countryCode = countryCode;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getZipCode(){
        return zipCode;
    }

    public String getCountryCode() {
        return countryCode;
    }
}
