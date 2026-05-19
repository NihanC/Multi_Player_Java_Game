package be.kuleuven.gt.a306.Music;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.IBinder;

import be.kuleuven.gt.a306.R;

public class MusicService extends Service {

    private static MediaPlayer mediaPlayer;

    public static final String ACTION_PLAY = "PLAY";
    public static final String ACTION_STOP = "STOP";
    public static final String EXTRA_TRACK = "track";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) return START_STICKY;

        String action = intent.getStringExtra("action");
        int track = intent.getIntExtra(EXTRA_TRACK, 1);

        if (ACTION_PLAY.equals(action)) {
            playMusic(track);
        } else if (ACTION_STOP.equals(action)) {
            stopMusic();
        }

        return START_STICKY;
    }

    private void playMusic(int track) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        int resId = (track == 2) ? R.raw.music_2 : R.raw.music_1;
        mediaPlayer = MediaPlayer.create(this, resId);
        mediaPlayer.setLooping(true);
        mediaPlayer.start();
    }

    private void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    @Override
    public void onDestroy() {
        stopMusic();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        throw new UnsupportedOperationException("Not yet implemented");
    }
}
