package usecases.load_month_list;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.load_games_list.LoadGamesListInputBoundary;
import usecases.storage_interfaces.IGameArchiveStorage;
import usecases.storage_interfaces.IUserStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LoadMonthListInteractor implements LoadMonthListInputBoundary {
    private final LoadMonthListOutputBoundary presenter;

    public LoadMonthListInteractor(LoadMonthListOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void execute(LoadMonthListInputData inputData) {
        if (!inputData.isForceFail()) {
            presenter.setMonthList(new LoadMonthListOutputData(inputData.getMonthList(), true));
        }
        else {
            presenter.setMonthList(new LoadMonthListOutputData(inputData.getMonthList(), false));
        }
    }
}
