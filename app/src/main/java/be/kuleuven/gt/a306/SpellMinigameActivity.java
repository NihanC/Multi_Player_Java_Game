package be.kuleuven.gt.a306;


import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.helperclass.SpellUnlockManager;

import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.speech.tts.TextToSpeech;

public class SpellMinigameActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 200;
    private static final int TOTAL_ROUNDS = 3;
    private static final int XP_REWARD = 10;

    private static final int AUDIO_PERMISSION_CODE = 300;

    private TextView titleText;
    private TextView spellText;
    private TextView progressText;
    private Button speakButton;
    private Button backButton;

    private int currentRound = 0;
    private int correctAnswers = 0;

    private String[] roundSpells;

    private DataBaseService db;
    private String currentUser;

    //So phone pronounces the spell
    private TextToSpeech textToSpeech;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        MusicController.stop(this);

        setContentView(R.layout.activity_spell_minigame);

        titleText = findViewById(R.id.titleText);
        spellText = findViewById(R.id.spellText);
        progressText = findViewById(R.id.progressText);
        speakButton = findViewById(R.id.speakButton);
        backButton = findViewById(R.id.backButton);


        db = new DataBaseService(this);
        currentUser = PlayerState.getInstance().getUsername();

        speakButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.RECORD_AUDIO},
                        AUDIO_PERMISSION_CODE
                );

            } else {
                startSpeechRecognition();
            }
        });
        backButton.setOnClickListener(v -> finish());

        roundSpells = getRoundsForNextUnlock();

        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(new Locale("es", "ES"));
                showCurrentRound();
            }
        });
    }

    private String[] getRoundsForNextUnlock() {
        int level = PlayerState.getInstance().getLevel();
        int unlockedCount = SpellUnlockManager.getUnlockedCount(this, level);

        switch (level) {

            case 4:
                switch (unlockedCount) {
                    case 0: return new String[]{"Lumina", "Muralla", "Defensa"};
                    case 1: return new String[]{"Flama", "Vitalia", "Ardora"};
                    case 2: return new String[]{"Sombra", "Alba", "Eco"};
                    case 3: return new String[]{"Marina", "Ventus", "Aeris"};
                    case 4: return new String[]{"Escaneo", "Ánimo", "Faro"};
                }
                break;

            case 5:
                switch (unlockedCount) {
                    case 0: return new String[]{"Sanaria", "Tempesta", "Custodio"};
                    case 1: return new String[]{"Ascua", "Incendia", "Detecto"};
                    case 2: return new String[]{"Marea", "Disolvo", "Exploro"};
                    case 3: return new String[]{"Bruma", "Vendaval", "Falsifico"};
                    case 4: return new String[]{"Flaco", "Especulo", "Invento"};
                }
                break;
        }

        return new String[]{"Caligo", "Difindo", "Ignis"};
    }

    private void showCurrentRound() {
        if (currentRound >= TOTAL_ROUNDS) {
            finishGame();
            return;
        }

        titleText.setText("Spell Academy");
        spellText.setText("Listen and repeat: " + roundSpells[currentRound]);
        progressText.setText("Round " + (currentRound + 1) + "/" + TOTAL_ROUNDS
                + " | Correct: " + correctAnswers + "/" + TOTAL_ROUNDS);

        //Deactivates the button to speak while phone is pronouncing spell
        speakButton.setEnabled(false);

        //Sets the volume of the voice
        Bundle params = new Bundle();
        params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 0.85f);

        //The phone pronounces the current spell
        textToSpeech.speak(
                roundSpells[currentRound],
                TextToSpeech.QUEUE_FLUSH,
                params,
                "spell_" + currentRound
        );

        //After 2.5 seconds, it activates the button enabling the player to speak
        speakButton.postDelayed(() -> speakButton.setEnabled(true), 2500);
    }

    //Permission to use the microphone
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == AUDIO_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechRecognition();
            } else {
                Toast.makeText(this, "Microphone permission is needed.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startSpeechRecognition() {
        //Stops phone voice so it does not iterfere when listening
        if (textToSpeech != null) {
            textToSpeech.stop();
        }

        //Creates an Android intent to recognise the voice
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say the spell");

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(this, "Speech recognition not available.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        //checks if result comes from the speech recognition and if it valid
        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            //retrieves the possible sentences detected
            ArrayList<String> results =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            //if there are results, it checks the first one and compares it with the correct answer
            if (results != null && !results.isEmpty()) {
                checkAnswer(results.get(0));
            }
        }
    }

    private void checkAnswer(String spokenText) {
        String target = roundSpells[currentRound];

        if (isSimilarEnough(spokenText, target)) {
            correctAnswers++;
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Wrong. You said: " + spokenText,
                    Toast.LENGTH_SHORT).show();
        }

        currentRound++;
        showCurrentRound();
    }

    private boolean isSimilarEnough(String spoken, String target) {
        spoken = spoken.toLowerCase().trim();
        target = target.toLowerCase().trim();

        spoken = spoken.replace("'", "");
        target = target.replace("'", "");

        if (spoken.contains(target) || target.contains(spoken)) {
            return true;
        }

        //if the first 4 letter coincides it also accepts it
        if (spoken.length() >= 4 && target.length() >= 4) {
            return spoken.substring(0, 4).equals(target.substring(0, 4));
        }

        return false;
    }

    private void finishGame() {
        PlayerState.getInstance().addXp(XP_REWARD);
        persistXp();

        if (correctAnswers == TOTAL_ROUNDS) {
            int level = PlayerState.getInstance().getLevel();
            Items unlockedSpell = SpellUnlockManager.unlockNextSpell(this, level);

            if (unlockedSpell != null) {
                spellText.setText("Perfect! You unlocked " + unlockedSpell.getName()
                        + " in the market.");
            } else {
                spellText.setText("Perfect! All spells for this level are already unlocked.");
            }
        } else {
            spellText.setText("You need 3/3 correct to unlock a new spell.");
        }

        titleText.setText("Game Over");
        progressText.setText("Correct: " + correctAnswers + "/" + TOTAL_ROUNDS
                + " | XP +" + XP_REWARD);

        speakButton.setEnabled(false);
    }

    private void persistXp() {
        if (currentUser == null) return;

        int xp = PlayerState.getInstance().getXp();

        db.updatePlayerStats(currentUser, xp, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {}

            @Override
            public void onFailure(String error) {}
        });
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        MusicController.resumeIfEnabled(this);
        super.onDestroy();
    }
}

