package use_cases.import_syllabus;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import entities.Event;
import entities.GradeInfo;
import use_cases.common.DataAccessException;

/**
 * Turns pasted syllabus text into calendar events for a course. Items with a weight become
 * graded (unmarked) events out of {@value #DEFAULT_TOTAL}; items without one become plain
 * deadlines.
 */
public class ImportSyllabusInteractor implements ImportSyllabusInputBoundary {
    /** Maximum mark assumed for imported graded items. */
    public static final double DEFAULT_TOTAL = 100.0;

    private final ImportSyllabusDataAccessInterface dataAccess;
    private final ImportSyllabusOutputBoundary presenter;
    private final SyllabusParserPort parser;

    /**
     * Creates the interactor.
     *
     * @param dataAccess where events are stored
     * @param presenter  where results are reported
     * @param parser     the text parser to use
     */
    public ImportSyllabusInteractor(ImportSyllabusDataAccessInterface dataAccess,
                                    ImportSyllabusOutputBoundary presenter,
                                    SyllabusParserPort parser) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.parser = parser;
    }

    @Override
    public void execute(ImportSyllabusInputData inputData) {
        if (inputData.courseId() == null || !dataAccess.courseExists(inputData.courseId())) {
            presenter.prepareFailView("Please choose the course this syllabus belongs to.");
            return;
        }
        if (inputData.syllabusText() == null || inputData.syllabusText().isBlank()) {
            presenter.prepareFailView("Paste some syllabus text first.");
            return;
        }
        final List<SyllabusItem> items = parser.parse(inputData.syllabusText());
        if (items.isEmpty()) {
            presenter.prepareFailView("No deadlines found. Each line needs a date such as 2026-10-15 or Oct 15.");
            return;
        }
        final List<Event> events = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        try {
            for (SyllabusItem item : items) {
                GradeInfo grade = null;
                if (item.weight() != null && item.weight() <= GradeInfo.MAX_WEIGHT) {
                    grade = new GradeInfo(item.weight(), DEFAULT_TOTAL, null);
                }
                events.add(new Event(UUID.randomUUID().toString(), item.name(), item.date(),
                        false, inputData.courseId(), grade));
                names.add(item.name());
            }
            dataAccess.saveAll(events);
        } catch (IllegalArgumentException | DataAccessException ex) {
            presenter.prepareFailView("Import failed: " + ex.getMessage());
            return;
        }
        presenter.prepareSuccessView(new ImportSyllabusOutputData(names,
                parser.countSkippedLines(inputData.syllabusText())));
    }
}
