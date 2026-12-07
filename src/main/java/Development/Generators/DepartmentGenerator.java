package Development.Generators;

import Entities.Department;
import Entities.Organization;

public class DepartmentGenerator {
    public static Department generate(Organization organization) {
        String name = GeneratorManager.getInstance().generateRandomName();
        return new Department(name, organization);
    }
}
