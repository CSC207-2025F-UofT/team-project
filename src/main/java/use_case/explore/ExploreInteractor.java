package use_case.explore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import entity.Post;

/**
 * The Explore Interactor.
 * Retrieves all shared photos and groups them by user, newest first.
 */
public class ExploreInteractor implements ExploreInputBoundary {
    private final ExploreDataAccessInterface postDataAccessObject;
    private final ExploreOutputBoundary explorePresenter;

    /**
     * Creates an ExploreInteractor with given DAO and presenter.
     * @param postDataAccessObject The DAO for reading posts.
     * @param explorePresenter The presenter for the Explore Use Case.
     */
    public ExploreInteractor(ExploreDataAccessInterface postDataAccessObject,
                             ExploreOutputBoundary explorePresenter) {
        this.postDataAccessObject = postDataAccessObject;
        this.explorePresenter = explorePresenter;
    }

    /**
     * Retrieves all posts, sorts them newest first, and groups them by user.
     * Users are ordered by their newest photo, so the most recently active user comes first.
     */
    @Override
    public void execute() {
        final List<Post> posts;
        try {
            posts = new ArrayList<>(postDataAccessObject.getAllPosts());
        }
        catch (IOException ex) {
            explorePresenter.prepareFailView("Could not load photos.");
            return;
        }

        if (posts.isEmpty()) {
            explorePresenter.prepareFailView("Nothing to explore yet.");
            return;
        }

        // Newest first. Sorting all posts first also puts users in order of their newest photo.
        posts.sort(Comparator.comparing(Post::getDateTaken).reversed());

        final Map<String, List<PhotoOutputData>> photosByUser = new LinkedHashMap<>();
        for (Post post : posts) {
            photosByUser.computeIfAbsent(post.getUsername(), username -> new ArrayList<>())
                    .add(new PhotoOutputData(post.getTitle(), post.getCelestialObject(),
                            post.getDateTaken().toString(), post.getImagePath()));
        }

        explorePresenter.prepareSuccessView(new ExploreOutputData(photosByUser));
    }
}
