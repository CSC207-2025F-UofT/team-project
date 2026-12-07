
package frameworks.data_access;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.ApplicationStatus;
import use_case.cancel_application.CancelApplicationDataAccessInterface;
import use_case.review_application.ReviewApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationInputData;
import use_case.submit_application.SubmitApplicationOutputData;
import use_case.track_application.ApplicationSummary;
import use_case.track_application.TrackApplicationDataAccessInterface;
import use_case.view_applications.ViewApplicationsDataAccessInterface;
import use_case.view_applications.AdminApplicationDetails;

public class ApiApplicationDataAccessObject
        implements SubmitApplicationDataAccessInterface,
        TrackApplicationDataAccessInterface,
        CancelApplicationDataAccessInterface,
        ViewApplicationsDataAccessInterface,
        ReviewApplicationDataAccessInterface {

    private static final String APPLICATIONS_PATH = "/applications";

    private final ApiClient apiClient;

    public ApiApplicationDataAccessObject(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public SubmitApplicationOutputData submit(
            SubmitApplicationInputData inputData) {

        JsonObject body = new JsonObject();

        body.addProperty(
                "adopterUsername",
                inputData.getAdopterUsername());

        body.addProperty("petId", inputData.getPetID());
        body.addProperty("firstName", inputData.getFirstName());
        body.addProperty("lastName", inputData.getLastName());
        body.addProperty("address", inputData.getAddress());
        body.addProperty("email", inputData.getEmail());
        body.addProperty("phone", inputData.getPhone());
        body.addProperty("reason", inputData.getReason());

        try {
            String response = apiClient.post(
                    APPLICATIONS_PATH,
                    body.toString());

            JsonObject result =
                    JsonParser.parseString(response).getAsJsonObject();

            String applicationID =
                    result.get("applicationId").getAsString();

            String submittedAt =
                    result.get("submittedAt").getAsString();

            ApplicationStatus status =
                    ApplicationStatus.valueOf(
                            result.get("status").getAsString());

            LocalDate date = Instant.parse(submittedAt)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate();

            return new SubmitApplicationOutputData(
                    applicationID,
                    inputData.getPetID(),
                    date,
                    status);

        } catch (ApiException e) {
            throw new IllegalStateException(
                    "Application submission failed: " + e.getMessage(), e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not connect to the application server.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Application submission was interrupted.", e);
        }
    }

    @Override
    public List<ApplicationSummary> getApplicationsByAdopter(
            String username) {

        try {
            String path = "/adopters/"
                    + URLEncoder.encode(username, StandardCharsets.UTF_8)
                    .replace("+", "%20")
                    + "/applications";

            String response = apiClient.get(path);

            JsonObject responseObject = JsonParser.parseString(response)
                    .getAsJsonObject();

            JsonArray results = responseObject.getAsJsonArray("applications");

            List<ApplicationSummary> applications =
                    new ArrayList<>();

            for (JsonElement element : results) {

                JsonObject result = element.getAsJsonObject();

                String applicationID =
                        result.get("applicationId").getAsString();

                String petID =
                        result.get("petId").getAsString();

                String submittedAt =
                        result.get("submittedAt").getAsString();

                ApplicationStatus status =
                        ApplicationStatus.valueOf(
                                result.get("status").getAsString());

                LocalDate date = Instant.parse(submittedAt)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate();

                applications.add(
                        new ApplicationSummary(
                                applicationID,
                                petID,
                                date,
                                status
                        )
                );
            }

            return applications;

        } catch (ApiException e) {
            throw new IllegalStateException(
                    "Unable to retrieve applications.", e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not connect to the application server.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Application retrieval was interrupted.", e);
        }
    }

    @Override
    public void delete(
            String applicationID,
            String adopterUsername) {

        try {
            String path = APPLICATIONS_PATH + "/"
                    + URLEncoder.encode(
                            applicationID, StandardCharsets.UTF_8)
                    .replace("+", "%20");

            apiClient.delete(
                    path,
                    "X-Adopter-Username", // verify with lambda code
                    adopterUsername
            );

        } catch (ApiException e) {
            throw new IllegalStateException(
                    "Unable to cancel application.", e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not connect to the application server.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Application cancellation was interrupted.", e);
        }
    }

    /**
     * Retrieves all adoption applications for admin review.
     */
    @Override
    public List<AdminApplicationDetails> getAllApplications() {
        try {
            String response = apiClient.getAsAdmin(APPLICATIONS_PATH);
            JsonArray results = JsonParser.parseString(response)
                    .getAsJsonArray();

            List<AdminApplicationDetails> applications = new ArrayList<>();

            for (JsonElement element : results) {
                JsonObject result = element.getAsJsonObject();

                applications.add(new AdminApplicationDetails(
                        result.get("applicationId").getAsString(),
                        result.get("petId").getAsString(),
                        result.get("adopterUsername").getAsString(),
                        result.get("firstName").getAsString(),
                        result.get("lastName").getAsString(),
                        result.get("address").getAsString(),
                        result.get("email").getAsString(),
                        result.get("phone").getAsString(),
                        result.get("reason").getAsString(),
                        Instant.parse(result.get("submittedAt").getAsString())
                                .atZone(ZoneOffset.UTC).toLocalDate(),
                        ApplicationStatus.valueOf(
                                result.get("status").getAsString())
                ));
            }

            return applications;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to retrieve applications.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Application retrieval was interrupted.", e);
        }
    }

    /**
     * Updates the status of a pending adoption application.
     */
    @Override
    public boolean updatePendingStatus(
            String applicationID, ApplicationStatus decision) {

        JsonObject body = new JsonObject();
        body.addProperty("status", decision.name());

        try {
            String path = APPLICATIONS_PATH + "/"
                    + URLEncoder.encode(
                            applicationID, StandardCharsets.UTF_8)
                    .replace("+", "%20")
                    + "/status";

            apiClient.patchAsAdmin(path, body.toString());
            return true;

        } catch (ApiException e) {
            // The application does not exist or is no longer pending.
            if (e.getStatusCode() == 404 || e.getStatusCode() == 409) {
                return false;
            }

            throw new IllegalStateException(
                    "Unable to review application.", e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Could not connect to the application server.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Application review was interrupted.", e);
        }
    }
}
