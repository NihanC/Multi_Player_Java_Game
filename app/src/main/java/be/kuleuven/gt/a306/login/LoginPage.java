package be.kuleuven.gt.a306.login;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.VillageActivity;
import be.kuleuven.gt.a306.helperclass.HashUtil;

public class LoginPage extends AppCompatActivity {

    private EditText usernameField;
    private EditText passwordField;
    private Button loginButton;
    private Button notSignedInButton;
    private Button cheatButton;

    private DataBaseService dataBaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_page);
        dataBaseService = new DataBaseService();

        usernameField = findViewById(R.id.usernameField);
        passwordField = findViewById(R.id.passwordField);
        loginButton = findViewById(R.id.loginButton);
        notSignedInButton = findViewById(R.id.notSignedInButton);
        cheatButton = findViewById(R.id.cheatButton);

        loginButton.setOnClickListener(v -> handleLogin());
        notSignedInButton.setOnClickListener(v -> goToNewUserPage());
        cheatButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, VillageActivity.class);
            startActivity(intent);
        });
    }

    private void handleLogin() {
        String username = usernameField.getText().toString().trim();
        String passwordInput = passwordField.getText().toString().trim();

        if (username.isEmpty() || passwordInput.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (passwordInput.length() != 4) {
            Toast.makeText(this, "Password must be exactly 4 digits.", Toast.LENGTH_SHORT).show();
            return;
        }

        int password;
        try {
            password = Integer.parseInt(passwordInput);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Password must be numeric.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Run network calls on a background thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            boolean usernameExists = dataBaseService.verifyUsername(username);

            runOnUiThread(() -> {
                if (!usernameExists) {
                    Toast.makeText(this, "Username not found.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check password on background thread too
                executor.execute(() -> {
                    String hashedPassword = HashUtil.hash(passwordInput);
                    boolean passwordCorrect = dataBaseService.verifyPassword(username, hashedPassword);

                    runOnUiThread(() -> {
                        if (!passwordCorrect) {
                            Toast.makeText(this, "Incorrect password.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                        goToVillageActivity();
                    });
                });
            });
        });
    }

    private void goToNewUserPage() {
        Intent intent = new Intent(this, NewUserActivity.class);
        startActivity(intent);
    }
    private void goToVillageActivity(){
        Intent intent = new Intent(this, VillageActivity.class);
        startActivity(intent);
    }


}