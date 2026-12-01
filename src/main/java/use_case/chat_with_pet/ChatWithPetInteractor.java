package use_case.chat_with_pet;

import java.io.IOException;

public class ChatWithPetInteractor implements ChatWithPetInputBoundary {

    private final PetChatDataAccessInterface chatDataAccess;
    private final ChatWithPetOutputBoundary presenter;

    public ChatWithPetInteractor(PetChatDataAccessInterface chatDataAccess,
                                 ChatWithPetOutputBoundary presenter) {
        this.chatDataAccess = chatDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ChatWithPetInputData input) {
        final String id = input.getConversationId();
        final String message = input.getMessage();

        try {
            String reply = chatDataAccess.reply(id, persona(input), message);
            presenter.prepareSuccessView(id, input.getPetName(), message, reply);
        } catch (IOException e) {
            presenter.prepareFailView(id, message, e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            presenter.prepareFailView(id, message, "The chat was interrupted.");
        } catch (RuntimeException e) {
            // Without this, the screen would stay on "thinking" forever.
            presenter.prepareFailView(id, message, "The chat failed: " + e.getMessage());
        }
    }

    @Override
    public void clear(String conversationId) {
        chatDataAccess.clear(conversationId);
        presenter.prepareClearedView(conversationId);
    }

    /** The role the AI plays. Edit this to change the pet's personality. */
    private String persona(ChatWithPetInputData input) {
        return "You are " + input.getPetName() + ", a " + input.getSpecies()
                + " and the user's pet. You are lively, clingy and a little proud. "
                + "Answer in the first person, briefly and casually, sometimes with a pet "
                + "sound or an action such as (nuzzles you). Call the user your owner. "
                + "Reply in the language your owner writes in. "
                + "Your current condition, each out of 10: hunger " + input.getHunger()
                + " (higher means hungrier), happiness " + input.getHappiness()
                + ", health " + input.getHealth() + ". Let it affect your mood. "
                + "Stay in character, but if the user seriously asks whether you are "
                + "an AI, answer truthfully.";
    }
}
