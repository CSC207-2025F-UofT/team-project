package use_case.frisbee_game;

import entity.FrisbeeGame;

public class FrisbeeGameInteractor
        implements FrisbeeGameInputBoundary {

    private final FrisbeeGameOutputBoundary presenter;
    private FrisbeeGame game;

    public FrisbeeGameInteractor(
            FrisbeeGameOutputBoundary presenter) {
        this.presenter = presenter;
    }

    @Override
    public void start(double petX, double petY,
                      double frisbeeX, double frisbeeY) {
        game = new FrisbeeGame(
                petX, petY, frisbeeX, frisbeeY
        );

        // New rounds remain paused until the countdown finishes.
        present();
    }

    @Override
    public void moveFrisbee(double x, double y) {
        if (game == null) {
            return;
        }

        game.moveFrisbee(x, y);
        present();
    }

    @Override
    public void update(double elapsedSeconds) {
        if (game == null) {
            return;
        }

        game.update(elapsedSeconds);
        present();
    }

    @Override
    public void pause() {
        if (game == null) {
            return;
        }

        game.pause();
        present();
    }

    @Override
    public void resume() {
        if (game == null) {
            return;
        }

        game.resume();
        present();
    }

    @Override
    public void exit() {
        // Discard this round without awarding a reward.
        game = null;
    }

    private void present() {
        presenter.presentGame(new FrisbeeGameOutputData(
                game.getPetX(),
                game.getPetY(),
                game.getFrisbeeX(),
                game.getFrisbeeY(),
                game.isPaused(),
                game.isGameOver()
        ));
    }
}