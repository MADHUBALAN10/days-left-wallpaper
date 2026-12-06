package com.madhubalan.daysleft;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/**
 * The app has no screen of its own.
 * Tapping the app icon jumps straight to Android's "preview live wallpaper"
 * screen, where you tap "Set wallpaper".
 */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Ask Android to preview OUR wallpaper service
        Intent preview = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        preview.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(this, DaysLeftWallpaperService.class));

        try {
            startActivity(preview);
        } catch (ActivityNotFoundException e) {
            // Some phones block the direct preview: open the general live wallpaper list instead
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (ActivityNotFoundException e2) {
                Toast.makeText(this, R.string.no_live_wallpaper_support, Toast.LENGTH_LONG).show();
            }
        }

        finish(); // close this invisible screen
    }
}
