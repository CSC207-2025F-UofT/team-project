package Battle_Folder.UseCase;

import Battle_Folder.Entities.Board;
import Battle_Folder.Entities.CardAbstract;
import Battle_Folder.Entities.PrepTurn;

/** Use case: carries out battle actions and reports the result. */
public class BattleInteractor implements BattleInputBoundary {

    private final Board board;
    private final BattleOutputBoundary presenter;
    private Integer blueMana;
    private Integer redMana;
    private static final int MAX_PREP_TURNS = 5;
    private int turnNumber = 1;
    private boolean blueTurn = true; // blue goes first

    public BattleInteractor(Board board, BattleOutputBoundary presenter) {
        this.board = board;
        this.presenter = presenter;
    }

    @Override
    public void start() {
        present();
    }

    @Override
    public void placeCard(PrepTurn prepTurn, int row, int col, String name, int hp, int atk, int cost,
                          boolean canAct) {
        board.placeCard(prepTurn, row, col, name, hp, atk, cost, canAct);
        present();
    }

    @Override
    public void moveCard(int fromRow, int fromCol, int toRow, int toCol) {
        board.moveCard(fromRow, fromCol, toRow, toCol);
        present();
    }

    @Override
    public void setCharges(int row, int col, int charges) {
        board.setCharges(row, col, charges);
        present();
    }

    @Override
    public void showMana(PrepTurn prepTurn, boolean blueTurn) {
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
        if (!blueTurn && turnNumber >= MAX_PREP_TURNS) {
            throw new UnsupportedOperationException("to imp");
        }
        if (!blueTurn) {
            turnNumber++; // red just finished, so a new turn starts
        }
        blueTurn = !blueTurn;

        PrepTurn prepTurn = newPrepTurn();
        board.setPrepTurn(prepTurn);
        showMana(prepTurn, blueTurn);
    }

    private PrepTurn newPrepTurn() {
        if (!blueTurn){turnNumber += 1;}
        return new PrepTurn(!blueTurn, turnNumber); // if your constructor takes turnNumber or blueTurn, pass them here
    }
}