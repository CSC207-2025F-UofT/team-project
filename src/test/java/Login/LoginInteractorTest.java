package Login;
import use_case.Login.*;

import entities.User;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LoginInteractorTest {

    /**
     * 专用的内存假 DAO，直接实现 LoginUserDataAccessInterface，
     * 避免依赖外部文件或网络，保证测试零报错且 100% 可控。
     */
    private static class InMemoryLoginUserDataAccessObject implements LoginUserDataAccessInterface {
        private final Map<String, User> users = new HashMap<>();
        private String currentUsername;

        public void save(User user) {
            users.put(user.getName(), user);
        }

        public String getCurrentUsername() {
            return currentUsername;
        }

        @Override
        public boolean existByName(String username) {
            return users.containsKey(username);
        }

        @Override
        public boolean checkPassword(String username, String password) {
            User user = users.get(username);
            return user != null && user.getPassword().equals(password);
        }

        @Override
        public User get(String username) {
            return users.get(username);
        }

        @Override
        public void setCurrentUsername(String username) {
            this.currentUsername = username;
        }
    }

    @Test
    void successTest() {
        LoginInputData inputData = new LoginInputData("Paul", "password");
        InMemoryLoginUserDataAccessObject userRepository = new InMemoryLoginUserDataAccessObject();

        // 预先存入合法用户
        User user = new User("Paul", "password");
        userRepository.save(user);

        LoginOutputBoundary successPresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                assertEquals("Paul", outputData.getUsername());
                assertEquals("Paul", userRepository.getCurrentUsername());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        LoginInputBoundary interactor = new LoginInteractor(userRepository, successPresenter);
        interactor.execute(inputData);
    }

    @Test
    void failurePasswordMismatchTest() {
        LoginInputData inputData = new LoginInputData("Paul", "wrong");
        InMemoryLoginUserDataAccessObject userRepository = new InMemoryLoginUserDataAccessObject();

        User user = new User("Paul", "password");
        userRepository.save(user);

        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("Incorrect password. Try again!", error);
                assertNull(userRepository.getCurrentUsername());
            }
        };

        LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
        interactor.execute(inputData);
    }

    @Test
    void failureUserDoesNotExistTest() {
        LoginInputData inputData = new LoginInputData("Paul", "password");
        InMemoryLoginUserDataAccessObject userRepository = new InMemoryLoginUserDataAccessObject();

        // 不存入任何用户，直接测试用户不存在分支
        LoginOutputBoundary failurePresenter = new LoginOutputBoundary() {
            @Override
            public void prepareSuccessView(LoginOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("PaulAccount doesn't exist", error);
                assertNull(userRepository.getCurrentUsername());
            }
        };

        LoginInputBoundary interactor = new LoginInteractor(userRepository, failurePresenter);
        interactor.execute(inputData);
    }
}