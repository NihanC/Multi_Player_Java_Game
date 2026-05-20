package be.kuleuven.gt.a306.helperclass;

import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import be.kuleuven.gt.a306.PlayerState;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.SettingsActivity;

public class HudView extends FrameLayout implements PlayerState.Listener {
    private TextView xpValue;
    private TextView levelValue;
    private ImageButton settingsButton;

    public HudView(Context c, AttributeSet a) {
        super(c, a);
        LayoutInflater.from(c).inflate(R.layout.hud_top_bar, this, true);
        xpValue = findViewById(R.id.xpValue);
        levelValue = findViewById(R.id.levelValue);
        settingsButton = findViewById(R.id.settingsButton);

        settingsButton.setOnClickListener(v ->
                getContext().startActivity(new Intent(getContext(), SettingsActivity.class))
        );
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        PlayerState.getInstance().addListener(this);
        onPlayerStateChanged();
    }

    @Override
    protected void onDetachedFromWindow() {
        PlayerState.getInstance().removeListener(this);
        super.onDetachedFromWindow();
    }

    @Override
    public void onPlayerStateChanged() {
        PlayerState p = PlayerState.getInstance();
        xpValue.setText(String.valueOf(p.getXp()));
        levelValue.setText(String.valueOf(p.getLevel()));
    }
}
