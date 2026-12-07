package use_case.remove_paper;

public interface RemovePaperInputBoundary {
    void execute(RemovePaperInputData inputData);

    boolean canRemove(RemovePaperInputData inputData);
}
