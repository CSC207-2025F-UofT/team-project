package Battle_Folder.UseCase;

import Battle_Folder.Entities.*;

import java.util.HashMap;

/** Use case: carries out battle actions and reports the result. */
public class BattleInteractor implements BattleInputBoundary {

    private final Board board;
    private final BattleOutputBoundary presenter;
    private Integer blueMana;
    private Integer redMana;
    private static final int MAX_PREP_TURNS = 5;
    private static final int MAX_ACTION_TURNS = 1;
    private int turnNumber = 1;
    private boolean blueTurn = true; // blue goes first
    private boolean inPrep = true;
    private PrepTurn prepTurn;
    private boolean inAction = false;
    private ActionTurn actionTurn;

    public BattleInteractor(Board board, BattleOutputBoundary presenter) {
        this.board = board;
        this.presenter = presenter;
    }

    @Override
    public void start() {
        present();
    }

    @Override
    public void placeCard(PrepTurn prepTurn,  int row, int col, PrepCard card, boolean canAct) {
        if (inPrep){
        board.placeCard(prepTurn, row, col, card.getName(), card.getHp(), card.getAtk(), card.getCost(), canAct);
        card.revealAbility();
        present();
        }
    }
    @Override
    public HandCard createHandCard(String name, boolean owner){

        return HandCardFactory.makeCard(name, owner);
    }

    @Override
    public void placeHandCard(PrepTurn prepTurn, int row, int col, HandCard card, boolean canAct) {
        if (inPrep){
            board.placeCard(prepTurn, row, col, card.getName(), card.getHp(), card.getAtk(), card.getCost(), canAct);
            present();
        }
    }

    @Override
    public PrepCard createPrepCard(HandCard card) {
        return card.nextPhase();
    }

    @Override
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        board.moveCard(fromRow, fromCol, toRow, toCol);
        if (prepTurn != null) {
            showMana(prepTurn, blueTurn);   // updates the mana label and redraws
        } else {
            present();
        }
    }

    @Override
    public void setCharges(int row, int col, int charges) {
        board.setCharges(row, col, charges);
        present();
    }

    @Override
    public void showMana(PrepTurn prepTurn, boolean blueTurn) {
        this.prepTurn = prepTurn;
        blueMana = blueTurn ? prepTurn.getMana() : null;
        redMana = blueTurn ? null : prepTurn.getMana();
        present();
    }

    private void present() {
        BattleOutputData.CardData[][] cards = new BattleOutputData.CardData[Board.ROWS][Board.COLS];
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                Board.CardAtSlot slotCard = board.getCardAtSlot(r, c);
                if (slotCard != null && slotCard.getCard() != null) { // skip empty slots and decks
                    CardAbstract card = slotCard.getCard();
                    cards[r][c] = new BattleOutputData.CardData(card.getName(), card.getHp(), card.getAtk(),
                            card.getCost(), card.getCharges(), slotCard instanceof Board.HandCard,
                            slotCard.isHighlighted());
                }
            }
        }
        presenter.present(new BattleOutputData(board.getLayout(), cards, blueMana, redMana));
    }
    @Override
    public void endTurn() {
        if (!blueTurn && turnNumber >= MAX_PREP_TURNS && inPrep) {
            inPrep = false;
            inAction = true;
            board.advanceToAction();
            blueMana = null;
            redMana = null;
            present();
            return;
        }
        if (!blueTurn) {
            turnNumber++;
        }
        board.nextDisappearHandCards(blueTurn);
        blueTurn = !blueTurn;
        prepTurn = newPrepTurn();
        board.setPrepTurn(prepTurn);

        for(int i = 0; i < 5; i++){
           if (blueTurn && board.getDissapearHandCardsB().containsKey(i)) {
             board.placeCard(prepTurn, 12, i,
                     board.getDissapearHandCardsB().get(i).getName(),
                     0, 0, 0, false);

           }
           else if(!blueTurn && board.getDissapearHandCardsR().containsKey(i)){
               board.placeCard(prepTurn, 0, i,
                       board.getDissapearHandCardsR().get(i).getName(),
                       0, 0, 0, false);
           }

        }
        if (blueTurn) {board.setDissapearHandCardsB(new HashMap<>());}
        else {board.setDissapearHandCardsR(new HashMap<>());}




        showMana(prepTurn, blueTurn);
    }


    private PrepTurn newPrepTurn() {
        return new PrepTurn(blueTurn, turnNumber);
    }
}