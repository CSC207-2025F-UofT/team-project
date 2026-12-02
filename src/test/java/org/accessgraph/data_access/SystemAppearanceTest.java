package org.accessgraph.data_access;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SystemAppearanceTest {
    @AfterEach
    void forgetTheOverride() { System.clearProperty("accessgraph.appearance"); }

    @Test
    void readsTheWindowsAppMode() {
        String heading = "\r\nHKEY_CURRENT_USER\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize\r\n";

        assertTrue(SystemAppearance.windowsSaysDark(heading + "    AppsUseLightTheme    REG_DWORD    0x0\r\n\r\n"));
        assertFalse(SystemAppearance.windowsSaysDark(heading + "    AppsUseLightTheme    REG_DWORD    0x1\r\n\r\n"));
        // An older Windows has no such setting, and says so on the error stream, leaving nothing here.
        assertFalse(SystemAppearance.windowsSaysDark(""));
    }

    @Test
    void readsTheMacInterfaceStyle() {
        assertTrue(SystemAppearance.macSaysDark("Dark\n"));
        // In light mode the setting does not exist and the answer is empty.
        assertFalse(SystemAppearance.macSaysDark(""));
        assertFalse(SystemAppearance.macSaysDark("Light\n"));
    }

    @Test
    void theApplicationCanBeToldWhichAppearanceToUse() {
        System.setProperty("accessgraph.appearance", "dark");
        assertTrue(new SystemAppearance().prefersDark());

        System.setProperty("accessgraph.appearance", "Light");
        assertFalse(new SystemAppearance().prefersDark());
    }
}
