package use_case.browse_community;

import entity.CommunityPost;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.authentication.UserSession;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BrowseCommunityInteractorTest {

    private InMemoryCommunityDAO communityDAO;
    private TestPresenter presenter;
    private UserSession userSession;
    private BrowseCommunityInteractor interactor;

    @BeforeEach
    void setUp() {
        communityDAO = new InMemoryCommunityDAO();
        presenter = new TestPresenter();

        User user = new User("1109", "Demo", "demo@example.com", "DemoPassword123");

        userSession = new UserSession() {
            private User currentUser = user;

            @Override
            public User getCurrentUser() {
                return currentUser;
            }

            @Override
            public void setCurrentUser(User user1) {
                this.currentUser = user1;
            }

            @Override
            public void clear() {
                this.currentUser = null;
            }
        };

        interactor = new BrowseCommunityInteractor(communityDAO, presenter, userSession);
    }

    @Test
    void loadCommunitySuccessTest() {
        List<CommunityPost> samplePosts = new ArrayList<>();
        communityDAO.setPosts(samplePosts);

        interactor.loadCommunity();

        assertNotNull(presenter.loadOutputData);
        assertEquals(samplePosts, presenter.loadOutputData.getPosts());
        assertNull(presenter.failMessage);
    }

    @Test
    void toggleLikeNotLoggedInTest() {
        userSession.clear();
        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData("1351");

        interactor.toggleLike(inputData);

        assertEquals("Not logged in!", presenter.failMessage);
        assertNull(presenter.likeOutputData);
    }

    @Test
    void toggleLikeAddsLikeTest() {
        User user = createTestUser("1109", "Alex");
        userSession.setCurrentUser(user);
        communityDAO.setLikes("1351", new ArrayList<>());

        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData("1351");
        interactor.toggleLike(inputData);

        assertNull(presenter.failMessage);
        assertNotNull(presenter.likeOutputData);
        assertTrue(communityDAO.getLikes("1351").contains("1109"));
        assertEquals(1, communityDAO.getLikes("1351").size());
    }

    @Test
    void toggleLikeRemovesLikeTest() {
        User user = createTestUser("1109", "Alex");
        userSession.setCurrentUser(user);
        List<String> existingLikes = new ArrayList<>();
        existingLikes.add("1109");
        communityDAO.setLikes("1351", existingLikes);

        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData("1351");
        interactor.toggleLike(inputData);

        assertNull(presenter.failMessage);
        assertNotNull(presenter.likeOutputData);
        assertFalse(communityDAO.getLikes("1351").contains("1109"));
        assertEquals(0, communityDAO.getLikes("1351").size());
    }

    @Test
    void addCommentNotLoggedInTest() {
        userSession.clear();
        BrowseCommunityCommentInputData inputData =
                new BrowseCommunityCommentInputData("1351", "nice testing!");

        interactor.addComment(inputData);

        assertEquals("Not logged in!", presenter.failMessage);
        assertNull(presenter.commentOutputData);
    }

    @Test
    void addCommentSuccessTest() {
        User user = createTestUser("1109", "Alex");
        userSession.setCurrentUser(user);
        communityDAO.setComments("1351", new ArrayList<>());

        BrowseCommunityCommentInputData inputData =
                new BrowseCommunityCommentInputData("1351", "nice testing!");
        interactor.addComment(inputData);

        assertNull(presenter.failMessage);
        assertNotNull(presenter.commentOutputData);
        List<String> updatedComments = communityDAO.getComments("1351");
        assertEquals(1, updatedComments.size());
        assertEquals("Alex: nice testing!", updatedComments.get(0));
    }

    @Test
    void toggleLikeMissingProjectIdTest() {
        BrowseCommunityLikeInputData inputData = new BrowseCommunityLikeInputData("   ");

        interactor.toggleLike(inputData);

        assertEquals("No such project exists.", presenter.failMessage);
        assertNull(presenter.likeOutputData);
    }

    @Test
    void addCommentMissingProjectIdTest() {
        BrowseCommunityCommentInputData inputData =
                new BrowseCommunityCommentInputData("   ", "nice testing!");

        interactor.addComment(inputData);

        assertEquals("No such project exists.", presenter.failMessage);
        assertNull(presenter.commentOutputData);
    }

    private User createTestUser(String userId, String displayName) {
        return new User(userId, displayName, "demo@example.com", "DemoPassword123");
    }

    private static class InMemoryCommunityDAO implements BrowseCommunityDataAccessInterface {
        private List<CommunityPost> posts = new ArrayList<>();
        private final Map<String, List<String>> likesMap = new HashMap<>();
        private final Map<String, List<String>> commentsMap = new HashMap<>();

        void setPosts(List<CommunityPost> posts) {
            this.posts = posts;
        }

        void setLikes(String projectId, List<String> likes) {
            likesMap.put(projectId, likes);
        }

        void setComments(String projectId, List<String> comments) {
            commentsMap.put(projectId, comments);
        }

        @Override
        public List<CommunityPost> getPosts() {
            return posts;
        }

        @Override
        public List<String> getLikes(String projectId) {
            return likesMap.getOrDefault(projectId, new ArrayList<>());
        }

        @Override
        public List<String> getComments(String projectId) {
            return commentsMap.getOrDefault(projectId, new ArrayList<>());
        }

        @Override
        public void updateLikes(String projectId, List<String> likes) {
            likesMap.put(projectId, likes);
        }

        @Override
        public void updateComments(String projectId, List<String> comments) {
            commentsMap.put(projectId, comments);
        }
    }

    private static class TestPresenter implements BrowseCommunityOutputBoundary {
        BrowseCommunityLoadOutputData loadOutputData;
        BrowseCommunityLikeOutputData likeOutputData;
        BrowseCommunityCommentOutputData commentOutputData;
        String failMessage;

        @Override
        public void prepareLoadSuccessView(BrowseCommunityLoadOutputData outputData) {
            this.loadOutputData = outputData;
        }

        @Override
        public void prepareLikeSuccessView(BrowseCommunityLikeOutputData outputData) {
            this.likeOutputData = outputData;
        }

        @Override
        public void prepareCommentSuccessView(BrowseCommunityCommentOutputData outputData) {
            this.commentOutputData = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            this.failMessage = message;
        }
    }
}