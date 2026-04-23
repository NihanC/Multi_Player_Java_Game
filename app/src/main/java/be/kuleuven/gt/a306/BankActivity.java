package be.kuleuven.gt.a306;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.content.pm.ActivityInfo;

public class BankActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_bank);
    }
}