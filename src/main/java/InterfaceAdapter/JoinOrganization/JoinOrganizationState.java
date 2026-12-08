package InterfaceAdapter.JoinOrganization;

import InterfaceAdapter.State;

public class JoinOrganizationState implements State{
    private String organizationName = "";
    private String departmentName = "";
    private String joinOrganizationError;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getJoinOrganizationError() {
        return joinOrganizationError;
    }

    public void setJoinOrganizationError(String joinOrganizationError) {
        this.joinOrganizationError = joinOrganizationError;
    }
}
