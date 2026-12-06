package use_case.signup;

import entity.Cuber;

public interface SignupUserDataAccessInterface {
    boolean existsByName(String username);
    void save(Cuber cuber);
}