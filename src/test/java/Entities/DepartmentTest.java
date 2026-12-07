package Entities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DepartmentTest {
    @Test
    public void exposesItsNameAndOrganization() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Engineering", organization);

        assertEquals("Engineering", department.getName());
        assertSame(organization, department.getOrganization());
    }

    @Test
    public void delegatesMemberOperationsAndRenameToOrganization() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Engineering", organization);
        User user = User.UserFactory("alice", "password", null);
        organization.addDepartment(department);
        organization.addMember(user);

        assertTrue(department.addMember(user));
        assertSame(user, department.getMembers().get("alice"));
        assertTrue(department.removeMember(user));
        assertTrue(department.getMembers().isEmpty());
        assertTrue(department.rename("Research"));
        assertEquals("Research", department.getName());
        assertSame(department, organization.getDepartments().get("Research"));
    }

    @Test
    public void rejectsMemberAndRenameOperationsForUnregisteredDepartment() {
        Organization organization = Organization.OrganizationFactory("Acme", null);
        Department department = new Department("Engineering", organization);
        User user = User.UserFactory("alice", "password", null);
        organization.addMember(user);

        assertTrue(department.getMembers().isEmpty());
        assertFalse(department.addMember(user));
        assertFalse(department.removeMember(user));
        assertFalse(department.rename("Research"));
    }
}
