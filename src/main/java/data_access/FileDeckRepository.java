package data_access;

import entity.Card;
import entity.Deck;

import entity.User;
import use_case.add_card.AddCardDataAccessInterface;
import use_case.edit_card.EditCardDataAccessInterface;
import use_case.edit_card.EditCardDataAccessException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.*;
import java.util.*;

/**
 * DAO for deck repository data implemented using a File to persist the data.
 */
public class FileDeckRepository implements AddCardDataAccessInterface,
                                           EditCardDataAccessInterface {
    private final File jsonFile;
    private final Map<Integer, Deck> inmemoryDecks = new HashMap<>();

    private int nextCardId = 1;

    public FileDeckRepository(String jsonPath) {
        jsonFile = new File(jsonPath);

        if (jsonFile.length() == 0) {
            save();
        }
        else {
            try (Reader reader = new FileReader(jsonFile)) {
                DeckStoreDto root = gson.fromJson(reader, DeckStoreDto.class);
                if(root != null && root.decks != null) {
                    for (DeckDto deckDto : root.decks) {
                        Deck deck = toDeck(deckDto); // you’ll write this helper
                        if (inmemoryDecks.putIfAbsent(deck.getId(), deck) != null) {
                            throw new IllegalArgumentException("Duplicate deck id " + deck.getId());
                        }
                        // update nextCardId based on deck’s cards
                        for (Card card : deck.getCards()) {
                            nextCardId = Math.max(nextCardId, card.getId() + 1);
                        }
                    }
                }
            }
            catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private Deck toDeck(DeckDto deckDto) {
        int deckId = deckDto.deckId;
        String deckName = deckDto.deckName;
        String owner = deckDto.owner;

        Deck deck = new Deck(deckId, deckName, owner);

        for (String username : deckDto.editors) {
            deck.addEditors(username);
        }

        for (CardDto cardDto : deckDto.cards) {
            int id = cardDto.id;
            String question = cardDto.question;
            String answer = cardDto.answer;
            Card card = new Card(id, question, answer);
            deck.add_card(card);
        }
        return deck;
    }

    private void save() {
        try (Writer writer = new FileWriter(jsonFile)) {

            ArrayList<DeckDto> deckStore = new ArrayList<>();

            for (Deck deck: inmemoryDecks.values()){
                DeckDto deckDto = getDeckDto(deck);
                deckStore.add(deckDto);
            }

            DeckStoreDto root = new DeckStoreDto(deckStore);

            gson.toJson(root, writer);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static DeckDto getDeckDto(Deck deck) {
        int deckId = deck.getId();
        String deckName = deck.getName();
        String owner = deck.getOwner();

        ArrayList<String> editors = new ArrayList<>();
        for (String editor: deck.getEditors()) {
            editors.add(editor);
        }

        ArrayList<CardDto> cardDtos = new ArrayList<>();
        for (Card card: deck.getCards()){
            int id = card.getId();
            String question = card.getQuestion();
            String answer = card.getAnswer();
            CardDto cardDto = new CardDto(id,question,answer);
            cardDtos.add(cardDto);
        }

        DeckDto deckDto = new DeckDto(deckId, deckName, owner, editors, cardDtos);
        return deckDto;
    }

    private static class DeckStoreDto {
        ArrayList<DeckDto> decks;

        DeckStoreDto(ArrayList<DeckDto> decks) {
            this.decks = decks;
        }
    }

    private static class DeckDto {
        int deckId;
        String deckName;
        String owner;
        ArrayList<String> editors;
        ArrayList<CardDto> cards;

        DeckDto(int deckId, String deckName, String owner,
                ArrayList<String> editors, ArrayList<CardDto> cards) {
            this.deckId = deckId;
            this.deckName = deckName;
            this.owner = owner;
            this.editors = editors;
            this.cards = cards;
        }
    }

    private static class CardDto {
        int id;
        String question;
        String answer;

        CardDto(int id, String question, String answer) {
            this.id = id;
            this.question = question;
            this.answer = answer;
        }
    }

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    public boolean deckExists(int deckId) {
        return inmemoryDecks.containsKey(deckId);
    }

    @Override
    public int generateCardId() {
        return nextCardId++;
    }

    @Override
    public void saveCard(int deckId, Card card) {
        Deck deck = inmemoryDecks.get(deckId);

        if (deck == null) {
            throw new IllegalArgumentException("Deck with id " + deckId + " does not exist");
        }
        for (Deck existingDeck : inmemoryDecks.values()) {
            for (Card existingCard : existingDeck.getCards()) {
                if (existingCard.getId() == card.getId()) {
                    throw new IllegalArgumentException("Duplicate card id " + card.getId());
                }
            }
        }

        deck.add_card(card);

        save();
    }

    /**
     * ensure replacement edit
     * update an existing card, but will not insert a new card into deck.
     * Throw EditCardDataAccessException if cannot finish the update
     **/
    @Override
    public void updateCard(int deckId, Card updatedCard) {
        Deck deck = inmemoryDecks.get(deckId);

        if (deck == null) {
            throw new EditCardDataAccessException("Deck with id " + deckId + " not found");
        }

        for (Card existingCard : deck.getCards()) {
            if (existingCard.getId() == updatedCard.getId()) {
                existingCard.updateContent(
                        updatedCard.getQuestion(),
                        updatedCard.getAnswer()
                );
                save();
                return;
            }
        }
        throw new EditCardDataAccessException("Card with id " + updatedCard.getId() + " not found in deck");

    }

    @Override
    public Optional<Card> findCard(int deckId, int cardId) {
        Deck deck = inmemoryDecks.get(deckId);

        if (deck == null) {
            return Optional.empty();
        }

        for (Card card : deck.getCards()) {
            if (card.getId() == cardId) {
                return Optional.of(new Card(
                        card.getId(),
                        card.getQuestion(),
                        card.getAnswer()
                ));
            }
        }

        return Optional.empty();
    }

}
