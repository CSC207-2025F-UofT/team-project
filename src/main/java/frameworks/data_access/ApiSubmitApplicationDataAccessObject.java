
package frameworks.data_access;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import entity.ApplicationStatus;
import use_case.submit_application.SubmitApplicationDataAccessInterface;
import use_case.submit_application.SubmitApplicationInputData;
import use_case.submit_application.SubmitApplicationOutputData;

public class ApiSubmitApplicationDataAccessObject
        implements SubmitApplicationDataAccessInterface {

    private static final String APPLICATIONS_PATH = "/applications";

    private final ApiClient apiClient;

    public ApiSubmitApplicationDataAccessObject(ApiClient apiClient) {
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
}
