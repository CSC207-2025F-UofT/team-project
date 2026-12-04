package Development.Generators;

import Entities.Department;
import Entities.Organization;
import Entities.User;
import UseCases.Core.UserContainer;

import java.util.ArrayList;
import java.util.HashMap;

public class DomainGenerator {
    public static HashMap<String, UserContainer> generate(int userCount, int departmentCount, double d_chance) {
        Organization organization = OrganizationGenerator.generate();
        HashMap<String, Department> departments = generateDepartments(organization, departmentCount);
        HashMap<String, UserContainer> userContainers = generateUserContainers(organization, userCount);

        for (Department department : departments.values()) {
            organization.addDepartment(department);
        }
        for (UserContainer userContainer : userContainers.values()) {
            organization.addMember(userContainer.getUser());
        }

        for (UserContainer userContainer : userContainers.values()) {
            ArrayList<Department> chosenDepartments = new ArrayList<>();
            for (Department department : departments.values()) {
                if (Math.random() < d_chance) {
                    chosenDepartments.add(department);
                }
            }
            User[] userSingleton = {userContainer.getUser()};
            organization.assignDepartment(userSingleton, chosenDepartments.toArray(new Department[0]));
        }
        return userContainers;
    }

    private static HashMap<String, Department> generateDepartments(Organization organization, int count) {
        HashMap<String, Department> departments = new HashMap<>();
        for (int i = 0; i < count; i++) {
            Department department = DepartmentGenerator.generate(organization);
            departments.put(department.getName(), department);
        }
        return departments;
    }

    private static HashMap<String, UserContainer> generateUserContainers(Organization organization, int count) {
        HashMap<String, UserContainer> userContainers = new HashMap<>();
        for (int i = 0; i < count; i++) {
            UserContainer userContainer = UserContainerGenerator.generate();
            userContainer.getUser().setOrganization(organization);
            userContainers.put(userContainer.getUsername(), userContainer);
        }
        return userContainers;
    }
}
