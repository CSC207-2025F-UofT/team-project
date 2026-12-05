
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
import use_case.submit_application.SubmitApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationInputData;
import use_case.submit_application.SubmitApplicationOutputData;
import use_case.track_application.ApplicationSummary;
import use_case.track_application.TrackApplicationDataAccessInterface;

public class ApiApplicationDataAccessObject
        implements SubmitApplicationDataAccessInterface,
        TrackApplicationDataAccessInterface,
        CancelApplicationDataAccessInterface {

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
            String path = APPLICATIONS_PATH
                    + "?adopterUsername="
                    + URLEncoder.encode(
                    username, StandardCharsets.UTF_8);

            String response = apiClient.get(path);

            JsonArray results = JsonParser.parseString(response)
                    .getAsJsonArray();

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
}
