package DataAccess;

import Entities.Department;
import Entities.Organization;
import java.sql.SQLException;
import java.util.List;

public interface DepartmentDataAccessInterface {
    void create(Department department) throws SQLException;

    List<Department> findByOrganization(Organization organization) throws SQLException;

    List<Department> findByUser(String username) throws SQLException;

    boolean assignToUser(String username, Department department) throws SQLException;

    boolean unassignFromUser(String username, Department department) throws SQLException;

    boolean delete(Department department) throws SQLException;
}
