package usecase.savegame;

import entity.SavedGameResult;

public interface SaveGameDataAccess {
    void save(SavedGameResult saved, String slotName);
    SavedGameResult load(String slotName);
}