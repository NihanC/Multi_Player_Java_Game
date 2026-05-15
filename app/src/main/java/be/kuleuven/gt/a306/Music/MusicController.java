package be.kuleuven.gt.a306.Music;
import android.content.Context;
import android.content.Intent;
public class MusicController {
    public static void play(Context context, int track) {
        Intent intent = new Intent(context, MusicService.class);
        intent.putExtra("action", MusicService.ACTION_PLAY);
        intent.putExtra(MusicService.EXTRA_TRACK, track);
        context.startService(intent);
    }
    public static void stop(Context context) {
        Intent intent = new Intent(context, MusicService.class);
        intent.putExtra("action", MusicService.ACTION_STOP);
        context.startService(intent);
    }
    // Call this in every Activity's onResume using this:!!note to self: still didn't do!!
//    @Override
//    protected void onResume() {
//        super.onResume();
//        MusicController.resumeIfEnabled(this);
//    }
    public static void resumeIfEnabled(Context context) {
        MusicPreferenceManager prefs = new MusicPreferenceManager(context);
        if (prefs.isMusicEnabled()) {
            play(context, prefs.getSelectedTrack());
        } else {
            stop(context);
        }
    }
}