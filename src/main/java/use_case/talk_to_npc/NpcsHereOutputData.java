package use_case.talk_to_npc;

import java.util.List;

/**
 * The characters at the building the player is in right now.
 *
 * Two lists that line up, like the options in StartTalkOutputData:
 * npcIds.get(0) is the id of the character whose name is
 * npcNames.get(0). Both are empty when nobody is around.
 */
public class NpcsHereOutputData {

    private final List<String> npcIds;
    private final List<String> npcNames;

    public NpcsHereOutputData(List<String> npcIds, List<String> npcNames) {
        this.npcIds = npcIds;
        this.npcNames = npcNames;
    }

    public List<String> getNpcIds() {
        return npcIds;
    }

    public List<String> getNpcNames() {
        return npcNames;
    }
}
