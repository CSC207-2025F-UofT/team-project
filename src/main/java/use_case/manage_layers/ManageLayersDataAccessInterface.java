package use_case.manage_layers;

import entity.Project;

public interface ManageLayersDataAccessInterface {
    Project getProject(String projectId);
}
