package framework_and_drivers;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.storage_interfaces.IGameDataAccess;

import java.util.ArrayList;

public class CombinedUserDataAccess implements IChessRepo {
    private final IChessRepo localRepo;
    private final IChessRepo remoteRepo;
    private final IGameDataAccess gameDataAccess;
    private String lastSource;

    public CombinedUserDataAccess(IChessRepo localRepo, IChessRepo remoteRepo, IGameDataAccess gameDataAccess) {
        this.localRepo = localRepo;
        this.remoteRepo = remoteRepo;
        this.gameDataAccess = gameDataAccess;
        this.lastSource = localRepo.getSource();
    }

    @Override
    public ArrayList<ChessGame> getGames(String username) {
        if (username.equalsIgnoreCase("")){
            return new ArrayList<>();
        }
        else if (gameDataAccess.hasGames(username)){
            lastSource = localRepo.getSource();
            return localRepo.getGames(username);
        }
        else {
            lastSource = remoteRepo.getSource();
            return remoteRepo.getGames(username);
        }
    }

    @Override
    public String getSource() {
        return lastSource;
    }
}
