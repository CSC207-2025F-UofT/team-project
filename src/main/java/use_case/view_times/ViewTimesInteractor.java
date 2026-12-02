package use_case.view_times;


public class ViewTimesInteractor implements ViewTimesInputBoundary {
    private final ViewTimesDataAccessInterface timesDataAccessObject;

    public ViewTimesInteractor(ViewTimesDataAccessInterface timesDataAccessInterface){
        this.timesDataAccessObject = timesDataAccessInterface;
    }
    public void execute(ViewTimesInputData viewTimesInputData) {
        final ViewTimesOutputData viewTimesOutputData = new ViewTimesOutputData(timesDataAccessObject.getTimes(viewTimesInputData.getDate()));
    }
}
