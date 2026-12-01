package Battle_Folder.InterfaceAdapter;

import Battle_Folder.UseCase.BattleOutputBoundary;
import Battle_Folder.UseCase.BattleOutputData;

/** Turns use case results into display text. */
public class BattlePresenter implements BattleOutputBoundary {

    private final BattleViewModel viewModel;

    public BattlePresenter(BattleViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(BattleOutputData data) {
        BattleViewModel.CardState[][] cards = new BattleViewModel.CardState[data.cards.length][];
        for (int r = 0; r < data.cards.length; r++) {
            cards[r] = new BattleViewModel.CardState[data.cards[r].length];
            for (int c = 0; c < data.cards[r].length; c++) {
                BattleOutputData.CardData card = data.cards[r][c];
                if (card != null) {
                    String detail = card.inHand ? "Cost " + card.cost : "Charges " + card.charges;
                    cards[r][c] = new BattleViewModel.CardState(card.name, detail,
                            "HP " + card.hp, "ATK " + card.atk, card.ready);
                }
            }
        }
        viewModel.setState(new BattleViewModel.State(data.layout, cards,
                manaText(data.blueMana), manaText(data.redMana)));
    }

    private String manaText(Integer mana) {
        return "Mana " + mana;
    }
}