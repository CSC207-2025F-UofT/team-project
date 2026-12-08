
package home.interface_adapter.editDecks;

import home.use_case.editDeck.EditDeckOutputBoundary;
import home.use_case.editDeck.EditDeckOutputData;

/** Turns use case results into display text. */
public class EnterDeckPresenter implements EditDeckOutputBoundary {

    private final EnterDeckViewModel viewModel;

    public EnterDeckPresenter(EnterDeckViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(EditDeckOutputData data) {
        EnterDeckViewModel.CardState[][] slots =
                new EnterDeckViewModel.CardState[data.slots.length][];

        for (int r = 0; r < data.slots.length; r++) {
            slots[r] = new EnterDeckViewModel.CardState[data.slots[r].length];

            for (int c = 0; c < data.slots[r].length; c++) {
                if (data.slots[r][c] != null) {
                    slots[r][c] = toCardState(data.slots[r][c]);
                }
            }
        }

        viewModel.setState(new EnterDeckViewModel.State(
                data.layout,
                slots,
                toCardStates(data.monsters),
                toCardStates(data.spells),
                messageFor(data.result, data.attempted)
        ));
    }

    private EnterDeckViewModel.CardState[] toCardStates(
            EditDeckOutputData.CardData[] cards) {

        EnterDeckViewModel.CardState[] states =
                new EnterDeckViewModel.CardState[cards.length];

        for (int i = 0; i < cards.length; i++) {
            states[i] = cards[i] == null ? null : toCardState(cards[i]);
        }

        return states;
    }

    private EnterDeckViewModel.CardState toCardState(
            EditDeckOutputData.CardData card) {

        if (card.isSpell) {
            return new EnterDeckViewModel.CardState(
                    card.quickName,
                    card.fullName,
                    "Targets: " + (card.harmful ? "Enemy" : "Ally"),
                    "",
                    card.description
            );
        }

        return new EnterDeckViewModel.CardState(
                card.quickName,
                card.fullName,
                "HP " + card.hp + "  ATK " + card.atk,
                "Ability cost " + card.abilityCost,
                card.description
        );
    }

    /**
     * 0 = added, 1 = wrong type, 2 = not a slot,
     * -1 = no card was added.
     */
    private String messageFor(
            int result,
            EditDeckOutputData.CardData attempted) {

        if (result == 0) {
            return "Added " + attempted.fullName + ".";
        }

        if (result == 1) {
            return attempted.isSpell
                    ? attempted.fullName
                    + " is a spell, so it can't go in a monster slot."
                    : attempted.fullName
                    + " is a monster, so it can't go in a spell slot.";
        }

        if (result == 2) {
            return "That isn't a slot.";
        }

        return "";
    }
}
