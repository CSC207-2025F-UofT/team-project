package interface_adapter.data_access;

import home.entities.CardInfoFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.data_access.DeckDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DeckDataAccessObject implements DeckDataAccessInterface {
    private final FileAccessInterface gitHubAPI;
    private final CardInfoFactory cardInfoFactory;
    private final String path = "src/data/decks.json";
    private final GitHubFile deckFile;
    Map<String, ArrayList<String>> deckMap = new HashMap<>();

    public DeckDataAccessObject(FileAccessInterface gitHubAPI, CardInfoFactory cardInfoFactory) {
        this.gitHubAPI = gitHubAPI;
        this.cardInfoFactory = cardInfoFactory;
        deckFile = gitHubAPI.readFile(path);
        loadDecks(deckFile.getContent());
    }

    @Override
    public ArrayList<String> getDeck(String userid){
        return deckMap.get(userid);
    }

    @Override
    public void saveDeck(String userid, ArrayList<String> deck){
        String message = "";
        if(deckMap.containsKey(userid)){
            JSONArray deckEntry = getJSONCardsByUser(deckFile.getContent(), userid);
            editDeck(deckEntry, deck, userid);
            message = userid + " edited their deck";
        }
        else{
            deckMap.put(userid, deck);
            addNewDeck(deck, userid);
            message = userid + " created their deck";
        }
        gitHubAPI.writeFile(message, deckFile);
    }

    private void loadDecks(JSONArray decksJson){
        for(int i = 0; i < decksJson.length(); i++){
            String userid =  decksJson.getJSONObject(i).getString("userid");
            deckMap.put(userid, new ArrayList<String>());
            JSONArray cards =  decksJson.getJSONObject(i).getJSONArray("cards");
            for(int j = 0; j < cards.length(); j++){
                deckMap.get(userid).add(cards.getString(j));
            }
        }
    }

    private JSONArray getJSONCardsByUser(JSONArray decksJSON, String userid){
        for(int i = 0; i < decksJSON.length(); i++){
            if(decksJSON.getJSONObject(i).getString("userid").equals(userid)){
                return decksJSON.getJSONObject(i).getJSONArray("cards");
            }
        }
        return null;
    }

    private void editDeck(JSONArray cards, ArrayList<String> newCards, String userid){
        deckMap.get(userid).clear();
        deckMap.get(userid).addAll(newCards);
        cards.clear();
        for(int i = 0; i < newCards.size(); i++){
            cards.put(newCards.get(i));
        }
    }

    private void addNewDeck(ArrayList<String> newCards, String userid){
        JSONArray newCardsJSON = new JSONArray();
        for (int i = 0; i < newCards.size(); i++){
            newCardsJSON.put(newCards.get(i));
        }
        JSONObject newCardsJSONObject = new JSONObject().put("userid", userid).put("cards", newCardsJSON);
        deckFile.addObject(newCardsJSONObject);
    }
}
