package be.kuleuven.gt.a306.login;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.FishingMinigame;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.VillageActivity;
import be.kuleuven.gt.a306.helperclass.HashUtil;
import be.kuleuven.gt.a306.PlayerState;

public class LoginPage extends AppCompatActivity {

    private EditText usernameField;
    private EditText passwordField;
    private Button loginButton;
    private Button notSignedInButton;
    private Button cheatButton;
    private DataBaseService db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_page);
        this.db = new DataBaseService(this);

        usernameField = findViewById(R.id.usernameField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        notSignedInButton = findViewById(R.id.notSignedInButton);
        cheatButton = findViewById(R.id.cheatButton);

        loginButton.setOnClickListener(v -> handleLogin());
        notSignedInButton.setOnClickListener(v -> goToNewUserPage());
        cheatButton.setOnClickListener(v -> {
            PlayerState.getInstance().login("dev", 0, 0);
            goToVillageActivity();
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().toString().trim();
        String passwordInput = passwordField.getText().toString().trim();
        String hashedPassword = HashUtil.hash(passwordInput);

        if (username.isEmpty() || passwordInput.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (passwordInput.length() != 4) {
            Toast.makeText(this, "Password must be exactly 4 digits.", Toast.LENGTH_SHORT).show();
            return;
        }

//        try {
//            Integer.parseInt(passwordInput);
//        } catch (NumberFormatException e) {
//            Toast.makeText(this, "Password must be numeric.", Toast.LENGTH_SHORT).show();
//            return;
//        }

        // Volley handles background threading automatically.
        db.verifyUsername(username, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean usernameExists) {
                if (!usernameExists) {
                    Toast.makeText(LoginPage.this, "Username not found.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // --- Step 2: Verify password (nested inside username success) ---
                db.verifyPassword(username, hashedPassword, new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean passwordCorrect) {
                        if (!passwordCorrect) {
                            Toast.makeText(LoginPage.this, "Incorrect password.", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // --- Step 3: Both checks passed, fetch this user's stats ---
                        db.fetchPlayerStats(username, new DataBaseService.PlayerStatsCallback() {
                            @Override
                            public void onSuccess(int xp, int gold) {
                                PlayerState.getInstance().login(username, xp, gold);
                                Toast.makeText(LoginPage.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                goToVillageActivity();
                            }

                            @Override
                            public void onFailure(String error) {
                                Toast.makeText(LoginPage.this, "Error loading profile: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(LoginPage.this, "Error verifying password: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                Toast.makeText(LoginPage.this, "Error verifying username: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void goToNewUserPage() {
        Intent intent = new Intent(this, NewUserActivity.class);
        startActivity(intent);
    }

    private void goToVillageActivity() {
        Intent intent = new Intent(this, VillageActivity.class);
        startActivity(intent);
    }
}