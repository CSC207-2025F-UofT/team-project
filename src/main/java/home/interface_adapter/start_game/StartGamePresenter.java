package home.interface_adapter.start_game;

import Battle_Folder.InterfaceAdapter.BattleViewModel;
import home.use_case.start_game.StartGameOutputBoundary;
import interface_adapter.ViewManagerModel;

public class StartGamePresenter implements StartGameOutputBoundary {
    private BattleViewModel battleViewModel;
    private ViewManagerModel viewManagerModel;

    public StartGamePresenter(ViewManagerModel viewManagerModel, BattleViewModel battleViewModel) {
        this.battleViewModel = battleViewModel;
        this.viewManagerModel = viewManagerModel;
    }


    @Override
    public void prepareSuccessView() {
        viewManagerModel.setState(battleViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }
}
