package be.kuleuven.gt.a306.login;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.helperclass.HashUtil;

public class NewUserActivity extends AppCompatActivity {

    private EditText newUsernameField;
    private EditText newPasswordField;
    private EditText confirmPasswordField;
    private Button registerButton;

    private DataBaseService db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_user);

        this.db = new DataBaseService(this);

        Button backButton = findViewById(R.id.backToLogin);

        backButton.setOnClickListener(v -> {
            finish();
        });

        newUsernameField = findViewById(R.id.newUsernameField);
        newPasswordField = findViewById(R.id.newPasswordField);
        confirmPasswordField = findViewById(R.id.confirmPasswordField);
        registerButton = findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v -> handleRegister());
    }

    private void handleRegister() {
        String username = newUsernameField.getText().toString().trim();
        String passwordInput = newPasswordField.getText().toString().trim();
        String confirmPasswordInput = confirmPasswordField.getText().toString().trim();

        if (username.isEmpty() || passwordInput.isEmpty() || confirmPasswordInput.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_LONG).show();
            return;
        }

        if (passwordInput.length() != 4 || confirmPasswordInput.length() != 4) {
            Toast.makeText(this, "Password must be exactly 4 digits.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!passwordInput.equals(confirmPasswordInput)) {
            Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_LONG).show();
            return;
        }
//
//        int password;
//        try {
//            password = Integer.parseInt(passwordInput);
//        } catch (NumberFormatException e) {
//            Toast.makeText(this, "Password must be numeric.", Toast.LENGTH_SHORT).show();
//            return;
//        }

        db.verifyUsername(username, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean usernameExists) {
                if (usernameExists) {
                    Toast.makeText(NewUserActivity.this, "Username already taken.", Toast.LENGTH_LONG).show();
                    return;
                }
                String hashedPassword = HashUtil.hash(passwordInput);
                db.postNewUser(username, hashedPassword, 0, 1, 0, 0, 0, "Default", new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {
                        Toast.makeText(NewUserActivity.this, "Account created! You can now log in.", Toast.LENGTH_LONG).show();
                        finish();
                    }

                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(NewUserActivity.this, "Registration failed: " + error, Toast.LENGTH_LONG).show();
                    }
                });
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(NewUserActivity.this, "Error in signing up: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
}