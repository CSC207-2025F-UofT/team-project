package use_case.login;

public class LoginOutputData {
    private final String userId;
    private final String username;
    private final String name;
    private final String zipCode;
    private final String countrCode;

    public LoginOutputData(String userId, String username,String name, String zipCode, String countrCode){
        this.userId = userId;
        this.username = username;
        this.name = name;
        this.zipCode = zipCode;
        this.countrCode = countrCode;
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

    public String getCountrCode(){
        return countrCode;
    }

}
