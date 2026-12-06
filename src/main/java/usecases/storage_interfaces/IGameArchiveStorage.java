package usecases.storage_interfaces;

import entities.ChessGame;

import java.util.HashMap;
import java.util.List;

public interface IGameArchiveStorage {
    List<ChessGame> getGames(String month);

    void setGames(HashMap<String, List<ChessGame>> games);

    String getMonth();

    void setMonth(String month);
}
