package Battle_Folder.InterfaceAdapter;

/** Anything that wants to be told when the battle display changes. */
public interface BattleObserver {
    void onStateChanged(BattleViewModel.State state);
}