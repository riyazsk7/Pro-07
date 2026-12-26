package app.cinelight;

import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class PlayerActivity extends Activity {
    private VideoView video;
    private int position;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        video = new VideoView(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(video, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        setContentView(root);
        MediaController controls = new MediaController(this);
        controls.setAnchorView(video);
        video.setMediaController(controls);
        video.setOnErrorListener((mp, what, extra) -> {
            Toast.makeText(this, "Video did not load. Check your connection or the link.", Toast.LENGTH_LONG).show();
            return true;
        });
        video.setVideoURI(Uri.parse(getIntent().getStringExtra("url")));
        video.start();
    }

    @Override protected void onPause() {
        position = video.getCurrentPosition();
        video.pause();
        super.onPause();
    }

    @Override protected void onResume() {
        super.onResume();
        if (position > 0) { video.seekTo(position); video.start(); }
    }
}
