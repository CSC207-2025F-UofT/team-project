package use_case.finish_round;

import entity.Player;

public interface FinishRoundDataAccessInterface {
    void savePlayer(Player player);
    Player get(String username);
}
