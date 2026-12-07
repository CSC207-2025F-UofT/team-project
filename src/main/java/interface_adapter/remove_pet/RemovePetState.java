package interface_adapter.remove_pet;

public class RemovePetState {
    private String removedPetId;
    private String error;

    public String getRemovedPetId() {
        return removedPetId;
    }

    public void setRemovedPetId(String removedPetId) {
        this.removedPetId = removedPetId;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
