package Development.Generators;

import Entities.Department;
import Entities.Organization;

public class DepartmentGenerator {
    public static Department generate(Organization organization) {
        String name = "D" + GeneratorManager.getInstance().generateRandomNoun(2);
        return new Department(name, organization);
    }
}
