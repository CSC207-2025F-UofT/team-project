package Development.Generators;

import Entities.Organization;

public class OrganizationGenerator {
    public Organization generate() {
        String name = "O" + GeneratorManager.getInstance().generateRandomNoun(2);
        return Organization.OrganizationFactory(name, "");
    }
}
