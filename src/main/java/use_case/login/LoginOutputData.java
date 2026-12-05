package use_case.login;

public class LoginOutputData {
    private final String userId;
    private final String username;
    private final String name;
    private final String zipCode;
    private final String countryCode;

    public LoginOutputData(String userId, String username,String name, String zipCode, String countryCode){
        this.userId = userId;
        this.username = username;
        this.name = name;
        this.zipCode = zipCode;
        this.countryCode = countryCode;
    }

    public String getUserId(){
        return userId;
    }

    public String getUsername(){
        return username;
    }

    public String getName(){
        return name;
    }

    public String getZipCode(){
        return zipCode;
    }

    public String getCountryCode(){
        return countryCode;
    }

}
