
package use_case.login;

public interface LoginPasswordVerifier {
    boolean verify(String password, String passwordHash);
}