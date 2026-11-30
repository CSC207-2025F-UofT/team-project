package entity;

import entity.card.Card;
import entity.card.CharacterCard;
import entity.card.SpellCard;
import entity.deck.Deck;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ValueSource;
import usecase.playcard.PlayCardInputData;
import usecase.playcard.PlayCardInteractor;
import usecase.playcard.PlayCardOutputBoundary;
import usecase.playcard.PlayCardOutputData;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class GameTransferRecoveryTest {
    @ParameterizedTest
    @MethodSource("failureModes")
    void failedRemovalRestoresHandOrderAndOriginalTileIncludingSpellListIdentity(String cardType, String mode)
            throws Exception {
        Player player = new Player("Player 1");
        Player opponent = new Player("Player 2");
        Game game = new Game(new ArrayList<>(List.of(player, opponent)));
        game.dealInitialHands(36);
        List<Card> originalHand = game.getHandCards(player);
        List<Card> opponentHand = game.getHandCards(opponent);
        Card selected = originalHand.stream().filter(card -> cardType.equals("character")
                ? card instanceof CharacterCard : card instanceof SpellCard).findFirst().orElseThrow();
        var destination = game.getBoard().getTile(0, 5);
        CharacterCard originalCharacter = cardType.equals("spell")
                ? new CharacterCard(player, "Kia", 200, 3) : null;
        destination.setCharacterCard(originalCharacter);
        var originalSpells = new ArrayList<SpellCard>();
        if (originalCharacter != null) originalSpells.add(new SpellCard(player, "Magic Missiles"));
        destination.setSpells(originalSpells);
        List<SpellCard> spellContents = List.copyOf(originalSpells);
        AtomicBoolean observedPlacement = new AtomicBoolean();
        Deck faulty = new Deck() {
            @Override
            public boolean removeCard(Card card) {
                observedPlacement.set(destination.getCharacterCard() == selected
                        || destination.getSpells().stream().anyMatch(spell -> spell == selected));
                if (mode.equals("false-before")) return false;
                if (mode.equals("throw-before")) throw new IllegalStateException("Injected removal failure.");
                assertTrue(super.removeCard(card));
                if (mode.equals("partial-hand")) drawCard();
                if (mode.equals("false-after")) return false;
                throw new IllegalStateException("Injected removal failure.");
            }
        };
        originalHand.forEach(faulty::addCard);
        replaceHandForFailureInjection(game, player, faulty);

        assertThrows(IllegalStateException.class, () -> game.transferHandCardToBoard(player, selected, 0, 5));

        assertTrue(observedPlacement.get(), "The fault must happen after board placement");
        assertEquals(originalHand.size(), game.getHandCards(player).size());
        for (int index = 0; index < originalHand.size(); index++) {
            assertSame(originalHand.get(index), game.getHandCards(player).get(index));
        }
        assertEquals(opponentHand, game.getHandCards(opponent));
        assertSame(originalCharacter, destination.getCharacterCard());
        assertSame(originalSpells, destination.getSpells());
        assertEquals(spellContents, originalSpells);
        assertNull(destination.getSorceryCard());
        if (selected instanceof CharacterCard character) {
            assertFalse(character.hasMovedThisTurn());
            assertFalse(character.hasCastThisTurn());
        }
    }

    static Stream<Arguments> failureModes() {
        return Stream.of("character", "spell").flatMap(type ->
                Stream.of("false-before", "throw-before", "false-after", "throw-after", "partial-hand")
                        .map(mode -> Arguments.of(type, mode)));
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void interactorReportsOneFailureAfterPartialRemovalAndRestoresCharacterToHand(boolean hasMessage) throws Exception {
        Player player = new Player("Player 1");
        Game game = new Game(new ArrayList<>(List.of(player, new Player("Player 2"))));
        game.dealInitialHands(36);
        List<Card> originalHand = game.getHandCards(player);
        Card selected = originalHand.stream().filter(CharacterCard.class::isInstance).findFirst().orElseThrow();
        Deck faulty = new Deck() {
            @Override
            public boolean removeCard(Card card) {
                assertTrue(super.removeCard(card));
                throw hasMessage ? new IllegalStateException("Injected removal failure.") : new IllegalStateException();
            }
        };
        originalHand.forEach(faulty::addCard);
        replaceHandForFailureInjection(game, player, faulty);
        List<String> failures = new ArrayList<>();
        List<PlayCardOutputData> successes = new ArrayList<>();
        PlayCardOutputBoundary presenter = new PlayCardOutputBoundary() {
            @Override
            public void presentCardPlayed(PlayCardOutputData outputData) { successes.add(outputData); }

            @Override
            public void presentPlayFailure(String reason) { failures.add(reason); }
        };

        new PlayCardInteractor(game, player, presenter)
                .playCard(new PlayCardInputData(originalHand.indexOf(selected), 0, 5));

        assertEquals(List.of(hasMessage ? "Injected removal failure." : "The card could not be played."), failures);
        assertTrue(successes.isEmpty());
        assertEquals(originalHand, game.getHandCards(player));
        assertTrue(game.getBoard().getTile(0, 5).isEmpty());
    }

    @Test
    void concurrentRequestsForOneCanonicalCardCanOnlyTransferItOnce() throws Exception {
        Player player = new Player("Player 1");
        Game game = new Game(new ArrayList<>(List.of(player, new Player("Player 2"))));
        game.dealInitialHands(36);
        List<Card> before = game.getHandCards(player);
        Card selected = before.stream().filter(CharacterCard.class::isInstance).findFirst().orElseThrow();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var requests = java.util.stream.IntStream.range(0, 2).mapToObj(x -> executor.submit(() -> {
                ready.countDown();
                assertTrue(start.await(5, TimeUnit.SECONDS));
                try {
                    game.placeCharacterFromHand(player, selected, x, 5);
                    return true;
                } catch (entity.board.IllegalMoveException rejected) {
                    assertEquals("The selected card is not in your hand.", rejected.getMessage());
                    return false;
                }
            })).toList();
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            int successes = 0;
            for (var request : requests) if (request.get(5, TimeUnit.SECONDS)) successes++;
            assertEquals(1, successes);
        }
        int placements = 0;
        for (int x = 0; x < 2; x++) {
            if (game.getBoard().getTile(x, 5).getCharacterCard() == selected) placements++;
        }
        assertEquals(1, placements);
        List<Card> expected = before.stream().filter(card -> card != selected).toList();
        assertEquals(expected.size(), game.getHandCards(player).size());
        for (int index = 0; index < expected.size(); index++) {
            assertSame(expected.get(index), game.getHandCards(player).get(index));
        }
    }

    /** Test-only fault injection; no mutable-hand setter or storage seam is added to production. */
    @SuppressWarnings("unchecked")
    private static void replaceHandForFailureInjection(Game game, Player player, Deck replacement) throws Exception {
        Field field = Game.class.getDeclaredField("handPiles");
        field.setAccessible(true);
        ((Map<Player, Deck>) field.get(game)).put(player, replacement);
    }
}
