package be.kuleuven.gt.a306.helperclass;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeDetector implements SensorEventListener {
    private static final float SHAKE_THRESHOLD = 12f; //how much acc above resting gravity counts as shake
    private static final long COOLDOWN_MS = 1000; //min gap between 2 fires

    private Runnable onShakeListener;
    private long lastShakeTime = 0;

    public void setOnShakeListener(Runnable listener) {
        this.onShakeListener = listener;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int i) {

    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        double magnitude = Math.sqrt(x*x + y*y + z*z);
        double delta = magnitude - SensorManager.GRAVITY_EARTH;

        if (delta > SHAKE_THRESHOLD) {
            long now = System.currentTimeMillis();
            if (now - lastShakeTime > COOLDOWN_MS) {
                lastShakeTime = now;
                if (onShakeListener != null) {
                    onShakeListener.run();
                }
            }
        }
    }
}
