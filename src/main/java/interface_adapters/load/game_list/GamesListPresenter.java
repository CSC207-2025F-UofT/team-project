package interface_adapters.load.game_list;

import entities.ChessGame;
import usecases.load_games_list.LoadGamesListOutputBoundary;
import usecases.load_games_list.LoadGamesListOutputData;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Presenter implementation for the "Load Game_List" use case
 */
public class GamesListPresenter implements LoadGamesListOutputBoundary {
    private final GamesListViewModel viewModel;

    /**
     * Constructs a presenter that updates the given viewModel
     * @param viewModel the view model that holds the presentation state to be updated
     */
    public GamesListPresenter(GamesListViewModel viewModel) {this.viewModel = viewModel;}

    /**
     * Receives the result of "Load Game_List" use case and updates the view model accordingly
     * @param outputData the output data containing the loaded games, current username and success state
     */
    @Override
    public void setGamesList(LoadGamesListOutputData outputData) {
        if (outputData.isSuccess()) {
            List<ChessGame> games = outputData.getGamesList();
            String username = outputData.getUser();
            String[] gamesList = IntStream.range(0, games.size())
                    .mapToObj(i -> {
                        String blackUser = games.get(i).getBlackUser();
                        String whiteUser = games.get(i).getWhiteUser();
                        if (username.equalsIgnoreCase(blackUser)) {
                            return (i + 1) + ". " + username + " vs " + whiteUser;
                        } else {
                            return (i + 1) + ". " + whiteUser + " vs " + blackUser;
                        }
                    }).toArray(String[]::new);
            viewModel.getState().setGames(gamesList);
            viewModel.notifyStateChanged();
        }
    }

}
