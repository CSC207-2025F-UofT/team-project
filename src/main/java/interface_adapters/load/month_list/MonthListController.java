package interface_adapters.load.month_list;

import usecases.load_games_list.LoadGamesListInputBoundary;

public class MonthListController {
    private final LoadGamesListInputBoundary loadGamesListInteractor;

    public MonthListController(LoadGamesListInputBoundary loadGamesListInteractor) {
        this.loadGamesListInteractor = loadGamesListInteractor;
    }

    public void accept(String month){loadGamesListInteractor.execute(month);}
}
