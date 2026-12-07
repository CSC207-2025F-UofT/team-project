package networking.protocol;

import entity.SavedGameResult;

public record SavedBoard(String slot, SavedGameResult snapshot) { }
