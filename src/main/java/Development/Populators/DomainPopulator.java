package Development.Populators;

import Development.Generators.DomainGenerator;
import Entities.Department;
import Entities.Organization;
import UseCases.Core.UserContainer;

import java.sql.SQLException;
import java.util.HashMap;

public class DomainPopulator {
    public static void main(String[] args) {
        System.out.println("STARTING DomainPopulator");
        HashMap<String, UserContainer> userContainers
                = DomainGenerator.generate(10, 4, 0.25);
        Organization organization = userContainers.values().iterator().next().getUser().getOrganization();
        try {
            PopulatorManager.getInstance().getOrganizationDAO().create(organization);
            for (Department department : organization.getDepartments().values()) {
                PopulatorManager.getInstance().getDepartmentDAO().create(department);
            }
            // TODO: populate DB with other objects too
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        System.out.println("FINISHING DomainPopulator");
    }
}
