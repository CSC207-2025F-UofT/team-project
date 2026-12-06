package interface_adapter.view_applications;

import use_case.view_applications.AdminApplicationDetails;
import java.util.Collections;
import java.util.List;

/**
 * Stores the application list and any error message
 * displayed in the admin portal.
 */
public class ViewApplicationsState {
    private List<AdminApplicationDetails> applications =
            Collections.emptyList();

    private String error;

    public List<AdminApplicationDetails> getApplications() {
        return applications;
    }

    public void setApplications(List<AdminApplicationDetails> applications) {
        this.applications = applications;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
