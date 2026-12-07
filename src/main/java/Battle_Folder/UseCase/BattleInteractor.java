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
    private boolean inBattle = false;
    private BattleTurn battleTurn;

    public BattleInteractor(Board board, BattleOutputBoundary presenter) {
        this.board = board;
        this.presenter = presenter;
    }

    public boolean isInPrep(){return inPrep;}
    public boolean isInAction(){return inAction;}

    @Override
    public boolean isInBattle() {
        return inBattle;
    }

    @Override
    public void attack(int fromRow, int fromCol, int toRow, int toCol) {
        System.out.println("attack from " + fromRow + " to " + toRow + ", blueTurn=" + blueTurn);
        if((blueTurn && (fromRow < 8 || toRow > 6)) || !blueTurn && (fromRow > 6 || toRow < 8) ){return;}
        else{

           board.attack(fromRow, fromCol, toRow, toCol);
           present();

        }
    }

    @Override
    public void castSpell(int fromRow, int fromCol, int toRow, int toCol) {
        if((blueTurn && (fromRow != 12)) || !blueTurn && fromRow != 0 ){return;}
        else{
                board.castSpell(fromRow, fromCol, toRow, toCol);
                present();

        }
    }


    @Override
    public void start() {
        present();
    }

    @Override
    public void placeCard(PrepTurn prepTurn,  int row, int col, PrepCard card, boolean canAct) {
        if (inPrep){
        board.placeCard(prepTurn, row, col, card.getName(), card.getHp(),
                card.getAtk(), card.getCost(), canAct, card.getAbilityCost());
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
            board.placeCard(prepTurn, row, col, card.getName(), card.getHp(),
                    card.getAtk(), card.getCost(), canAct, card.getAbilityCost());
            present();
        }
    }

    @Override
    public PrepCard createPrepCard(HandCard card) {
        return card.nextPhase();
    }

    @Override
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        if((blueTurn && (fromRow < 8)) || (!blueTurn && fromRow > 6)){return;}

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
    public void showMana(TurnAbstract turn, boolean blueTurn) {
        if (inPrep) {
            this.prepTurn = (PrepTurn) turn;
            blueMana = blueTurn ? prepTurn.getMana() : null;
            redMana = blueTurn ? null : prepTurn.getMana();
            present();
        }
        if (inAction){
            this.actionTurn = (ActionTurn) turn;
            blueMana = blueTurn ? actionTurn.getAPRemaining() : null;
            redMana = blueTurn ? null : actionTurn.getAPRemaining();
            present();
        }

        if (inBattle){
            this.battleTurn = (BattleTurn) turn;
            blueMana = blueTurn ? 0 : null;
            redMana = blueTurn ? null : 0;
            present();
        }


    }

    private void present() {
        BattleOutputData.CardData[][] cards = new BattleOutputData.CardData[Board.ROWS][Board.COLS];
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                Board.CardAtSlot slotCard = board.getCardAtSlot(r, c);

                if (slotCard != null && slotCard.getCard() != null) { // skip empty slots and decks
                    String phase = slotCard.getPhase();
                    CardAbstract card = slotCard.getCard();
                    cards[r][c] = new BattleOutputData.CardData(card.getName(), card.getHp(), card.getAtk(),
                            card.getCost(), card.getCharges(), card.getAbilityCost(),
                            phase.equals("Hand"), phase.equals("Prep"),
                            phase.equals("Action"), phase.equals("Battle"),
                            slotCard.isHighlighted());
                }
            }
        }
        presenter.present(new BattleOutputData(board.getLayout(), cards, blueMana, redMana));
    }
    @Override
    public void endTurn() {

        if(inBattle){
            if (endGame()){
                System.out.println(blueTurn? "Blue Wins!" : "Red Wins!");
            }


            blueTurn = !blueTurn;
            battleTurn = new BattleTurn(blueTurn);
            board.advanceToBattle();
            showMana(battleTurn, battleTurn.isBlueTurn());
            present();
            return;
        }


        if(!blueTurn && turnNumber >= MAX_ACTION_TURNS && inAction){
            inAction = false;
            inBattle = true;
            board.advanceToBattle();
            blueMana = 0;
            redMana = null;
            blueTurn = !blueTurn;
            battleTurn = new BattleTurn(blueTurn);
            showMana(battleTurn, battleTurn.isBlueTurn());
        }

        if(!inPrep && inAction){
            blueTurn = !blueTurn;
            actionTurn = new ActionTurn(blueTurn);
            showMana(actionTurn, actionTurn.isBlueTurn());
            present();
            }
        if (!blueTurn && turnNumber >= MAX_PREP_TURNS && inPrep) {
            inPrep = false;
            inAction = true;
            board.advanceToAction();
            blueMana = 10;
            redMana = null;
            turnNumber = 10;
            blueTurn = !blueTurn;
            actionTurn = new ActionTurn(blueTurn);
            showMana(actionTurn, actionTurn.isBlueTurn());
            return;
        }
        if (inPrep) {
            if (!blueTurn) {
                turnNumber++;
            }
            board.nextDisappearHandCards(blueTurn);
            blueTurn = !blueTurn;
            prepTurn = newPrepTurn();
            board.setPrepTurn(prepTurn);

            for (int i = 0; i < 5; i++) {
                if (blueTurn && board.getDisappearHandCardsB().containsKey(i)) {
                    board.placeCard(prepTurn, 12, i,
                            board.getDisappearHandCardsB().get(i).getName(),
                            0, 0, 0, false,
                            board.getDisappearHandCardsB().get(i).getAbilityCost());

                } else if (!blueTurn && board.getDissapearHandCardsR().containsKey(i)) {
                    board.placeCard(prepTurn, 0, i,
                            board.getDissapearHandCardsR().get(i).getName(),
                            0, 0, 0, false,
                            board.getDissapearHandCardsR().get(i).getAbilityCost());
                }

            }
            if (blueTurn) {
                board.setDisappearHandCardsB(new HashMap<>());
            } else {
                board.setDissapearHandCardsR(new HashMap<>());
            }

            showMana(prepTurn, blueTurn);
        }

    }


    private PrepTurn newPrepTurn() {
        return new PrepTurn(blueTurn, turnNumber);
    }

    public void buyAbility(int row, int col){
        if ((blueTurn && row <8) || (!blueTurn && row>4)){return;}
        if(board.getCardAtSlot(row, col).getCard().getAbilityCost() > actionTurn.getAPRemaining()){
            return;}
        else{
            actionTurn.setAPRemaining(board.getCardAtSlot(row, col).getCard().getAbilityCost());
            board.getCardAtSlot(row, col).getCard().incCharges();
            showMana(actionTurn, blueTurn);
        }
    }


    public boolean endGame(){
        String result = board.endGame();
        return !result.equals("GIP");


    }
}