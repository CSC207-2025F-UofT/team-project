package use_case.delete_pdf;

public interface DeletePdfInputBoundary {
    void execute(DeletePdfInputData inputData);

    boolean canDelete(DeletePdfInputData inputData);
}