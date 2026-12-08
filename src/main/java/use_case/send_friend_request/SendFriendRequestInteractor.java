package use_case.send_friend_request;

public class SendFriendRequestInteractor implements SendFriendRequestInputBoundary {
    private final SendFriendRequestDataAccessInterface dataAccess;
    private final SendFriendRequestOutputBoundary presenter;

    public SendFriendRequestInteractor(SendFriendRequestDataAccessInterface dataAccess,
                                       SendFriendRequestOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(SendFriendRequestInputData inputData) {
        String me = dataAccess.getCurrentUsername();
        if (me == null) {
            presenter.prepareFailView("You must be logged in to add friends.");
            return;
        }

        String typed = inputData.getUsername() == null ? "" : inputData.getUsername().trim();
        if (typed.isEmpty()) {
            presenter.prepareFailView("Enter a username to add.");
            return;
        }

        String target = dataAccess.findUsername(typed);
        if (target == null) {
            presenter.prepareFailView("No user named \"" + typed + "\" was found.");
            return;
        }
        if (target.equalsIgnoreCase(me)) {
            presenter.prepareFailView("You can't add yourself as a friend.");
            return;
        }
        if (dataAccess.areFriends(me, target)) {
            presenter.prepareFailView("You are already friends with " + target + ".");
            return;
        }
        if (dataAccess.hasPendingRequest(me, target)) {
            presenter.prepareFailView("You already sent a request to " + target + ".");
            return;
        }
        if (dataAccess.hasPendingRequest(target, me)) {
            presenter.prepareFailView(target + " already sent you a request. "
                    + "Accept it in the incoming requests box.");
            return;
        }

        dataAccess.saveRequest(me, target);
        presenter.prepareSuccessView(new SendFriendRequestOutputData(target));
    }
}