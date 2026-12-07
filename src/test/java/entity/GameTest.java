package entity;

import entity.card.CharacterCard;
import entity.card.Card;
import entity.card.SpellCard;
import entity.card.SorceryCard;
import entity.board.IllegalMoveException;
import entity.deck.Deck;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {
    @Test
    void characterlessOpeningHandsAreReturnedAndBothPlayersRedrawFive() {
        // The fixed deck has only sorceries in its top five cards.
        var game = TestGames.withFixedDeck(new Player("First"), new Player("Second"));
        game.dealInitialHands(5);
        for (var owner : game.getPlayers()) {
            assertEquals(5, game.getHandCards(owner).size());
            assertTrue(game.getHandCards(owner).stream().anyMatch(CharacterCard.class::isInstance));
            assertEquals(31, game.getDrawCount(owner));
            assertTrue(game.getDiscard(owner).isEmpty());
        }
    }

    @ParameterizedTest
    @CsvSource({"0, 4", "1, 4", "2, 4", "3, 4", "5, 6"})
    void endTurnRefillsToThreeThenDrawsOneExtra(int initialHandSize, int expectedHandSize) {
        var first = new Player("First");
        var second = new Player("Second");
        var game = TestGames.withFixedDeck(first, second);
        game.dealInitialHands(initialHandSize);
        var oldHand = game.getHandCards(first);
        var opponentHand = game.getHandCards(second);
        int initialDrawCount = game.getDrawCount(first);

        game.endTurn();

        var newHand = game.getHandCards(first);
        assertEquals(expectedHandSize, newHand.size());
        assertEquals(oldHand, newHand.subList(0, oldHand.size()));
        assertEquals(initialDrawCount - (expectedHandSize - initialHandSize), game.getDrawCount(first));
        assertEquals(opponentHand, game.getHandCards(second));
        assertSame(second, game.getCurrentPlayer());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2, 3})
    void endTurnDrawsOnlyWhatRemainsWhenThePileRunsOut(int cardsRemaining) {
        var first = new Player("First");
        var second = new Player("Second");
        var game = new Game(new ArrayList<>(List.of(first, second)), owner -> {
            var deck = new Deck();
            for (int i = 0; i < cardsRemaining; i++) deck.addCard(new SpellCard(owner, "Fireball"));
            return deck;
        });

        game.endTurn();

        assertEquals(cardsRemaining, game.getHandCards(first).size());
        assertEquals(0, game.getDrawCount(first));
        assertSame(second, game.getCurrentPlayer());
    }

    @Test
    void onlySuccessfulPlacementSpendsTheCurrentTurnsCharacterPlay() {
        var game = TestGames.withFixedDeck(new Player("First"), new Player("Second"));
        game.dealInitialHands(36);
        var player = game.getCurrentPlayer();
        var cards = game.getHandCards(player).stream().filter(CharacterCard.class::isInstance).toList();
        assertThrows(IllegalMoveException.class, () -> game.placeCharacterFromHand(player, cards.get(0), 0, 3));
        game.placeCharacterFromHand(player, cards.get(0), 0, 5);
        assertTrue(game.getCharacterPlacementDestinations(player, cards.get(1)).isEmpty());
        assertThrows(IllegalMoveException.class, () -> game.placeCharacterFromHand(player, cards.get(1), 1, 5));
        game.endTurn();
        var opponent = game.getCurrentPlayer();
        var other = game.getHandCards(opponent).stream().filter(CharacterCard.class::isInstance).findFirst().orElseThrow();
        game.placeCharacterFromHand(opponent, other, 0, 0);
        game.endTurn();
        game.placeCharacterFromHand(player, cards.get(1), 1, 5);
        assertSame(cards.get(1), game.getBoard().getTile(1, 5).getCharacterCard());
    }

    @Test
    void startingRowsUseCanonicalOrderRatherThanPlayerNamesOrCurrentTurn() {
        Player first = new Player("Same name");
        Player second = new Player("Same name");
        Game game = new Game(new ArrayList<>(List.of(first, second)));
        assertEquals(5, game.getStartingRow(first));
        assertEquals(0, game.getStartingRow(second));
        game.beginNextTurn();
        assertEquals(5, game.getStartingRow(first));
        assertEquals(0, game.getStartingRow(second));
        assertThrows(IllegalArgumentException.class, () -> game.getStartingRow(new Player("Same name")));
    }

    @Test
    void undefinedOrientationDoesNotAuthorizePlacement() {
        Player first = new Player("First");
        Game game = new Game(new ArrayList<>(List.of(first, new Player("Second"), new Player("Third"))));
        game.dealInitialHands(36);
        Card selected = game.getHandCards(first).stream().filter(CharacterCard.class::isInstance).findFirst().orElseThrow();
        assertTrue(game.getCharacterPlacementDestinations(first, selected).isEmpty());
        assertThrows(IllegalStateException.class, () -> game.getStartingRow(first));
        assertThrows(IllegalMoveException.class, () -> game.placeCharacterFromHand(first, selected, 0, 5));
        assertTrue(game.getHandCards(first).contains(selected));
        assertTrue(game.getBoard().getTile(0, 5).isEmpty());
    }

    @Test
    void turnAdvanceDoesNotSilentlyReopenOrdinaryPlayDuringSpellResolution() {
        HandFixture fixture = dealtHands();
        fixture.game().setOrdinaryCardPlayAllowed(false);
        fixture.game().beginNextTurn();
        assertFalse(fixture.game().isOrdinaryCardPlayAllowed());
        Card selected = fixture.game().getHandCards(fixture.opponent()).getFirst();
        assertThrows(IllegalMoveException.class,
                () -> fixture.game().transferHandCardToBoard(fixture.opponent(), selected, 0, 0));
        assertTrue(fixture.game().getHandCards(fixture.opponent()).contains(selected));
    }

    @Test
    void handSnapshotIsReadOnlyAndRetainsActualInstances() {
        HandFixture fixture = dealtHands();
        var snapshot = fixture.game().getHandCards(fixture.player());
        assertEquals(36, snapshot.size());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertSame(snapshot.getFirst(), fixture.game().getHandCards(fixture.player()).getFirst());
        assertThrows(IllegalArgumentException.class,
                () -> fixture.game().getHandCards(new Player(fixture.player().getName())));
        assertThrows(IllegalArgumentException.class, () -> fixture.game().getHandCards(null));
    }

    @Test
    void transferPrimitiveUsesExistingBoardPlacementAndRemovesOnlySelectedDuplicateInstance() {
        // This verifies existing Board mechanics, not authorization under unconfirmed gameplay rules.
        HandFixture fixture = dealtHands();
        Game game = fixture.game();
        List<Card> before = game.getHandCards(fixture.player());
        List<Card> sameName = before.stream().filter(card -> card.getName().equals("Aki")).toList();
        Card selected = sameName.get(1);
        List<Card> expected = new ArrayList<>(before);
        expected.remove(selected);
        var opponentHand = game.getHandCards(fixture.opponent());

        game.transferHandCardToBoard(fixture.player(), selected, 0, 0);

        assertSame(selected, game.getBoard().getTile(0, 0).getCharacterCard());
        assertEquals(expected.size(), game.getHandCards(fixture.player()).size());
        for (int index = 0; index < expected.size(); index++) {
            assertSame(expected.get(index), game.getHandCards(fixture.player()).get(index));
        }
        assertEquals(opponentHand, game.getHandCards(fixture.opponent()));
        assertEquals(36, before.size());
        assertFalse(((CharacterCard) selected).hasMovedThisTurn());
        assertFalse(((CharacterCard) selected).hasCastThisTurn());
        assertThrows(IllegalMoveException.class,
                () -> game.transferHandCardToBoard(fixture.player(), selected, 1, 0));
        assertSame(selected, game.getBoard().getTile(0, 0).getCharacterCard());
        assertTrue(game.getBoard().getTile(1, 0).isEmpty());
        assertEquals(expected, game.getHandCards(fixture.player()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"unknownPlayer", "opponentTurn", "nullCard", "foreignOwner",
            "notInHand", "outOfBounds", "occupied", "spellWithoutCharacter",
            "alreadyOnBoard", "alreadyEquipped", "alreadySorcery"})
    void rejectedTransferPreservesBothHandsAndBoard(String scenario) {
        HandFixture fixture = dealtHands();
        Game game = fixture.game();
        Player actor = fixture.player();
        Card selected = game.getHandCards(actor).stream().filter(CharacterCard.class::isInstance).findFirst().orElseThrow();
        int x = 0;
        Class<? extends RuntimeException> exceptionType = IllegalMoveException.class;
        String reason;
        switch (scenario) {
            case "unknownPlayer" -> {
                actor = new Player(actor.getName());
                exceptionType = IllegalArgumentException.class;
                reason = "Player does not belong to this game.";
            }
            case "opponentTurn" -> {
                actor = fixture.opponent();
                selected = game.getHandCards(actor).getFirst();
                reason = "Only the current player can play a card.";
            }
            case "nullCard" -> {
                selected = null;
                exceptionType = IllegalArgumentException.class;
                reason = "A card is required.";
            }
            case "foreignOwner" -> {
                selected = game.getHandCards(fixture.opponent()).getFirst();
                reason = "You can only play your own card.";
            }
            case "notInHand" -> {
                selected = new CharacterCard(actor, selected.getName(), 200, 3);
                reason = "The selected card is not in your hand.";
            }
            case "outOfBounds" -> {
                x = 6;
                reason = "Destination must be within the board.";
            }
            case "occupied" -> {
                game.getBoard().playCard(0, 0, new CharacterCard(fixture.opponent(), "Kia", 200, 3));
                reason = "Target space is occupied.";
            }
            case "spellWithoutCharacter" -> {
                selected = game.getHandCards(actor).stream().filter(SpellCard.class::isInstance).findFirst().orElseThrow();
                reason = "Can't add a Spell Card to a Tile with no Character.";
            }
            case "alreadyOnBoard", "alreadyEquipped", "alreadySorcery" -> {
                if (scenario.equals("alreadyEquipped")) {
                    selected = game.getHandCards(actor).stream().filter(SpellCard.class::isInstance).findFirst().orElseThrow();
                    game.getBoard().playCard(2, 0, new CharacterCard(actor, "Kia", 200, 3));
                } else if (scenario.equals("alreadySorcery")) {
                    selected = game.getHandCards(actor).stream().filter(SorceryCard.class::isInstance).findFirst().orElseThrow();
                }
                game.getBoard().playCard(2, 0, selected);
                reason = "The selected card is already on the board.";
            }
            default -> throw new AssertionError(scenario);
        }
        var ownBefore = game.getHandCards(fixture.player());
        var opponentBefore = game.getHandCards(fixture.opponent());
        List<Object> boardBefore = boardContents(game);
        Player requestedActor = actor;
        Card requestedCard = selected;
        int destinationX = x;

        RuntimeException exception = assertThrows(exceptionType,
                () -> game.transferHandCardToBoard(requestedActor, requestedCard, destinationX, 0));

        assertEquals(reason, exception.getMessage());
        assertEquals(ownBefore, game.getHandCards(fixture.player()));
        assertEquals(opponentBefore, game.getHandCards(fixture.opponent()));
        assertEquals(boardBefore, boardContents(game));
        assertSame(fixture.player(), game.getCurrentPlayer());
    }

    private static HandFixture dealtHands() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Game game = TestGames.withFixedDeck(first, second);
        game.dealInitialHands(36);
        return new HandFixture(game, first, second);
    }

    private static List<Object> boardContents(Game game) {
        List<Object> contents = new ArrayList<>();
        for (int x = 0; x < 6; x++) {
            for (int y = 0; y < 6; y++) {
                var tile = game.getBoard().getTile(x, y);
                contents.add(tile.getCharacterCard());
                if (tile.getCharacterCard() != null) {
                    contents.add(tile.getCharacterCard().getHP());
                    contents.add(tile.getCharacterCard().hasMovedThisTurn());
                    contents.add(tile.getCharacterCard().hasCastThisTurn());
                    contents.add(tile.getCharacterCard().hasBeenKnockedOut());
                }
                contents.add(tile.getSorceryCard());
                contents.add(tile.getSpells() == null ? null : List.copyOf(tile.getSpells()));
            }
        }
        return contents;
    }

    private record HandFixture(Game game, Player player, Player opponent) { }

    @Test
    void nextTurnResetsOnlyIncomingOwnersActionsAndRetainsCanonicalPlayers() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Game game = new Game(new ArrayList<>(List.of(first, second)));
        CharacterCard firstCharacter = new CharacterCard(first, "Aki", 200, 3);
        CharacterCard secondCharacter = new CharacterCard(second, "Kia", 200, 3);
        game.getBoard().playCard(0, 0, firstCharacter);
        game.getBoard().playCard(5, 5, secondCharacter);
        firstCharacter.recordMove();
        firstCharacter.recordCast();
        secondCharacter.recordMove();
        secondCharacter.recordCast();
        assertSame(first, game.getCurrentPlayer());

        game.beginNextTurn();

        assertSame(second, game.getCurrentPlayer());
        assertTrue(firstCharacter.hasMovedThisTurn());
        assertTrue(firstCharacter.hasCastThisTurn());
        assertFalse(secondCharacter.hasMovedThisTurn());
        assertFalse(secondCharacter.hasCastThisTurn());
        secondCharacter.recordMove();

        game.beginNextTurn();

        assertSame(first, game.getCurrentPlayer());
        assertFalse(firstCharacter.hasMovedThisTurn());
        assertFalse(firstCharacter.hasCastThisTurn());
        assertTrue(secondCharacter.hasMovedThisTurn());
    }

    @Test
    void finishingAnEmptyMatchReportsADraw() {
        Player first = new Player("Player 1");
        Player second = new Player("Player 2");
        Game game = new Game(new ArrayList<>(List.of(first, second)));

        GameResult result = game.finish();

        assertTrue(result.isDraw());
        assertEquals(0, result.getPlayer1Score());
        assertEquals(0, result.getPlayer2Score());
        assertEquals(Set.of("Player 1", "Player 2"), Set.of(result.getPlayer1Name(), result.getPlayer2Name()));
    }
}
