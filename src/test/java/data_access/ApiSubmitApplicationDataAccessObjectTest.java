package data_access;

import entity.ApplicationStatus;
import frameworks.data_access.ApiClient;
import frameworks.data_access.ApiSubmitApplicationDataAccessObject;
import org.junit.jupiter.api.Test;

import use_case.submit_application.SubmitApplicationInputData;
import use_case.submit_application.SubmitApplicationOutputData;

import static org.junit.jupiter.api.Assertions.*;

class ApiSubmitApplicationDataAccessObjectTest {

    @Test
    void testRealAWSSubmission() {

        ApiClient apiClient = new ApiClient(
                "https://b4x2yy34u3.execute-api.us-east-2.amazonaws.com/dev"
        );

        ApiSubmitApplicationDataAccessObject dao =
                new ApiSubmitApplicationDataAccessObject(apiClient);

        SubmitApplicationInputData inputData =
                new SubmitApplicationInputData(
                        "test_adopter",
                        "TEST-PET-001",
                        "Test",
                        "Adopter",
                        "123 Test Street, Toronto",
                        "adopter@example.com",
                        "4165550100",
                        "Testing submission from Java."
                );

        SubmitApplicationOutputData result =
                dao.submit(inputData);

        assertNotNull(result);

        assertNotNull(result.getApplicationID());

        assertTrue(
                result.getApplicationID().startsWith("APP-")
        );

        assertEquals(
                "TEST-PET-001",
                result.getPetID()
        );

        assertEquals(
                ApplicationStatus.PENDING,
                result.getStatus()
        );

        System.out.println("Application successfully submitted!");

        System.out.println(
                "Application ID: " + result.getApplicationID()
        );

        System.out.println(
                "Status: " + result.getStatus()
        );
    }
}
