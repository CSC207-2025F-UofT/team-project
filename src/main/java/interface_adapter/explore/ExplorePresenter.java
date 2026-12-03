package interface_adapter.explore;

import java.util.ArrayList;
import java.util.List;

import interface_adapter.ViewManagerModel;
import use_case.explore.ExploreOutputBoundary;
import use_case.explore.ExploreOutputData;
import use_case.explore.PhotoOutputData;

/**
 * The Presenter for the Explore Use Case.
 */
public class ExplorePresenter implements ExploreOutputBoundary {

    private final ExploreViewModel exploreViewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates an ExplorePresenter with given view models.
     * @param viewManagerModel The model of the view manager, used to switch to the Explore View.
     * @param exploreViewModel The view model for the Explore View.
     */
    public ExplorePresenter(ViewManagerModel viewManagerModel, ExploreViewModel exploreViewModel) {
        this.viewManagerModel = viewManagerModel;
        this.exploreViewModel = exploreViewModel;
    }

    /**
     * Shows each user's photos on the Explore page.
     * @param outputData The output data.
     */
    @Override
    public void prepareSuccessView(ExploreOutputData outputData) {
        final List<ExploreState.UserSection> sections = new ArrayList<>();
        for (String username : outputData.getUsernames()) {
            final List<ExploreState.Photo> photos = new ArrayList<>();
            for (PhotoOutputData photo : outputData.getPhotos(username)) {
                photos.add(new ExploreState.Photo(photo.getTitle(), username, photo.getCelestialObject(),
                        photo.getDateTaken(), photo.getImagePath()));
            }
            sections.add(new ExploreState.UserSection(username, photos));
        }

        final ExploreState state = new ExploreState();
        state.setSections(sections);
        showExplorePage(state);
    }

    /**
     * Shows the message on the Explore page instead of photos.
     * @param errorMessage The explanation of the failure, e.g. that there is nothing to explore yet.
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final ExploreState state = new ExploreState();
        state.setMessage(errorMessage);
        showExplorePage(state);
    }

    /**
     * Updates the Explore View with the given state and switches to it.
     * @param state The new explore state.
     */
    private void showExplorePage(ExploreState state) {
        exploreViewModel.setState(state);
        exploreViewModel.notifyStateChanged();

        viewManagerModel.setState(ExploreViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
