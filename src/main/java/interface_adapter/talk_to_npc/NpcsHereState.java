package interface_adapter.talk_to_npc;

import java.util.ArrayList;
import java.util.List;

/**
 * Who the player can talk to right now: the characters at the building
 * they are in. The talk buttons are drawn from this.
 *
 * The two lists line up: npcIds.get(0) is the id of the character whose
 * name is npcNames.get(0). Both are empty when nobody is around.
 */
public class NpcsHereState {

    private List<String> npcIds = new ArrayList<String>();
    private List<String> npcNames = new ArrayList<String>();

    public List<String> getNpcIds() {
        return npcIds;
    }

    public void setNpcIds(List<String> npcIds) {
        this.npcIds = npcIds;
    }

    public List<String> getNpcNames() {
        return npcNames;
    }

    public void setNpcNames(List<String> npcNames) {
        this.npcNames = npcNames;
    }
}
