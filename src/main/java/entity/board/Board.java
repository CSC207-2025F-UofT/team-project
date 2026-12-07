package entity.board;

import entity.Player;
import entity.card.Card;
import entity.card.CharacterCard;
import entity.card.SorceryCard;
import entity.card.SpellCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class Board {
    private Tile[][] board = new Tile[6][6];
    public Board() {
        this.board = new Tile[6][6];
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 6; j++) {
                this.board[i][j] = new Tile();
            }
        }
    }
    /// Moves all cards on a tile from position (x, y) to position (i, j) on the board
    /// @param x The x position of the tile to be moved
    /// @param y The y position of the tile to be moved
    /// @param i The x position of the target tile
    /// @param j The y position of the target tile
    public void moveTile(int x, int y, int i, int j) {
        Tile source = this.board[x][y];
        Tile destination = this.board[i][j];
        if (x == i && y == j) {
            throw new IllegalMoveException("Source and destination must be different tiles.");
        }
        if (!isMovementDestinationEmpty(i, j)) {
            throw new IllegalMoveException("Target space is occupied.");
        }
        destination.setTile(source);
        source.clearTile();
    }

    public boolean isInBounds(int x, int y) {
        return x >= 0 && x < board.length && y >= 0 && y < board[x].length;
    }

    /** Concentric blast rings clipped to the board. The four far diagonal corners are out of range. */
    public List<List<BoardPosition>> blastRings(BoardPosition center, int radius) {
        var rings = new ArrayList<List<BoardPosition>>();
        for (int ring = 1; ring <= Math.min(radius, board.length); ring++) {
            var positions = new ArrayList<BoardPosition>();
            for (int y = 0; y < board.length; y++) {
                for (int x = 0; x < board.length; x++) {
                    int dx = Math.abs(x - center.x());
                    int dy = Math.abs(y - center.y());
                    int distance = Math.max(dx, dy) + (dx == dy ? 1 : 0);
                    if ((dx != 0 || dy != 0) && distance == ring) positions.add(new BoardPosition(x, y));
                }
            }
            if (!positions.isEmpty()) rings.add(List.copyOf(positions));
        }
        return List.copyOf(rings);
    }

    /** Conservatively excludes sorcery-only and spell-only tiles pending their movement rules. */
    public boolean isMovementDestinationEmpty(int x, int y) {
        if (!isInBounds(x, y)) {
            return false;
        }
        Tile tile = board[x][y];
        return tile.isEmpty() && (tile.getSpells() == null || tile.getSpells().isEmpty());
    }

    /**
     * Finds destinations by shortest orthogonal path, excluding the source.
     * This is geometry only; the use case also checks ownership, turn and actions.
     */
    public Set<BoardPosition> getReachableDestinations(int sourceX, int sourceY, int speed) {
        if (!isInBounds(sourceX, sourceY) || speed <= 0
                || board[sourceX][sourceY].getCharacterCard() == null) {
            return Set.of();
        }
        Set<BoardPosition> reachable = new HashSet<>();
        Set<BoardPosition> visited = new HashSet<>();
        ArrayDeque<BoardPosition> queue = new ArrayDeque<>();
        BoardPosition source = new BoardPosition(sourceX, sourceY);
        visited.add(source);
        queue.add(source);
        int[][] steps = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int distance = 0; distance < speed && !queue.isEmpty(); distance++) {
            int levelSize = queue.size();
            for (int index = 0; index < levelSize; index++) {
                BoardPosition position = queue.remove();
                for (int[] step : steps) {
                    int x = position.x() + step[0];
                    int y = position.y() + step[1];
                    BoardPosition next = new BoardPosition(x, y);
                    if (isMovementDestinationEmpty(x, y) && visited.add(next)) {
                        reachable.add(next);
                        queue.add(next);
                    }
                }
            }
        }
        return Set.copyOf(reachable);
    }

    /// Attempts to Play a Card onto the tile at (x, y)
    /// @param x The x position of the target tile
    /// @param y The y position of the target tile
    /// @param card The card to be played onto this tile
    public void playCard(int x, int y, Card card) {
        Tile tile = this.board[x][y];
        if (card instanceof SpellCard) {
            if (tile.getCharacterCard() != null) {
                tile.addSpell((SpellCard) card);
            } else {
                throw new IllegalMoveException("Can't add a Spell Card to a Tile with no Character.");
            }
        } else if (tile.isEmpty() && card instanceof CharacterCard) {
            tile.setCharacterCard((CharacterCard) card);
        } else if (tile.isEmpty() && card instanceof SorceryCard) {
            tile.setSorceryCard((SorceryCard) card);
        } else {
            // This is not perfect, but I'm not sure how to make it better per se
            if (!tile.isEmpty()) {
                throw new IllegalMoveException("Target space is occupied.");
            }
            throw new IllegalArgumentException("Unknown Card Type: " + card.getClass().getName());
        }
    }

    /// Calculates the HP score on the board of all Character cards that belong to this player
    /// @param player The name of the player for which the score is calculated
    /// @return The score, in current HP of all character cards.
    public int calculateScore(Player player){
        int score = 0;
        for(int i = 0; i < 6; i++){
            for(int j = 0; j < 6; j++){
                CharacterCard card = this.board[i][j].getCharacterCard();
                if (card != null && player.equals(card.getOwner())) {
                    score += card.getHP();
                }
            }
        }
        return score;
    }

    // Getters
    public Tile getTile(int x, int y) {
        return this.board[x][y];
    }
}
