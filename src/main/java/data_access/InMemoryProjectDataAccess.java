package data_access;

import entity.Project;
import use_case.create_project.CreateProjectDataAccessInterface;

public class InMemoryProjectDataAccess
        implements CreateProjectDataAccessInterface {

    private Project currentProject;

    @Override
    public void setCurrentProject(Project project) {
        this.currentProject = project;
    }

    public Project getCurrentProject() {
        return currentProject;
    }
}