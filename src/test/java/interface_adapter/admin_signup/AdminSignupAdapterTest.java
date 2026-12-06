package interface_adapter.admin_signup;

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
import use_case.admin_signup.AdminSignupInputBoundary;
import use_case.admin_signup.AdminSignupInputData;
import use_case.admin_signup.AdminSignupOutputData;

class AdminSignupAdapterTest {

    private AdminSignupViewModel adminSignupViewModel;
    private LoginViewModel loginViewModel;
    private ViewManagerModel viewManagerModel;
    private AdminSignupPresenter presenter;
    private int signupNotifications;
    private int loginNotifications;

    @BeforeEach
    void setUp() {
        adminSignupViewModel = new AdminSignupViewModel();
        adminSignupViewModel.addListener(() -> signupNotifications++);
        loginViewModel = new LoginViewModel();
        loginViewModel.addListener(() -> loginNotifications++);
        viewManagerModel = new ViewManagerModel();
        presenter = new AdminSignupPresenter(viewManagerModel, adminSignupViewModel, loginViewModel);
    }

    // ---------- Controller ----------

    @Test
    void controllerPassesEveryFieldInOrder() throws Exception {
        final RecordingInteractor interactor = new RecordingInteractor();

        new AdminSignupController(interactor).execute("admin", "a1", "admin@example.com", "pw1", "pw2",
                "INVITE");

        final AdminSignupInputData input = interactor.lastInput;
        assertEquals("admin", read(input, "getUsername"));
        assertEquals("a1", read(input, "getId"));
        assertEquals("admin@example.com", read(input, "getEmail"));
        assertEquals("pw1", read(input, "getPassword"));
        assertEquals("pw2", read(input, "getRepeatPassword"));
        assertEquals("INVITE", read(input, "getInviteCode"));
    }

    @Test
    void controllerForwardsSwitchToLogin() {
        final RecordingInteractor interactor = new RecordingInteractor();

        new AdminSignupController(interactor).switchToLoginView();

        assertEquals(1, interactor.switchCalls);
    }

    // ---------- Presenter ----------

    @Test
    void successFillsLoginEmailResetsTheFormAndShowsLoginView() {
        final AdminSignupState typed = adminSignupViewModel.getState();
        typed.setUsername("admin");
        typed.setInviteCode("INVITE");

        presenter.prepareSuccessView(new AdminSignupOutputData("admin@example.com"));

        assertEquals("admin@example.com", loginViewModel.getState().getEmail());
        assertEquals(1, loginNotifications);
        assertNotSame(typed, adminSignupViewModel.getState());
        assertEquals("", adminSignupViewModel.getState().getUsername());
        assertEquals("", adminSignupViewModel.getState().getInviteCode());
        assertEquals(1, signupNotifications);
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    @Test
    void failShowsTheErrorAndKeepsTheForm() {
        adminSignupViewModel.getState().setUsername("admin");

        presenter.prepareFailView("Invite code is wrong.");

        assertEquals("Invite code is wrong.", adminSignupViewModel.getState().getSignupError());
        assertEquals("admin", adminSignupViewModel.getState().getUsername());
        assertEquals(1, signupNotifications);
        assertEquals(0, loginNotifications);
    }

    @Test
    void switchToLoginViewClearsTheFormAndChangesView() {
        adminSignupViewModel.getState().setSignupError("old error");

        presenter.switchToLoginView();

        assertNull(adminSignupViewModel.getState().getSignupError());
        assertEquals(1, signupNotifications);
        assertEquals(LoginViewModel.VIEW_NAME, viewManagerModel.getActiveView());
    }

    // ---------- State and View Model ----------

    @Test
    void newStateHasEmptyFieldsAndNoErrors() {
        final AdminSignupState state = new AdminSignupState();

        assertEquals("", state.getUsername());
        assertEquals("", state.getId());
        assertEquals("", state.getEmail());
        assertEquals("", state.getPassword());
        assertEquals("", state.getRepeatPassword());
        assertEquals("", state.getInviteCode());
        assertNull(state.getSignupError());
        assertNull(state.getIdError());
        assertNull(state.getEmailError());
        assertNull(state.getPasswordError());
        assertNull(state.getRepeatPasswordError());
        assertNull(state.getInviteCodeError());
    }

    @Test
    void stateFieldsRoundTrip() {
        final AdminSignupState state = new AdminSignupState();
        state.setUsername("admin");
        state.setId("a1");
        state.setEmail("admin@example.com");
        state.setPassword("pw1");
        state.setRepeatPassword("pw2");
        state.setInviteCode("INVITE");
        state.setSignupError("signup error");
        state.setIdError("id error");
        state.setEmailError("email error");
        state.setPasswordError("password error");
        state.setRepeatPasswordError("repeat error");
        state.setInviteCodeError("invite error");

        assertEquals("admin", state.getUsername());
        assertEquals("a1", state.getId());
        assertEquals("admin@example.com", state.getEmail());
        assertEquals("pw1", state.getPassword());
        assertEquals("pw2", state.getRepeatPassword());
        assertEquals("INVITE", state.getInviteCode());
        assertEquals("signup error", state.getSignupError());
        assertEquals("id error", state.getIdError());
        assertEquals("email error", state.getEmailError());
        assertEquals("password error", state.getPasswordError());
        assertEquals("repeat error", state.getRepeatPasswordError());
        assertEquals("invite error", state.getInviteCodeError());
    }

    @Test
    void toStringNamesTheFields() {
        final AdminSignupState state = new AdminSignupState();
        state.setUsername("admin");
        state.setInviteCode("INVITE");

        final String text = state.toString();

        assertTrue(text.contains("username='admin'"));
        assertTrue(text.contains("inviteCode='INVITE'"));
    }

    @Test
    void viewModelStateCanBeReplaced() {
        final AdminSignupState state = new AdminSignupState();

        adminSignupViewModel.setState(state);

        assertSame(state, adminSignupViewModel.getState());
    }

    private static Object read(Object target, String getter) throws Exception {
        final Method method = target.getClass().getDeclaredMethod(getter);
        method.setAccessible(true);
        return method.invoke(target);
    }

    private static final class RecordingInteractor implements AdminSignupInputBoundary {
        private AdminSignupInputData lastInput;
        private int switchCalls;

        @Override
        public void execute(AdminSignupInputData adminSignupInputData) {
            lastInput = adminSignupInputData;
        }

        @Override
        public void switchToLoginView() {
            switchCalls++;
        }
    }
}
