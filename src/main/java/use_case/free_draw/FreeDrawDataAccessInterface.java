package use_case.free_draw;
import entity.Project;
public interface FreeDrawDataAccessInterface {
    Project getCurrentProject();
    void save(Project project);
}
