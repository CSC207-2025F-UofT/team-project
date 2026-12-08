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

                    if (!card.spellEffect.isEmpty()) {
                        cards[r][c] = new BattleViewModel.CardState(card.name, "Effect: " + card.spellEffect,
                                "Targets: " + (card.harmful ? "Enemy" : "Ally"), "", card.ready);
                    }

                    else if (card.inHand || card.onFieldPrep) {
                        String detail = card.inHand ? "Cost " + card.cost : "Ability cost " + card.abilityCost;
                        cards[r][c] = new BattleViewModel.CardState(card.name, detail,
                                "HP " + card.hp, "ATK " + card.atk, card.ready);
                    }
                    else if (card.onFieldAction){
                        cards[r][c] = new BattleViewModel.CardState(card.name,
                                "Ability cost: " + card.abilityCost,
                                "Ability charges: " + card.charges,
                                "ATK/HP: "+ card.atk + "/" + card.hp, card.ready);
                    }

                    else if(card.onFieldBattle){
                        cards[r][c] = new BattleViewModel.CardState(card.name,
                                "Ability charges: " + card.charges,
                                "HP: " + card.hp,
                                "ATK: "+ card.atk,
                                card.ready);
                    }

                    else if(card.onFieldSpell){
                        cards[r][c] = new BattleViewModel.CardState(card.name, "Effect: " + card.spellEffect,
                                "Targets: " + (card.harmful? "Enemy" : "Ally"), "", card.ready);
                    }


                }
            }
        }

        viewModel.setState(new BattleViewModel.State(data.layout, cards,
                manaText(data.blueMana), manaText(data.redMana)));
    }

    private String manaText(Integer mana) {

        if (mana == null){return "";}
        return "Mana " + mana;
    }
}