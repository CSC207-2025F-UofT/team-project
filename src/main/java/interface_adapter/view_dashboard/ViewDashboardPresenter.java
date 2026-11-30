package interface_adapter.view_dashboard;

import interface_adapter.dashboard.DashboardDates;
import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.view_dashboard.QuestRow;
import use_case.view_dashboard.ViewDashboardOutputBoundary;
import use_case.view_dashboard.ViewDashboardOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Turns the user's quest lists into cards for the homepage and the History page. */
public class ViewDashboardPresenter implements ViewDashboardOutputBoundary {

    private final DashboardViewModel viewModel;

    public ViewDashboardPresenter(DashboardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewDashboardOutputData outputData) {
        DashboardState state = viewModel.getState();
        state.setInProgress(cards(outputData.getInProgress(),
                row -> row.getExp() + " EXP · started " + DashboardDates.shortDate(row.getDate())));
        state.setCompleted(cards(outputData.getCompleted(),
                row -> "+" + row.getExp() + " EXP · " + DashboardDates.shortDate(row.getDate())));
        state.setCancelled(cards(outputData.getCancelled(),
                row -> "Cancelled " + DashboardDates.shortDate(row.getDate())));

        int completed = outputData.getTotalCompleted();
        state.setSummary(completed + (completed == 1 ? " quest" : " quests") + " completed · "
                + outputData.getTotalExpEarned() + " EXP earned");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.getState().setErrorMessage(errorMessage);
        viewModel.firePropertyChanged();
    }

    private static List<DashboardState.QuestCard> cards(List<QuestRow> rows,
                                                        Function<QuestRow, String> detail) {
        List<DashboardState.QuestCard> cards = new ArrayList<>();
        for (QuestRow row : rows) {
            cards.add(new DashboardState.QuestCard(row.getQuestId(), row.getName(), detail.apply(row)));
        }
        return cards;
    }
}
