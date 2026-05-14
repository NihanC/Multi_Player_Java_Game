package be.kuleuven.gt.a306.Music;

import android.content.Context;
import android.content.SharedPreferences;
public class MusicPreferenceManager {
    private static final String PREFS_NAME  = "music_prefs";
    private static final String KEY_ENABLED = "music_enabled";
    private static final String KEY_TRACK   = "music_track";

    private final SharedPreferences prefs;

    public MusicPreferenceManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isMusicEnabled() {
        return prefs.getBoolean(KEY_ENABLED, true); // default ON
    }

    public void setMusicEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public int getSelectedTrack() {
        return prefs.getInt(KEY_TRACK, 1); // default track 1
    }

    public void setSelectedTrack(int track) {
        prefs.edit().putInt(KEY_TRACK, track).apply();
    }
}