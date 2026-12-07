package app;

import interface_adapter.edit_review.EditReviewViewModel;
import interface_adapter.leave_review.LeaveReviewController;
import interface_adapter.leave_review.LeaveReviewPresenter;
import interface_adapter.leave_review.LeaveReviewViewModel;
import use_case.leave_review.LeaveReviewDataAccessInterface;
import use_case.leave_review.LeaveReviewInputBoundary;
import use_case.leave_review.LeaveReviewInteractor;
import use_case.leave_review.LeaveReviewOutputBoundary;
import view.TutorProfilePanel;

public class TutorProfileViewFactory {

    private TutorProfileViewFactory() {}

    public static TutorProfilePanel create(LeaveReviewDataAccessInterface dataAccessObject) {

        LeaveReviewViewModel leaveReviewViewModel = new LeaveReviewViewModel();
        EditReviewViewModel editReviewViewModel = new EditReviewViewModel();

        //  Create the Presenter (Output Boundary)
        LeaveReviewOutputBoundary leaveReviewPresenter = new LeaveReviewPresenter(leaveReviewViewModel, editReviewViewModel);

        // 3. Create the Interactor (Input Boundary), passing in your DAO and Presenter
        LeaveReviewInputBoundary leaveReviewInteractor = new LeaveReviewInteractor(
                dataAccessObject,
                leaveReviewPresenter
        );

        // passing in the InputBoundary (the Interactor)
        LeaveReviewController leaveReviewController = new LeaveReviewController(leaveReviewInteractor);

        // fully wired TutorProfilePanel
        return new TutorProfilePanel(leaveReviewViewModel, leaveReviewController);
    }
}