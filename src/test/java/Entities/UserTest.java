package Entities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

public class UserTest {
    @Test
    public void factoryRequiresUsernameAndPasswordAndStoresProvidedValues() {
        try {
            User.UserFactory(null, "password", null);
            fail("Expected a null username to be rejected.");
        } catch (IllegalArgumentException expected) {
            assertEquals("Username is required.", expected.getMessage());
        }
        try {
            User.UserFactory("alice", null, null);
            fail("Expected a null password to be rejected.");
        } catch (IllegalArgumentException expected) {
            assertEquals("Password is required.", expected.getMessage());
        }

        UserProfile profile = UserProfile.UserProfileFactory(
                "alice", "Alice", "A", 30, "Other", "Engineer", "", "", "", "spotify-alice");
        User user = User.UserFactory("alice", "password", profile);
        assertEquals("alice", user.getUsername());
        assertEquals("password", user.getPassword());
        assertSame(profile, user.getUserProfile());
        assertEquals("spotify-alice", user.getUserProfile().getSpotifyUserId());
        assertNull(user.getOrganization());
    }

    @Test
    public void organizationAndDepartmentMethodsDelegateToOrganization() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        Department department = new Department("Engineering", organization);
        organization.addMember(user);
        organization.addDepartment(department);
        user.setOrganization(organization);

        assertSame(organization, user.getOrganization());
        assertTrue(user.getDepartments().isEmpty());
        assertTrue(user.addDepartment(department));
        assertSame(department, user.getDepartments().get("Engineering"));
        assertTrue(user.removeDepartment(department));
        assertTrue(user.getDepartments().isEmpty());
        assertFalse(user.addDepartment(new Department("Unregistered", organization)));
    }

    @Test
    public void coworkersCanBeQueriedAcrossOrganizationOrOnlySharedDepartments() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "password", null);
        User bob = User.UserFactory("bob", "password", null);
        User carol = User.UserFactory("carol", "password", null);
        User dave = User.UserFactory("dave", "password", null);
        Department engineering = new Department("Engineering", organization);
        Department sales = new Department("Sales", organization);
        for (User user : new User[] {alice, bob, carol, dave}) {
            organization.addMember(user);
            user.setOrganization(organization);
        }
        organization.addDepartment(engineering);
        organization.addDepartment(sales);
        organization.assignDepartment(alice, engineering);
        organization.assignDepartment(bob, engineering);
        organization.assignDepartment(carol, sales);

        assertEquals(3, alice.getCoworkers().size());
        assertSame(bob, alice.getCoworkers(true).get("bob"));
        assertEquals(1, alice.getCoworkers(true).size());
        assertFalse(alice.getCoworkers(true).containsKey("alice"));
        assertTrue(organization.getMembers().containsKey("alice"));
    }

    @Test
    public void userWithoutDepartmentsHasNoDepartmentCoworkers() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "password", null);
        User bob = User.UserFactory("bob", "password", null);
        organization.addMember(alice);
        organization.addMember(bob);
        alice.setOrganization(organization);

        assertTrue(alice.getCoworkers(true).isEmpty());
        assertEquals(1, alice.getCoworkers(false).size());
    }
}
