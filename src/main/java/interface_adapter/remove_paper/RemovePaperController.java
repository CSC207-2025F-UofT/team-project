package interface_adapter.remove_paper;

import use_case.remove_paper.RemovePaperInputBoundary;
import use_case.remove_paper.RemovePaperInputData;

public class RemovePaperController {
    private final RemovePaperInputBoundary removePaperUseCaseInteractor;

    public RemovePaperController(RemovePaperInputBoundary removePaperUseCaseInteractor) {
        this.removePaperUseCaseInteractor = removePaperUseCaseInteractor;
    }

    public void execute(String url) {
        final RemovePaperInputData inputData = new RemovePaperInputData(url);
        removePaperUseCaseInteractor.execute(inputData);
    }

    public boolean canRemove(String url) {
        return removePaperUseCaseInteractor.canRemove(new RemovePaperInputData(url));
    }
}
