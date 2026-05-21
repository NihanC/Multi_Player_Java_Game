package be.kuleuven.gt.a306;

import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.text.Html;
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

        TextView txtGameDescription = findViewById(R.id.txtGameDescription);
        String description =
                "In this world, you have to earn enough XP in a minigame to level up. As you level up, "
                        + "you will unlock more minigames. The first minigame is the Forest Minigame, unlocked at "
                        + "the beginning, Level 1.<br><br>"

                        + "<b>Forest Minigame:</b><br>"
                        + "In this game, you chop down trees and pick berries, which are considered to be the only "
                        + "currencies in the game besides fish. You do this by simply tapping on the trees and the "
                        + "bushes. If you have an item you can use it by tapping on it and tapping on the "
                        + "trees/bushes. Different items will result in different amounts of wood/berries collected.<br><br>"

                        + "Fishing minigame is unlocked at <b>Level 2</b>.<br><br>"

                        + "<b>Fishing Minigame:</b><br>"
                        + "In this game, you have to connect 3 fishes (like Candy-Crush) to gain XP and resources "
                        + "(fish). You only have limited moves so once you finish the moves you have, you have to "
                        + "leave the fishing minigame and enter again. With fishes, you can buy potions from the "
                        + "market.<br><br>"

                        + "Potion Minigame is unlocked at <b>Level 3</b>.<br><br>"

                        + "<b>Potion Minigame:</b><br>"
                        + "In this game, you have 5 seconds to memorize a recipe. The recipe can be "
                        + "\"2x mushrooms, 1x beetroot, 1x unicorn horn, etc.\". After 5 seconds, the recipe will "
                        + "go away and you will see the screen with the ingredients. You have to click the right "
                        + "ingredients the right amount of times to get the correct recipe. You will gain XP from "
                        + "how many ingredients you correctly guessed. After you have selected the ingredients, you "
                        + "should shake the phone (quite literally) in order to \"brew\" the potion. You can "
                        + "technically also just tap the brew button to brew, but it is no fun. In the end screen, "
                        + "after brewing the potion, you will see your score.<br><br>"

                        + "Spelling Minigame is unlocked at <b>Level 4</b>.<br><br>"

                        + "<b>Spelling Minigame:</b><br>"
                        + "In this game, you have to correctly spell each word in a correct way using speech-to-text "
                        + "recognition. If you get 3/3 words correct, then you will unlock a spell which you can buy "
                        + "in the market. Each time you complete (get 3/3) the spelling game, you unlock another "
                        + "spell in the market. The speech recognition is Spanish as the spells used are Spanish.<br><br>"

                        + "Mob Minigame is unlocked at <b>Level 5</b>.<br><br>"

                        + "<b>Mob Minigame:</b><br>"
                        + "In this minigame, you tap on the monster to make it lose health. If you tap somewhere "
                        + "else on the screen, it would not do anything. Once the mob is defeated, you get amethyst, "
                        + "which is the ultimate goal of the game.<br><br>"

                        + "<b>Account &amp; Settings:</b><br>"
                        + "When creating an account, username needs to be a string (varchar(50)) and password "
                        + "should be a 4 digit number. For added security, the password is stored as a hash in the "
                        + "database. Use the app in <b>light mode</b>, otherwise texts will not be as visible. "
                        + "The app runs in <b>landscape mode</b>.";

        txtGameDescription.setText(Html.fromHtml(description, Html.FROM_HTML_MODE_LEGACY));

        findViewById(R.id.btnBackFromSettings).setOnClickListener(v -> finish());
    }
}
