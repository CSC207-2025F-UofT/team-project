package use_case.finish_round;

import entity.Player;

public interface FinishRoundDataAccessInterface {
    void save(Player player);
    Player get(String username);
}
