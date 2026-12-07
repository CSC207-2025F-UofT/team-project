package entity.card;

import entity.Player;

public class SpellCardFactory implements CardFactory {
    @Override
    public SpellCard create(Player owner, String cardName) {
        return switch (cardName) {
            case "Magic Missiles" -> new SpellCardBuilder(owner, cardName)
                    .damage(50)
                    .range(4)
                    .build();
            case "Fireball" -> new SpellCardBuilder(owner, cardName)
                    .damage(100)
                    .range(3)
                    .fire()
                    .areaOfEffect(2)
                    .build();
            case "Aurora" -> new SpellCardBuilder(owner, cardName)
                    .damage(-50)
                    .range(1)
                    .areaOfEffect(7)
                    .build();
            case "Freeze" -> new SpellCardBuilder(owner, cardName)
                    .damage(200)
                    .range(1)
                    .stuns()
                    .build();
            case "Frost Arrow" -> new SpellCardBuilder(owner, cardName)
                    .damage(100)
                    .range(99)
                    .piercing()
                    .build();
            case "Magic Blast" -> new SpellCardBuilder(owner, cardName)
                    .damage(200)
                    .range(3)
                    .build();
            case "Heal" -> new SpellCardBuilder(owner, cardName)
                    .damage(-100)
                    .range(2)
                    .areaOfEffect(1)
                    .build();
//            case "Smite" -> new SpellCardBuilder(owner, cardName)
//                    .damage(150)
//                    .range(99)
//                    .charges(1)
//                    .build();
            //TODO: Add remaining spell cards

            default -> throw new IllegalArgumentException(
                    "Unknown Spell Card: " + cardName
            );
        };
    }
}
