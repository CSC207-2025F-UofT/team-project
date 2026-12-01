package usecase.castresponse;

import entity.Game;

public final class CastResponseInteractor implements CastResponseInputBoundary {
    private final Game game;

    public CastResponseInteractor(Game game) {
        this.game = game;
    }

    @Override
    public void execute(CastResponseInput input) {
        game.playCastResponse(input.handIndex(), input.x(), input.y(), input.direction(), input.target());
    }
}
