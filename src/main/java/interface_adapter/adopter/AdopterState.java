package interface_adapter.adopter;

import use_case.track_application.ApplicationSummary;

import java.util.ArrayList;
import java.util.List;

public class AdopterState {
    private String username = "";
    private List<ApplicationSummary> applications = new ArrayList<>();
    private String error = "";
    private String message = "";

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<ApplicationSummary> getApplications() {
        return applications;
    }

    public void setApplications(List<ApplicationSummary> applications) {
        this.applications = new ArrayList<>(applications);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
