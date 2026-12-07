package UseCases.UpdateMatchData;

import Entities.User;
import UseCases.Core.UseCaseManager;
import UseCases.Core.UserMatchingData;
import UseCases.Core.UserContainer;
import DataAccess.UserMatchingDataAccessInterface;

import java.sql.SQLException;

public class MatchDataInteractor implements MatchDataInputBoundary {
    private final UserMatchingDataAccessInterface userMatchingDataAccessObject;

    public MatchDataInteractor(UserMatchingDataAccessInterface userMatchingDataAccessObject) {
        this.userMatchingDataAccessObject = userMatchingDataAccessObject;
    }

    @Override
    public void execute(MatchDataInputData inputData) {
        final User user = UseCaseManager.getInstance().getCurrentUser();
        final User matchCandidateUser = inputData.getMatchCandidate();

        // get user container of current user
        final UserContainer userContainer = UseCaseManager.getInstance().getUserContainer(); 
        // get user container of swiped user
        final UserContainer matchCandidateUserContainer = UseCaseManager.getInstance().getUserContainer(
            matchCandidateUser.getUsername());
            
        final UserMatchingData userMatchData = userContainer.getUserMatchingData();
        final UserMatchingData matchCandidateMatchData = matchCandidateUserContainer.getUserMatchingData();
 
        if (inputData.getSwipe() == true) {
            // update use case manager
            userMatchData.addOutgoing(matchCandidateUser.getUsername());
            matchCandidateMatchData.addIncoming(user.getUsername());

        // check for match
        if (userMatchData.getIncomings().contains(matchCandidateUser.getUsername()) && 
            matchCandidateMatchData.getIncomings().contains(user.getUsername())) {
            // update use case manager
            userMatchData.addCollision(matchCandidateUser.getUsername());
            matchCandidateMatchData.addCollision(user.getUsername());
            }
        
        // update database
        try {
                userMatchingDataAccessObject.update(userMatchData);
            } catch (SQLException e) {
                throw new RuntimeException("Could not save user matching data.", e);
            }
            try {
                userMatchingDataAccessObject.update(matchCandidateMatchData);
            } catch (SQLException e) {
                throw new RuntimeException("Could not save user matching data.", e);
            }
        }
    }
}
