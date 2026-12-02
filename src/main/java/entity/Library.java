package entity;

import java.util.List;

/**
 * The UofT libraries a quiz taker can be matched to.
 */
public enum Library {
    ROBARTS("Robarts Library", "Your person is camped out on the fourth floor with three group projects on the go, "
            + "and still offers you half their coffee. You'll meet in the line for the elevator.",
            "You'll lock eyes over the last free outlet on the second floor. Neither of you gives it up, "
                    + "so you end up sharing it, then a coffee, then a lot more.",
            "Your person knows exactly which floor is quiet at 11 p.m. "
                    + "and saves you a spot every night during exam season."),
    GERSTEIN("Gerstein Library",  "Your person is pre-med, running on four hours of sleep, but somehow always saves you "
            + "a seat by the window. Love starts somewhere between the textbooks and the vending machine.",
            "Your person can name every bone in the body but always forgets their water bottle. "
                    + "You'll keep bringing it back to them until it becomes your thing.",
            "You'll meet during a late-night study session when they ask to borrow a highlighter. "
                    + "By the end of term, you're sharing flashcards and weekend plans."),
    GRAHAM("Graham Library", "Your person has a well-organized planner and always makes plans for the two of you. "
            + "You'll bond over a quiet corner at Trinity and a shared highlighter.",
            "Your person colour-codes everything, including your future together. "
                    + "You'll meet at a quiet table and they'll already have a plan for dinner.",
            "Your person always arrives five minutes early and somehow makes that charming. "
                    + "You'll start studying side by side and never really stop."),
    EMMANUEL("Emmanuel College Library", "Your person is always down to debate a reading: playful, but serious when it counts. "
            + "You'll start by arguing about free will and end up getting dinner.",
            "Your person underlines half the reading and argues with the other half in the margins. "
                    + "You'll fall for them during a debate you both claim to have won.",
            "Your person asks big questions over small coffees. "
                    + "One conversation about the meaning of life turns into a standing date every week."),
    UC("University College Library", "Your person loves a walk across the quad at sunset and knows every hidden corner of UC. "
            + "You'll share a table one evening and stay until closing.",
            "Your person reads in the quad until it gets too cold, then moves inside next to you. "
                    + "You'll bond over a long list of book recommendations.",
            "You'll meet on a rainy afternoon when they offer you the seat by the window. "
                    + "Soon you're splitting snacks and walking each other home."),
    THOMAS_FISHER("Thomas Fisher Rare Book Library",  "Your person is an English major with a novel always in their bag and very nice handwriting. "
            + "Expect love letters, and a first date surrounded by centuries-old books.",
            "Your person gets genuinely excited about old manuscripts, and even more excited about you. "
                    + "Your first date is a quiet afternoon among the rare books.",
            "Your person writes with a fountain pen and remembers every small thing you tell them. "
                    + "Expect handwritten notes slipped into your favourite book.");

    private final String displayName;
    private final List<String> descriptions;

    Library(String displayName, String... descriptions) {
        this.displayName = displayName;
        this.descriptions = List.of(descriptions);
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }
}
