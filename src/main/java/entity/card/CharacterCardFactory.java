package entity.card;

import entity.Player;

public class CharacterCardFactory implements CardFactory {
    @Override
    public CharacterCard create(Player owner, String cardName) {
        return switch (cardName) {
            case "Aki", "Kia" -> new CharacterCard(owner, cardName, 150, 2);
            case "KiaGamingUWU" -> new CharacterCard(owner, cardName, 150, 99);
            case "Archmage Aki" -> new CharacterCard(owner, cardName, 200, 2);
            case "Cadence", "Mel", "Flaire", "Chloe" -> new CharacterCard(owner, cardName, 250, 2);
            case "Cel" -> new CharacterCard(owner, cardName, 200, 3);
            case "Seb" -> new CharacterCard(owner, cardName, 400, 0);
            case "Sarah" -> new CharacterCard(owner, cardName, 50, 2);
            case "Goose" -> new CharacterCard(owner, cardName, 100, 3);
            case "Starius" -> new CharacterCard(owner, cardName, 300, 1);
            case "Astrus" -> new CharacterCard(owner, cardName, 350, 1);
            case "Lost" -> new CharacterCard(owner, cardName, 400, 1);
            case "Finn" -> new CharacterCard(owner, cardName, 50, 1);
            case "Kava" -> new CharacterCard(owner, cardName, 100, 1);

            default -> throw new IllegalArgumentException(
                    "Unknown Character Card: " + cardName
            );
        };
    }
}
