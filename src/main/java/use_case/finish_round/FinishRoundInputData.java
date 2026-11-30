package use_case.finish_round;

import entity.Player;
import entity.Round;

public class FinishRoundInputData {
    private final String username;
    private final Round round;

    public FinishRoundInputData(String username, Round round){
        this.username = username;
        this.round = round;
    }

    public String getUsername() {return username; }

    public Round getRound() { return round;}
}
