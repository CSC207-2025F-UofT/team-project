package use_case.publish_project;

import entity.Project;
import entity.User;
import org.junit.jupiter.api.Test;
import use_case.authentication.UserSession;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class PublishProjectInteractorTest {

    @Test
    void successPublishNewProject() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProject", "test for publishing use case");

        Project project = new Project("myProject", "1351");
        UserSession userSession = getUserSession();

        // DAOs
        boolean[] written = { false };
        boolean[] saved = { false };
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                if (projectId.equals("1351")) {
                    return project;
                }
                return null;
            }

            @Override
            public void writeProject(Project p) {
                written[0] = true;
            }

            @Override
            public void markSaved(String projectId) {
                saved[0] = true;
                assertEquals("1351", projectId);
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project p, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
                assertEquals("1351", projectId);
                assertEquals("myProject", name);
                assertEquals("test for publishing use case", description);
                assertEquals("1109", userId);
                assertEquals("Demo", displayName);
            }

            @Override
            public void modifyInCommunity(Project p, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] successCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                successCalled[0] = true;
                assertEquals("myProject", outputData.getName());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected: " + error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(successCalled[0]);
        assertTrue(project.getIsPublished());
        assertTrue(added[0]);
        assertFalse(modified[0]);
        assertTrue(written[0]);
        assertTrue(saved[0]);
    }

    @Test
    void successRepublishExistingProject() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProjectUpdated", "updated description for republishing");

        Project project = new Project("myProject", "1351");
        project.updateIsPublished(); // mark as already published
        UserSession userSession = getUserSession();

        // DAOs
        boolean[] written = { false };
        boolean[] saved = { false };
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                if (projectId.equals("1351")) {
                    return project;
                }
                return null;
            }

            @Override
            public void writeProject(Project p) {
                written[0] = true;
            }

            @Override
            public void markSaved(String projectId) {
                saved[0] = true;
                assertEquals("1351", projectId);
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project p, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project p, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
                assertEquals("1351", projectId);
                assertEquals("myProjectUpdated", name);
                assertEquals("updated description for republishing", description);
                assertEquals("1109", userId);
                assertEquals("Demo", displayName);
            }
        };

        // presenter
        boolean[] successCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                successCalled[0] = true;
                assertEquals("myProjectUpdated", outputData.getName());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected: " + error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(successCalled[0]);
        assertTrue(project.getIsPublished());
        assertFalse(added[0]);
        assertTrue(modified[0]);
        assertTrue(written[0]);
        assertTrue(saved[0]);
    }

    @Test
    void failureLocalSaveIOExceptionTest() {
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProject", "test for publishing use case");
        Project project = new Project("myProject", "1351");
        UserSession userSession = getUserSession();

        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                if (projectId.equals("1351")) {
                    return project;
                }
                return null;
            }

            @Override
            public void writeProject(Project p) throws IOException {
                throw new IOException("Disk full");
            }

            @Override
            public void markSaved(String projectId) {
                fail("markSaved should not be called if writeProject fails.");
            }
        };

        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project p, String projectId, String name, String description,
                                       String userId, String displayName) {
            }

            @Override
            public void modifyInCommunity(Project p, String projectId, String name, String description,
                                          String userId, String displayName) {
            }
        };

        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("Published to community, but failed to save locally: Disk full", error);
            }
        };

        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
    }

    @Test
    void failureNotLoggedInTest() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProject", "test for publishing use case");

        // logged-out user session
        UserSession userSession = new UserSession() {
            @Override
            public User getCurrentUser() {
                return null;
            }

            @Override
            public void setCurrentUser(User user) {
            }

            @Override
            public void clear() {
            }
        };

        // DAOs
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                return null;
            }

            @Override
            public void writeProject(Project project) throws IOException {
            }

            @Override
            public void markSaved(String projectId) {
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project project, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project project, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("Not logged in.", error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
        assertFalse(added[0]);
        assertFalse(modified[0]);
    }

    @Test
    void failureEmptyNameTest() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "   ", "test for publishing use case");

        UserSession userSession = getUserSession();

        // DAOs
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                return null;
            }

            @Override
            public void writeProject(Project project) throws IOException {
            }

            @Override
            public void markSaved(String projectId) {
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project project, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project project, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("Name cannot be empty.", error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
        assertFalse(added[0]);
        assertFalse(modified[0]);
    }

    @Test
    void failureEmptyDescriptionTest() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProject", "   ");

        UserSession userSession = getUserSession();

        // DAOs
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                return null;
            }

            @Override
            public void writeProject(Project project) throws IOException {
            }

            @Override
            public void markSaved(String projectId) {
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project project, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project project, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("Description cannot be empty.", error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
        assertFalse(added[0]);
        assertFalse(modified[0]);
    }

    @Test
    void failureProjectNotFoundTest() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "1351", "myProject", "test for publishing use case");

        UserSession userSession = getUserSession();

        // DAOs (localDAO returns null to simulate project not found)
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                return null;
            }

            @Override
            public void writeProject(Project project) throws IOException {
            }

            @Override
            public void markSaved(String projectId) {
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project project, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project project, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("No projects has been found.", error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
        assertFalse(added[0]);
        assertFalse(modified[0]);
    }

    @Test
    void failureMissingProjectIdTest() {
        // input data
        PublishProjectInputData inputData = new PublishProjectInputData(
                "   ", "myProject", "test for publishing use case");

        UserSession userSession = getUserSession();

        // DAOs
        LocalDataAccessInterface localDAO = new LocalDataAccessInterface() {
            @Override
            public Project findProject(String projectId) {
                return null;
            }

            @Override
            public void writeProject(Project project) throws IOException {
            }

            @Override
            public void markSaved(String projectId) {
            }
        };

        boolean[] added = { false };
        boolean[] modified = { false };
        PublishProjectDataAccessInterface communityDAO = new PublishProjectDataAccessInterface() {
            @Override
            public void addToCommunity(Project project, String projectId, String name, String description,
                                       String userId, String displayName) {
                added[0] = true;
            }

            @Override
            public void modifyInCommunity(Project project, String projectId, String name, String description,
                                          String userId, String displayName) {
                modified[0] = true;
            }
        };

        // presenter
        boolean[] failCalled = { false };
        PublishProjectOutputBoundary presenter = new PublishProjectOutputBoundary() {
            @Override
            public void prepareSuccessView(PublishProjectOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                failCalled[0] = true;
                assertEquals("No project exists.", error);
            }
        };

        // execute
        PublishProjectInteractor interactor = new PublishProjectInteractor(
                localDAO, communityDAO, presenter, userSession);
        interactor.execute(inputData);

        assertTrue(failCalled[0]);
        assertFalse(added[0]);
        assertFalse(modified[0]);
    }

    private static UserSession getUserSession() {
        User user = new User("1109", "Demo", "demo@example.com", "DemoPassword123");

        return new UserSession() {
            private User currentUser = user;

            @Override
            public User getCurrentUser() {
                return currentUser;
            }

            @Override
            public void setCurrentUser(User user1) {
                this.currentUser = user1;
            }

            @Override
            public void clear() {
                this.currentUser = null;
            }
        };
    }
}