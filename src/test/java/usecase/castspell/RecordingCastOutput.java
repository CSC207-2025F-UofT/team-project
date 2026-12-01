package usecase.castspell;

import yuhangusecase.castspell.CastOutputBoundary;
import yuhangusecase.castspell.CastOutputData;

public class RecordingCastOutput implements CastOutputBoundary {
    private CastOutputData outputData;
    private int sendCount;

    @Override
    public void sendCastToOpponent(CastOutputData outputData) {
        this.outputData = outputData;
        sendCount++;
    }

    public CastOutputData getOutputData() {
        return outputData;
    }

    public int getSendCount() {
        return sendCount;
    }
}
