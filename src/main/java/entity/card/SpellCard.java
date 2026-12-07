package entity.card;

import entity.Player;

public class SpellCard extends Card {
    private int range = 0;
    private int damage = 0;
    private boolean piercing = false;
    private boolean stuns = false;
    private int areaOfEffect;
    private boolean fire;
    private int charges = 0;

    public SpellCard(Player owner, String name) {
        super(owner, name);
    }

    public int getRange() {
        return range;
    }

    public void setRange(int range) {
        this.range = range;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public boolean isPiercing() {
        return piercing;
    }

    public void setPiercing(boolean piercing) {
        this.piercing = piercing;
    }

    public boolean stuns() {return stuns;}

    public void setStuns(boolean stuns) {this.stuns = stuns;}

    public int getAoE() {
        return areaOfEffect;
    }

    public void setAoE(int aoE) {
        areaOfEffect = aoE;
    }

    public void setFire(boolean fire) { this.fire = fire; }

    public boolean affects(CharacterCard caster, CharacterCard target) {
        if (damage < 0) return target.getOwner() == caster.getOwner();
        return !fire || !caster.getName().equals("Flaire") || target.getOwner() != caster.getOwner();
    }

    public int splashDamage(CharacterCard caster) {
        return fire && caster.getName().equals("Cadence") ? 2 * damage : damage;
    }

    public int getCharges() {
        return charges;
    }

    public void setCharges(int charges) {
        this.charges = charges;
    }
}
