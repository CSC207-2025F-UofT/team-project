package Development.Generators;

import Entities.Organization;

public class OrganizationGenerator {
    public static Organization generate() {
        String name = GeneratorManager.getInstance().generateRandomName();
        return Organization.OrganizationFactory(name, "");
    }
}
