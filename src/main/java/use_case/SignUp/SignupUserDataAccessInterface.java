package use_case.SignUp;
import entities.User;

public interface SignupUserDataAccessInterface {
    boolean existByName(String username);
    void save(User user);
}
