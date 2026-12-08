package UseCases.Core;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import Entities.Organization;
import Entities.User;
import java.util.HashMap;
import org.junit.After;
import org.junit.Test;

public class UseCaseManagerTest {
    private final UseCaseManager manager = UseCaseManager.getInstance();

    @After
    public void clearSingletonState() {
        manager.setCurrentUser(null);
        manager.setCurrentOrg(null);
        manager.setUserContainers(null);
    }

    @Test
    public void singletonTracksCurrentUserOrganizationAndContainers() {
        assertSame(manager, UseCaseManager.getInstance());

        User user = User.UserFactory("alice", "password", null);
        Organization organization = Organization.OrganizationFactory("Acme", null);
        UserContainer container = new UserContainer(
                user, new UserQuestionnaireData("alice"), new UserMatchingData("alice"), null);
        HashMap<String, UserContainer> containers = new HashMap<>();
        containers.put("alice", container);

        manager.setCurrentUser(user);
        manager.setCurrentOrg(organization);
        manager.setUserContainers(containers);

        assertSame(user, manager.getCurrentUser());
        assertSame(organization, manager.getCurrentOrg());
        assertSame(containers, manager.getUserContainers());
        assertSame(container, manager.getUserContainer("alice"));
        assertSame(container, manager.getUserContainer());
        assertNull(manager.getUserContainer("missing"));
    }
}
