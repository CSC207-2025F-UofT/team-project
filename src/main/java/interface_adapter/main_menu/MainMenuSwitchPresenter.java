package interface_adapter.main_menu;

import interface_adapter.ViewManagerModel;
import interface_adapter.create_teams.CreateTeamState;
import interface_adapter.create_teams.CreateTeamViewModel;
import interface_adapter.game_running.GameRunningState;
import interface_adapter.game_running.GameRunningViewModel;
import interface_adapter.game_summary.GameSummaryViewModel;
import interface_adapter.game_summary.GameSummaryViewModelListener;
import use_case.main_menu_switch.MainMenuSwitchOutputBoundary;
import use_case.main_menu_switch.MainMenuSwitchOutputData;
import view.CreateTeamView;
import view.GameSummaryView;

public class MainMenuSwitchPresenter implements MainMenuSwitchOutputBoundary {
    private final CreateTeamViewModel createTeamViewModel;
    private final GameSummaryViewModel gameSummaryViewModel;
    private final ViewManagerModel viewManagerModel;

    public MainMenuSwitchPresenter(CreateTeamViewModel createTeamViewModel, GameSummaryViewModel gameSummaryViewModel, ViewManagerModel viewManagerModel) {
        this.createTeamViewModel = createTeamViewModel;
        this.viewManagerModel = viewManagerModel;
        this.gameSummaryViewModel = gameSummaryViewModel;
    }

    @Override
    public void prepareSuccessView(MainMenuSwitchOutputData mainMenuSwitchOutputData) {
        String nextScreen = mainMenuSwitchOutputData.getNextScreen();

        if (nextScreen.equalsIgnoreCase("create teams")) {
            viewManagerModel.setState(CreateTeamViewModel.VIEW_NAME);
        }
        if (nextScreen.equalsIgnoreCase("game summary")) {
            viewManagerModel.setState(GameSummaryViewModel.VIEW_NAME);
        }

        viewManagerModel.notifyViewChanged();
    }
}
