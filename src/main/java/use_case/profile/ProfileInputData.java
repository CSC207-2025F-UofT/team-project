package use_case.profile;

public class ProfileInputData {

    private final String name;
    private final String zipCode;
    private final String countryCode;

    public ProfileInputData(String name, String zipCode, String countryCode){
        this.name = name;
        this.zipCode = zipCode;
        this.countryCode = countryCode;
    }

    public String getName() {
        return name;
    }

    public String getZipCode(){
        return zipCode;
    }

    public String getCountryCode(){
        return countryCode;
    }
}
