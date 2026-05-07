package be.kuleuven.gt.a306;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PotionBrewingActivity extends AppCompatActivity {

    private Button toVillage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_potion_brewing);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.PotionTitle), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toVillage = findViewById(R.id.potionToVillage);

        toVillage.setOnClickListener(v -> {
            Intent intent = new Intent(this, VillageActivity.class);
            startActivity(intent);
        });
    }
}