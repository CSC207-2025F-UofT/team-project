package adapters.signup;

/**
 * ViewModel for the Signup use case.
 *
 * <p>Pure state container. Written by {@code SignupPresenter}, read by {@code SignupView}.
 * Contains no business logic, no I/O, and no framework imports.
 *
 * <p>Named package {@code adapters} because the ViewModel is a data structure
 * belonging to the Interface Adapters layer.
 */
public class SignupViewModel {

    /**
     * Explicit state machine for the signup screen.
     * Using an enum prevents invalid combinations (e.g. "success" + "error message").
     */
    public enum State {
        IDLE,       // Initial state; form is blank, no submission yet
        LOADING,    // Request in flight; disable the button, show spinner
        SUCCESS,    // Account created; navigate or show confirmation
        ERROR       // Submission failed; show error, re-enable form
    }

    // ---- Core state ----
    private State state = State.IDLE;
    private boolean signingUp = false;

    // ---- Form input (bound two-way with the view's fields) ----
    private String username = "";
    private String password = "";

    // ---- Feedback ----
    private String statusMessage = "";
    private String errorMessage = "";
    private String successMessage = "";

    // ---- Validation flags (set by presenter from use-case feedback) ----
    private boolean usernameError = false;
    private boolean passwordError = false;

    // ---- Navigation / follow-up hints ----
    // Set true on success so the view knows it can route to the dashboard.
    private boolean navigateToDashboard = false;
    // Set true when the account already exists, so the view can show a "log in" link.
    private boolean showLoginLink = false;

    // ---------------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------------

    public SignupViewModel() {
        // Default IDLE state
    }

    // ---------------------------------------------------------------------
    // State
    // ---------------------------------------------------------------------

    public State getState() {
        return state;
    }

    public void setState(State state) {
        if (state == null) {
            throw new IllegalArgumentException("State cannot be null");
        }
        this.state = state;
    }

    public boolean isSigningUp() {
        return signingUp;
    }

    public void setSigningUp(boolean signingUp) {
        this.signingUp = signingUp;
    }

    // ---------------------------------------------------------------------
    // Form input
    // ---------------------------------------------------------------------

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username == null ? "" : username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password == null ? "" : password;
    }

    // ---------------------------------------------------------------------
    // Feedback
    // ---------------------------------------------------------------------

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage == null ? "" : statusMessage;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage == null ? "" : errorMessage;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage == null ? "" : successMessage;
    }

    // ---------------------------------------------------------------------
    // Validation flags
    // ---------------------------------------------------------------------

    public boolean hasUsernameError() {
        return usernameError;
    }

    public void setUsernameError(boolean usernameError) {
        this.usernameError = usernameError;
    }

    public boolean hasPasswordError() {
        return passwordError;
    }

    public void setPasswordError(boolean passwordError) {
        this.passwordError = passwordError;
    }

    // ---------------------------------------------------------------------
    // Navigation hints
    // ---------------------------------------------------------------------

    public boolean shouldNavigateToDashboard() {
        return navigateToDashboard;
    }

    public void setNavigateToDashboard(boolean navigateToDashboard) {
        this.navigateToDashboard = navigateToDashboard;
    }

    public boolean shouldShowLoginLink() {
        return showLoginLink;
    }

    public void setShowLoginLink(boolean showLoginLink) {
        this.showLoginLink = showLoginLink;
    }

    // ---------------------------------------------------------------------
    // Convenience helpers (still pure state manipulation, no logic)
    // ---------------------------------------------------------------------

    /** Resets all transient state back to IDLE (e.g. when the user opens the screen fresh). */
    public void reset() {
        this.state = State.IDLE;
        this.signingUp = false;
        this.username = "";
        this.password = "";
        this.statusMessage = "";
        this.errorMessage = "";
        this.successMessage = "";
        this.usernameError = false;
        this.passwordError = false;
        this.navigateToDashboard = false;
        this.showLoginLink = false;
    }

    /** True when the form is currently able to submit (not mid-flight, not already succeeded). */
    public boolean isFormEnabled() {
        return state == State.IDLE || state == State.ERROR;
    }
}