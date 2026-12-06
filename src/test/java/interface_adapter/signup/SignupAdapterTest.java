package interface_adapter.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInputData;
import use_case.signup.SignupOutputData;

class SignupAdapterTest {

    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private SignupPresenter presenter;
    private int signupNotifications;
    private int loginNotifications;

    @BeforeEach
    void setUp() {
        signupViewModel = new SignupViewModel();
        signupViewModel.addListener(() -> signupNotifications++);
        loginViewModel = new LoginViewModel();
        loginViewModel.addListener(() -> loginNotifications++);
        viewManagerModel = new ViewManagerModel();
        presenter = new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
    }

    // ---------- Controller ----------

    @Test
    void controllerPassesEveryFieldInOrder() throws Exception {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SignupController(interactor).execute("alice", "u1", "alice@example.com", "pw1", "pw2");

        final SignupInputData input = interactor.lastInput;
        assertEquals("alice", read(input, "getUsername"));
        assertEquals("u1", read(input, "getId"));
        assertEquals("alice@example.com", read(input, "getEmail"));
        assertEquals("pw1", read(input, "getPassword"));
        assertEquals("pw2", input.getRepeatPassword());
    }

    @Test
    void controllerForwardsSwitchToLogin() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new SignupController(interactor).switchToLoginView();

        assertEquals(1, interactor.switchCalls);
    }

    // ---------- Presenter ----------

    @Test
    void successFillsLoginEmailAndShowsLoginView() {
        presenter.prepareSuccessView(new SignupOutputData("alice@example.com"));

        assertEquals("alice@example.com", loginViewModel.getState().getEmail());
        assertEquals(1, loginNotifications);
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
        assertEquals(0, signupNotifications);
    }

    @Test
    void failShowsTheErrorOnTheSignupView() {
        presenter.prepareFailView("Email already exists.");

        assertEquals("Email already exists.", signupViewModel.getState().getSignupError());
        assertEquals(1, signupNotifications);
        assertEquals(0, loginNotifications);
    }

    @Test
    void switchToLoginViewChangesTheActiveView() {
        presenter.switchToLoginView();

        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    // ---------- State and View Model ----------

    @Test
    void newStateHasEmptyFieldsAndNoErrors() {
        final SignupState state = new SignupState();

        assertEquals("", state.getUsername());
        assertEquals("", state.getId());
        assertEquals("", state.getEmail());
        assertEquals("", state.getPassword());
        assertEquals("", state.getRepeatPassword());
        assertNull(state.getSignupError());
        assertNull(state.getIdError());
        assertNull(state.getEmailError());
        assertNull(state.getPasswordError());
        assertNull(state.getRepeatPasswordError());
    }

    @Test
    void stateFieldsRoundTrip() {
        final SignupState state = new SignupState();
        state.setUsername("alice");
        state.setId("u1");
        state.setEmail("alice@example.com");
        state.setPassword("pw1");
        state.setRepeatPassword("pw2");
        state.setSignupError("signup error");
        state.setIdError("id error");
        state.setEmailError("email error");
        state.setPasswordError("password error");
        state.setRepeatPasswordError("repeat error");

        assertEquals("alice", state.getUsername());
        assertEquals("u1", state.getId());
        assertEquals("alice@example.com", state.getEmail());
        assertEquals("pw1", state.getPassword());
        assertEquals("pw2", state.getRepeatPassword());
        assertEquals("signup error", state.getSignupError());
        assertEquals("id error", state.getIdError());
        assertEquals("email error", state.getEmailError());
        assertEquals("password error", state.getPasswordError());
        assertEquals("repeat error", state.getRepeatPasswordError());
    }

    @Test
    void toStringNamesTheFields() {
        final SignupState state = new SignupState();
        state.setUsername("alice");
        state.setEmail("alice@example.com");

        final String text = state.toString();

        assertTrue(text.startsWith("SignupState{"));
        assertTrue(text.contains("username='alice'"));
        assertTrue(text.contains("alice@example.com"));
    }

    @Test
    void viewModelStateCanBeReplaced() {
        final SignupState state = new SignupState();
        assertNotSame(state, signupViewModel.getState());

        signupViewModel.setState(state);

        assertSame(state, signupViewModel.getState());
    }

    private static Object read(Object target, String getter) throws Exception {
        final Method method = target.getClass().getDeclaredMethod(getter);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static final class RecordingInteractor implements SignupInputBoundary {
        private SignupInputData lastInput;
        private int switchCalls;

        @Override
        public void execute(SignupInputData signupInputData) {
            lastInput = signupInputData;
        }

        @Override
        public void switchToLoginView() {
            switchCalls++;
        }
    }
}
