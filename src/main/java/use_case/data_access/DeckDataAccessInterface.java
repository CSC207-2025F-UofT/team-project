package use_case.data_access;

import java.util.ArrayList;

public interface DeckDataAccessInterface {

    ArrayList<String> getDeck(String userid);
    void saveDeck(String userid, ArrayList<String> deck);
}
