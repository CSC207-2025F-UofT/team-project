package use_case.question_input;

import entity.*;

public interface QuestionInputDataAccessInterface {
    Board getCurrentBoard();
    RoundRecord getCurrentRound();
}
