package data_access;

import use_case.save_project.SaveProjectDataAccessInterface;

/** Compatibility name for the unified project DAO. */
@Deprecated
public class WorkspaceProjectDataAccess extends SavedProjectsDataAccess {
    public SaveProjectDataAccessInterface getSaveAccess() { return this; }
}
