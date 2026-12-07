package Battle_Folder.Entities;

public abstract class SpellAbstract {
    private final String name;
    private final String description;
    private final boolean harmful; // true = targets enemies, false = targets teammates

    public SpellAbstract(String name, String description, boolean harmful) {
        this.name = name;
        this.description = description;
        this.harmful = harmful;
    }

    public String getName() { return name; }

    public boolean isHarmful() { return harmful; }

    public String getDescription() { return description; }

    public abstract void castTarget(CardAbstract card);
}

class Firebolt extends SpellAbstract {
    public Firebolt() {
        super("Firebolt", "300 Damage", true);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyHealth(-300);
    }
}

class HealingSpring extends SpellAbstract {
    public HealingSpring() {
        super("Healing Spring", "Restore 300 HP", false);
    }

    @Override
    public void castTarget(CardAbstract card) {
        int maxHp = HandCardFactory.makeCard(card.getName(), true).getHp();

        int heal = Math.max(0, Math.min(300, maxHp - card.getHp()));
        card.ModifyHealth(heal);
    }
}

class ChainLightning extends SpellAbstract {
    public ChainLightning() {
        super("Chain Lightning", "150 Damage to every enemy", true);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyHealth(-150);
    }
}

class BattleCry extends SpellAbstract {
    public BattleCry() {
        super("Battle Cry", "+100 ATK permanently", false);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyAtk(100);
    }
}

class IronSkin extends SpellAbstract {
    public IronSkin() {
        super("Iron Skin", "Gain 200 HP", false);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyHealth(200);
    }
}

class Hex extends SpellAbstract {
    public Hex() {
        super("Hex", "Lose 100 ATK permanently", true);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyAtk(-100);
    }
}

class BattleTraining extends SpellAbstract {
    public BattleTraining() {
        super("Battle Training", "Gain 2 action charges", false);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.setCharges(card.getCharges() + 2);
    }
}

class Smite extends SpellAbstract {
    public Smite() {
        super("Smite", "Kill an enemy with under 250 HP", true);
    }

    @Override
    public void castTarget(CardAbstract card) {
        if (card.getHp() < 250) {
            card.ModifyHealth(-card.getHp());
        }
    }
}

class SoulStealer extends SpellAbstract {
    public SoulStealer() {
        super("Soul Stealer", "-2 Ability Charges", true);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.setCharges(Math.max(0, card.getCharges() - 2));
    }
}

class DarkPact extends SpellAbstract {
    public DarkPact() {
        super("Dark Pact", "+200 ATK, lose 100 HP", false);
    }

    @Override
    public void castTarget(CardAbstract card) {
        card.ModifyAtk(200);
        card.ModifyHealth(-100);
    }
}