package be.kuleuven.gt.a306;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ForestMinigame extends AppCompatActivity {

    private TextView textTreeChop;
    private TextView textBerryGrab;

    private View treeButton1;
    private View treeButton2;

    private View berryButton1;
    private View berryButton2;
    private View berryButton3;
    private View berryButton4;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forest_minigame);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button toVillage = findViewById(R.id.forestToVillage);

        toVillage.setOnClickListener(v -> {
            finish();
        });

        textTreeChop=findViewById(R.id.treeChopText);
        textBerryGrab=findViewById(R.id.berryGrabText);
        treeButton1=findViewById(R.id.tree1);
        treeButton2=findViewById(R.id.tree2);
        berryButton1=findViewById(R.id.berry1);
        berryButton2=findViewById(R.id.berry2);
        berryButton3=findViewById(R.id.berry3);
        berryButton4=findViewById(R.id.berry4);

        treeButton1.setOnClickListener(v -> showPopupTree("+10 wood", v));
        treeButton2.setOnClickListener(v -> showPopupTree("+10 wood", v));
        berryButton1.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        berryButton2.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        berryButton3.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        berryButton4.setOnClickListener(v -> showPopupBerry("+5 berries", v));

    }

    private void showPopupTree(String text, View clickedView){
        textTreeChop.animate().cancel();

        textTreeChop.setText(text);
        textTreeChop.setVisibility(View.VISIBLE);
        textTreeChop.setAlpha(1f);

        textTreeChop.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
        );

        float centerX = clickedView.getX() + clickedView.getWidth() / 2f;
        float centerY = clickedView.getY() + clickedView.getHeight() / 2f;

        float startX = centerX + 50f;
        float startY = centerY + 25f;

        float endY = centerY - 75f;

        textTreeChop.setX(startX);
        textTreeChop.setY(startY);

        textTreeChop.animate()
                .x(startX)
                .y(endY)
                .alpha(0f)
                .setDuration(1000)
                .withEndAction(() -> {
                    textTreeChop.setVisibility(View.GONE);
                    textTreeChop.setAlpha(1f);
                })
                .start();




    }

    private void showPopupBerry(String text, View clickedView){
        textBerryGrab.animate().cancel();

        textBerryGrab.setText(text);
        textBerryGrab.setVisibility(View.VISIBLE);
        textBerryGrab.setAlpha(1f);

        textBerryGrab.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
        );

        float centerX = clickedView.getX() + clickedView.getWidth() / 2f;
        float centerY = clickedView.getY() + clickedView.getHeight() / 2f;

        float startX = centerX + 125f;
        float startY = centerY + 25f;

        float endY = centerY - 75f;

        textBerryGrab.setX(startX);
        textBerryGrab.setY(startY);

        textBerryGrab.animate()
                .x(startX)
                .y(endY)
                .alpha(0f)
                .setDuration(1000)
                .withEndAction(() -> {
                    textBerryGrab.setVisibility(View.GONE);
                    textBerryGrab.setAlpha(1f);
                })
                .start();
    }
}