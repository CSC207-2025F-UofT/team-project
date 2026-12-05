package interface_adapters.game_eval;

public class GameEvalState {
    private double eval;
    private int width = 20;
    private int height = 620;
    // height = squareSize*8+2*playerCard+2*(2*vgap)
    // width = height/30
    // vgap = 5 unless otherwise set in playercard

    public GameEvalState(double eval) {
        this.eval = eval;
    }

    public double getEval() {
        return eval;
    }

    public void setEval(double eval) {
        this.eval = eval;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }
}
