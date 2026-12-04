package Development.Populators;

import DataAccess.*;
import Database.*;

public class PopulatorManager {
    public static PopulatorManager instance;
    private OrganizationDataAccessInterface organizationDAO;
    private DepartmentDataAccessInterface departmentDAO;
    private UserDataAccessInterface userDAO;
    private UserInfoDataAccessInterface userInfoDAO;
    private UserProfileDataAccessInterface userProfileDAO;
    //TODO: add UserMatchingDataDAO once it has been implemented in Database

    public PopulatorManager() {
        this.organizationDAO = new OrganizationDataAccessObject();
        this.departmentDAO = new DepartmentDataAccessObject();
        this.userDAO = new UserDataAccessObject();
        this.userInfoDAO = new UserInfoDataAccessObject();
        this.userProfileDAO = new UserProfileDataAccessObject();
    }

    public static PopulatorManager getInstance() {
        if(instance == null) {
            instance = new PopulatorManager();
        }
        return instance;
    }

    public OrganizationDataAccessInterface getOrganizationDAO() {
        return organizationDAO;
    }

    public void setOrganizationDAO(OrganizationDataAccessInterface organizationDAO) {
        this.organizationDAO = organizationDAO;
    }

    public DepartmentDataAccessInterface getDepartmentDAO() {
        return departmentDAO;
    }

    public void setDepartmentDAO(DepartmentDataAccessInterface departmentDAO) {
        this.departmentDAO = departmentDAO;
    }

    public UserDataAccessInterface getUserDAO() {
        return userDAO;
    }

    public void setUserDAO(UserDataAccessInterface userDAO) {
        this.userDAO = userDAO;
    }

    public UserInfoDataAccessInterface getUserInfoDAO() {
        return userInfoDAO;
    }

    public void setUserInfoDAO(UserInfoDataAccessInterface userInfoDAO) {
        this.userInfoDAO = userInfoDAO;
    }

    public UserProfileDataAccessInterface getUserProfileDAO() {
        return userProfileDAO;
    }

    public void setUserProfileDAO(UserProfileDataAccessInterface userProfileDAO) {
        this.userProfileDAO = userProfileDAO;
    }
}
