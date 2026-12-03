package use_case.grant_editor;

public interface GrantEditorDataAccessInterface {
    void grantEditor(int deckId, String editorUsername, String actingUsername);
}
