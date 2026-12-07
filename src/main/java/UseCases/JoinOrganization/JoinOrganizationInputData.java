package UseCases.JoinOrganization;

import BoundaryData.InputData;

public class JoinOrganizationInputData extends InputData {
    private final String organizationName;
    private final String departmentName;

    public JoinOrganizationInputData(String organizationName, String departmentName) {
        this.organizationName = organizationName;
        this.departmentName = departmentName;
    }

    String getOrganizationName() {
        return organizationName;
    }

    String getDepartmentName() {
        return departmentName;
    }
}
