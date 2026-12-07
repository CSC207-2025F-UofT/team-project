package Entities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.HashMap;
import org.junit.Test;

public class OrganizationTest {
    @Test
    public void factoryValidatesNameAndExposesMutableOrganizationDetails() {
        try {
            Organization.OrganizationFactory(null, null);
            fail("Expected a null organization name to be rejected.");
        } catch (IllegalArgumentException expected) {
            assertEquals("Organization name is required.", expected.getMessage());
        }

        Organization organization = Organization.OrganizationFactory("Acme", "logo.png");
        assertEquals("Acme", organization.getName());
        assertEquals("logo.png", organization.getLogoURL());
        assertTrue(organization.getDepartments().isEmpty());
        assertTrue(organization.getMembers().isEmpty());

        organization.setName("New Acme");
        organization.setLogoURL(null);
        assertEquals("New Acme", organization.getName());
        assertNull(organization.getLogoURL());
    }

    @Test
    public void addsAndRemovesMembersAndDepartmentsByIdentity() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        User sameUsername = User.UserFactory("alice", "different", null);
        Department department = new Department("Engineering", organization);
        Department sameName = new Department("Engineering", organization);

        assertTrue(organization.addMember(user));
        assertFalse(organization.addMember(sameUsername));
        assertTrue(organization.addDepartment(department));
        assertFalse(organization.addDepartment(sameName));
        assertFalse(organization.removeMember(sameUsername));
        assertFalse(organization.removeDepartment(sameName));
        assertSame(user, organization.getMembers().get("alice"));
        assertSame(department, organization.getDepartments().get("Engineering"));

        assertTrue(organization.removeMember(user));
        assertTrue(organization.removeDepartment(department));
        assertTrue(organization.getMembers().isEmpty());
        assertTrue(organization.getDepartments().isEmpty());
    }

    @Test
    public void assignsAndUnassignsDepartmentsAndRejectsUnregisteredObjects() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        User outsider = User.UserFactory("outsider", "password", null);
        Department department = new Department("Engineering", organization);
        Department outsiderDepartment = new Department("Sales", organization);
        organization.addMember(user);
        organization.addDepartment(department);

        assertFalse(organization.assignDepartment(outsider, department));
        assertFalse(organization.assignDepartment(user, outsiderDepartment));
        assertFalse(organization.unassignDepartment(outsider, department));
        assertFalse(organization.unassignDepartment(user, outsiderDepartment));
        assertTrue(organization.getDepartments(outsider).isEmpty());
        assertTrue(organization.getMembers(outsiderDepartment).isEmpty());

        assertTrue(organization.assignDepartment(user, department));
        assertTrue(organization.assignDepartment(user, department));
        assertSame(department, organization.getDepartments(user).get("Engineering"));
        assertSame(user, organization.getMembers(department).get("alice"));
        assertTrue(organization.unassignDepartment(user, department));
        assertTrue(organization.getDepartments(user).isEmpty());
        assertTrue(organization.getMembers(department).isEmpty());
        assertTrue(organization.unassignDepartment(user, department));
    }

    @Test
    public void bulkAssignAndUnassignProcessEveryMemberDepartmentPair() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "password", null);
        User bob = User.UserFactory("bob", "password", null);
        User outsider = User.UserFactory("outsider", "password", null);
        Department engineering = new Department("Engineering", organization);
        Department sales = new Department("Sales", organization);
        Department outsiderDepartment = new Department("Outsider", organization);
        organization.addMember(alice);
        organization.addMember(bob);
        organization.addDepartment(engineering);
        organization.addDepartment(sales);

        assertTrue(organization.assignDepartment(new User[0], new Department[] {engineering}));
        assertTrue(organization.assignDepartment(new User[] {alice, bob},
                new Department[] {engineering, sales}));
        assertEquals(2, organization.getDepartments(alice).size());
        assertEquals(2, organization.getMembers(engineering).size());
        assertFalse(organization.assignDepartment(new User[] {alice, outsider},
                new Department[] {engineering, outsiderDepartment}));

        assertTrue(organization.unassignDepartment(new User[] {alice, bob},
                new Department[] {engineering, sales}));
        assertTrue(organization.getDepartments(alice).isEmpty());
        assertTrue(organization.getMembers(sales).isEmpty());
        assertFalse(organization.unassignDepartment(new User[] {alice, outsider},
                new Department[] {engineering}));
        assertTrue(organization.unassignDepartment(new User[] {alice}, new Department[0]));
    }

    @Test
    public void bulkOperationsContinueAfterAnInvalidMember() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User alice = User.UserFactory("alice", "password", null);
        User outsider = User.UserFactory("outsider", "password", null);
        Department engineering = new Department("Engineering", organization);
        organization.addMember(alice);
        organization.addDepartment(engineering);

        assertFalse(organization.assignDepartment(
                new User[] {outsider, alice}, new Department[] {engineering}));
        assertSame(engineering, organization.getDepartments(alice).get("Engineering"));

        assertFalse(organization.unassignDepartment(
                new User[] {outsider, alice}, new Department[] {engineering}));
        assertTrue(organization.getDepartments(alice).isEmpty());
    }

    @Test
    public void removingMemberOrDepartmentRemovesTheAssociationFromBothSides() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        Department department = new Department("Engineering", organization);
        organization.addMember(user);
        organization.addDepartment(department);
        organization.assignDepartment(user, department);

        assertTrue(organization.removeMember(user));
        assertTrue(organization.getMembers(department).isEmpty());
        assertFalse(organization.removeMember(user));

        organization.addMember(user);
        organization.assignDepartment(user, department);
        assertTrue(organization.removeDepartment(department));
        assertTrue(organization.getDepartments(user).isEmpty());
        assertFalse(organization.removeDepartment(department));
    }

    @Test
    public void renamingDepartmentPreservesAssignmentsAndRejectsUnregisteredDepartment() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        Department department = new Department("Engineering", organization);
        organization.addMember(user);
        organization.addDepartment(department);
        organization.assignDepartment(user, department);

        assertFalse(organization.renameDepartment(
                new Department("Engineering", organization), "Research"));
        assertTrue(organization.renameDepartment(department, "Research"));
        assertFalse(organization.getDepartments().containsKey("Engineering"));
        assertSame(department, organization.getDepartments().get("Research"));
        assertSame(department, organization.getDepartments(user).get("Research"));
        assertSame(user, organization.getMembers(department).get("alice"));
    }

    @Test
    public void renameReturnsFalseIfDepartmentIsNoLongerRegisteredBeforeRemoval() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department changingName = new Department("Engineering", organization) {
            private int nameReads;

            @Override
            public String getName() {
                nameReads++;
                return nameReads == 3 ? "Changed" : "Engineering";
            }
        };
        organization.addDepartment(changingName);

        assertFalse(organization.renameDepartment(changingName, "Research"));
        assertSame(changingName, organization.getDepartments().get("Engineering"));
    }

    @Test
    public void returnedCollectionsAreTheOrganizationCollectionsForRegisteredObjects() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        User user = User.UserFactory("alice", "password", null);
        Department department = new Department("Engineering", organization);
        organization.addMember(user);
        organization.addDepartment(department);

        HashMap<String, User> members = organization.getMembers();
        HashMap<String, Department> departments = organization.getDepartments();
        HashMap<String, User> departmentMembers = organization.getMembers(department);
        HashMap<String, Department> memberDepartments = organization.getDepartments(user);
        assertSame(members, organization.getMembers());
        assertSame(departments, organization.getDepartments());
        assertSame(departmentMembers, organization.getMembers(department));
        assertSame(memberDepartments, organization.getDepartments(user));

        assertNotSame(organization.getMembers(department),
                organization.getMembers(new Department("Engineering", organization)));
        assertNotSame(organization.getDepartments(user),
                organization.getDepartments(User.UserFactory("alice", "other", null)));
    }
}
