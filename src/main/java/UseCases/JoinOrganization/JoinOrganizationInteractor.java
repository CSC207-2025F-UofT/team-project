package UseCases.JoinOrganization;

import DataAccess.DepartmentDataAccessInterface;
import DataAccess.OrganizationDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import java.sql.SQLException;
import java.util.Optional;
import UseCases.Core.UseCaseManager;

public class JoinOrganizationInteractor implements JoinOrganizationInputBoundary {
    private final JoinOrganizationUserDataAccessInterface userDataAccess;
    private final OrganizationDataAccessInterface organizationDataAccess;
    private final DepartmentDataAccessInterface departmentDataAccess;
    private final JoinOrganizationOutputBoundary presenter;

    public JoinOrganizationInteractor(
            JoinOrganizationUserDataAccessInterface userDataAccess,
            OrganizationDataAccessInterface organizationDataAccess,
            DepartmentDataAccessInterface departmentDataAccess,
            JoinOrganizationOutputBoundary presenter) {
        this.userDataAccess = userDataAccess;
        this.organizationDataAccess = organizationDataAccess;
        this.departmentDataAccess = departmentDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(JoinOrganizationInputData inputData) {
        if (inputData == null
                || inputData.getOrganizationName() == null
                || inputData.getOrganizationName().isEmpty()
                || inputData.getDepartmentName() == null
                || inputData.getDepartmentName().isEmpty()) {
            presenter.prepareFailView("Organization and department are required.");
            return;
        }

        try {
            User user = UseCaseManager.getInstance().getCurrentUser();
            
            Optional<Organization> foundOrganization =
                    organizationDataAccess.findByName(inputData.getOrganizationName());
            if (foundOrganization.isEmpty()) {
                presenter.prepareFailView("Organization does not exist.");
                return;
            }
            Organization organization = foundOrganization.get();
            if (user.getOrganization() != null
                    && !user.getOrganization().getName().equals(organization.getName())) {
                presenter.prepareFailView("User already belongs to another organization.");
                return;
            }

            Optional<Department> foundDepartment = departmentDataAccess.findByOrganization(organization).stream()
                    .filter(department -> department.getName().equals(inputData.getDepartmentName()))
                    .findFirst();
            if (foundDepartment.isEmpty()) {
                presenter.prepareFailView("Department does not belong to the selected organization.");
                return;
            }

            if (user.getOrganization() == null) {
                user.setOrganization(organization);
                userDataAccess.update(user.getUsername(), user);
            }
            if (!departmentDataAccess.assignToUser(user.getUsername(), foundDepartment.get())) {
                presenter.prepareFailView("Could not assign the user to the selected department.");
                return;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not join the organization and department.", e);
        }
    }
}
