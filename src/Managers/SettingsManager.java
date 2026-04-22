package Managers;

import java.util.prefs.Preferences;

public class SettingsManager {

    private static final Preferences prefs = Preferences.userRoot().node("GameCoLat");

    public static void saveVolume(int volume) {
        prefs.putInt("volume", volume);
    }

    public static int loadVolume() {
        return prefs.getInt("volume", 50);
    }
}