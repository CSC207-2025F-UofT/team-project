package use_case.login;
import entity.StudentTaskUser;

public interface LoginDataAccessInterface {
    boolean existsByUsername(String username);
    StudentTaskUser getByUsername(String username);
}
