package home.use_case.editDeck;

/** How the edit deck use case reports back. */
public interface EditDeckOutputBoundary {

    void present(EditDeckOutputData data);

    void returnHome();

    void switchToDeckView();
}