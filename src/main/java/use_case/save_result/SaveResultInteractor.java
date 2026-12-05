package use_case.save_result;

import entity.Library;
import entity.QuizResult;
import use_case.QuizResultData;

import java.time.LocalDate;

public class SaveResultInteractor implements SaveResultInputBoundary {
    private final SaveResultOutputBoundary presenter;
    private final SaveResultDataAccessInterface dao;

    public SaveResultInteractor(SaveResultOutputBoundary presenter, SaveResultDataAccessInterface dao) {
        this.presenter = presenter;
        this.dao = dao;
    }

    @Override
    public void execute(SaveResultInputData input) {

        // Invalid name like "" or "   "
        String username = input.getUsername();
        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please enter a name.");
            return;
        }

        if (input.getLibraryId() == null) {
            presenter.prepareFailView("No matched library found.");
            return;
        }

        Library library;
        try {
            library = Library.valueOf(input.getLibraryId());
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("No matched library found.");
            return;
        }

        // Build QuizResult result
        QuizResult result = new QuizResult(
                username.trim(),
                LocalDate.now(),
                input.getChosenIndices(),
                library
        );

        // Save (name, result) -> DB
        QuizResultData savedResult = new QuizResultData(
                result.getUserName(), result.getDateTaken(), result.getChosenIndices(), library.name());
        dao.save(savedResult);

        // Thank you page
        presenter.prepareSuccessView(
                new SaveResultOutputData(savedResult, library.getDisplayName()));
    }
}



