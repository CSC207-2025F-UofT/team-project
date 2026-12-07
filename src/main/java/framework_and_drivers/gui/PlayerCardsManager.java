package framework_and_drivers.gui;

import framework_and_drivers.ImageLoader;
import interface_adapters.player_cards.PlayerCardsState;
import interface_adapters.player_cards.PlayerCardsViewModel;
import interface_adapters.player_cards.PlayerCardsViewModelListener;

import java.awt.*;
import javax.swing.ImageIcon;

public class PlayerCardsManager implements PlayerCardsViewModelListener {
    private final PlayerCard userPlayerCard;
    private final PlayerCard opponentPlayerCard;
    private final PlayerCardsViewModel viewModel;

    public PlayerCardsManager(PlayerCard userPlayerCard,
                              PlayerCard opponentPlayerCard,
                              PlayerCardsViewModel viewModel) {
        this.userPlayerCard = userPlayerCard;
        this.opponentPlayerCard = opponentPlayerCard;
        this.viewModel = viewModel;
        viewModel.addListener(this);
        playerCardsChanged();
    }

    /**
     * Redraws both cards from the current player card state.
     */
    @Override
    public void playerCardsChanged() {
        PlayerCardsState state = viewModel.getState();
        updateCard(userPlayerCard, state.getUserPlayerPfp(), state.getUserName(),
                state.getUserElo(), state.getSize(), state.getBackground(), state.getFont(), state.getForeground());
        updateCard(opponentPlayerCard, state.getOpponentPlayerPfp(), state.getOpponentName(),
                state.getOpponentElo(), state.getSize(), state.getBackground(), state.getFont(), state.getForeground());
    }

    /**
     * Fills a card with a player's picture, name and rating.
     *
     * @param card       the card to update
     * @param pictureUrl the player's profile picture URL
     * @param username   the player's username
     * @param rating     the player's rating
     * @param size       the picture height in pixels
     * @param background the card's background color
     */
    private void updateCard(PlayerCard card, String pictureUrl, String username,
                            int rating, int size, Color background, Font font,
                            Color textColor) {
        Image picture = ImageLoader.loadRemoteImage(pictureUrl)
                .getScaledInstance(-1, size, Image.SCALE_DEFAULT);
        card.setPhoto(new ImageIcon(picture));
        card.setUsername(username);
        card.setRating(rating);
        card.setBackgroundColor(background);
        card.setTextFont(font);
        card.setTextColor(textColor);
    }
}