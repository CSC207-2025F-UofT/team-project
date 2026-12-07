package use_case.admin_login;

/**
 * What the admin login use case needs from storage.
 */
public interface AdminLoginDataAccessInterface {
    boolean authenticate(String token);
}
