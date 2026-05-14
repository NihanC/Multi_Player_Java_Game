package be.kuleuven.gt.a306;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.LinearLayout;

import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.Music.MusicPreferenceManager;

public class SettingsActivity extends AppCompatActivity {
    private Switch switchMusic;
    private RadioGroup radioGroupTrack;
    private LinearLayout trackSelectionLayout;
    private MusicPreferenceManager musicPrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        musicPrefs = new MusicPreferenceManager(this);

        switchMusic         = findViewById(R.id.switchMusic);
        radioGroupTrack     = findViewById(R.id.radioGroupTrack);
        trackSelectionLayout = findViewById(R.id.trackSelectionLayout);

        // Load saved preferences into UI
        switchMusic.setChecked(musicPrefs.isMusicEnabled());
        radioGroupTrack.check(musicPrefs.getSelectedTrack() == 2
                ? R.id.radioTrack2
                : R.id.radioTrack1);
        trackSelectionLayout.setVisibility(
                musicPrefs.isMusicEnabled() ? View.VISIBLE : View.GONE);

        // Music toggle
        switchMusic.setOnCheckedChangeListener((buttonView, isChecked) -> {
            musicPrefs.setMusicEnabled(isChecked);
            trackSelectionLayout.setVisibility(isChecked ? View.VISIBLE : View.GONE);
            if (isChecked) {
                MusicController.play(this, musicPrefs.getSelectedTrack());
            } else {
                MusicController.stop(this);
            }
        });

        // Track selection
        radioGroupTrack.setOnCheckedChangeListener((group, checkedId) -> {
            int track = (checkedId == R.id.radioTrack2) ? 2 : 1;
            musicPrefs.setSelectedTrack(track);
            if (musicPrefs.isMusicEnabled()) {
                MusicController.play(this, track); // switch track immediately
            }
        });

        findViewById(R.id.btnBackFromSettings).setOnClickListener(v -> finish());
    }
}
