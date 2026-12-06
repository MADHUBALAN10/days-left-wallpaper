package com.madhubalan.daysleft;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

import java.time.LocalDate;
import java.time.ZonedDateTime;

/**
 * A live wallpaper is a Service.
 * Android asks the Service for an Engine, and the Engine draws on the screen
 * using a Canvas (like a painter's canvas: you draw circles and text on it).
 *
 * This wallpaper does NOT animate. It only redraws when something changes:
 *   1. the wallpaper becomes visible (phone unlocked / home screen shown)
 *   2. the clock reaches midnight while the screen is on
 *   3. Android says the date, time or time zone changed
 * Drawing only when needed keeps battery use close to zero.
 */
public class DaysLeftWallpaperService extends WallpaperService {

    // ---------- Settings you can play with ----------
    private static final boolean MONDAY_FIRST = true;          // false = week starts on Sunday
    private static final int BACKGROUND = Color.BLACK;
    private static final int BRIGHT = Color.WHITE;             // days passed, today, big number
    private static final int MID_GREY = Color.rgb(150, 150, 150); // title and footer text
    private static final int DIM_GREY = Color.rgb(90, 90, 90);    // days still to come

    @Override
    public Engine onCreateEngine() {
        return new DaysLeftEngine();
    }

    private class DaysLeftEngine extends Engine {

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final Typeface thin = Typeface.create("sans-serif-thin", Typeface.NORMAL);
        private final Typeface light = Typeface.create("sans-serif-light", Typeface.NORMAL);
        private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);

        /** Runs at midnight: redraw, then book the next midnight. */
        private final Runnable midnightTick = new Runnable() {
            @Override
            public void run() {
                drawFrame();
                scheduleMidnightRedraw();
            }
        };

        /** Android sends these messages when the date, time or time zone changes. */
        private final BroadcastReceiver timeChangedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                drawFrame();
                if (isVisible()) {
                    scheduleMidnightRedraw();
                }
            }
        };

        // ---------- Engine life cycle ----------

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);

            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_DATE_CHANGED);
            filter.addAction(Intent.ACTION_TIME_CHANGED);
            filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);

            // Android 13+ wants us to say whether other apps may send to this receiver.
            // NOT_EXPORTED = only the system (and our own app) can reach it.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(timeChangedReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(timeChangedReceiver, filter);
            }
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            handler.removeCallbacks(midnightTick);   // stop the timer
            unregisterReceiver(timeChangedReceiver); // stop listening, or Android reports a leak
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            if (visible) {
                drawFrame();                          // always show today's date
                scheduleMidnightRedraw();
            } else {
                handler.removeCallbacks(midnightTick); // nobody is looking: no timer needed
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height); // e.g. screen rotated
            drawFrame();
        }

        @Override
        public void onSurfaceRedrawNeeded(SurfaceHolder holder) {
            super.onSurfaceRedrawNeeded(holder);
            drawFrame();
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            handler.removeCallbacks(midnightTick);
        }

        // ---------- Timer ----------

        private void scheduleMidnightRedraw() {
            handler.removeCallbacks(midnightTick); // never keep two timers running
            long delay = MonthMath.millisUntilNextMidnight(ZonedDateTime.now()) + 1000; // +1 s safety
            handler.postDelayed(midnightTick, delay);
        }

        // ---------- Drawing ----------

        /** Borrow the screen's canvas, draw on it, then hand it back. */
        private void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    drawMonth(canvas, LocalDate.now());
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas); // must ALWAYS give it back
                }
            }
        }

        private void drawMonth(Canvas canvas, LocalDate today) {
            int w = canvas.getWidth();
            int h = canvas.getHeight();
            float cx = w / 2f;                        // horizontal centre of the screen
            float u = Math.min(w, h * 0.5f) / 100f;   // 1 "unit" = about 1% of the screen width

            int daysInMonth = MonthMath.daysInMonth(today);
            int todayNumber = today.getDayOfMonth();
            int firstColumn = MonthMath.firstColumn(today, MONDAY_FIRST);
            int rows = MonthMath.rowsNeeded(today, MONDAY_FIRST);

            float cell = 10.5f * u;                   // one square in the calendar grid
            float gridLeft = cx - (7 * cell) / 2f;
            float top = h * 0.33f;                    // top third stays empty for the lock-screen clock

            canvas.drawColor(BACKGROUND);

            // 1) Month title, e.g. "DECEMBER 2026"
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(medium);
            paint.setLetterSpacing(0.25f);
            paint.setTextSize(4f * u);
            paint.setColor(MID_GREY);
            canvas.drawText(MonthMath.title(today), cx, top, paint);

            // 2) Weekday letters above the columns
            String letters = MONDAY_FIRST ? "MTWTFSS" : "SMTWTFS";
            paint.setLetterSpacing(0f);
            paint.setTextSize(3f * u);
            paint.setColor(DIM_GREY);
            float lettersY = top + 9f * u;
            for (int col = 0; col < 7; col++) {
                float x = gridLeft + col * cell + cell / 2f;
                canvas.drawText(String.valueOf(letters.charAt(col)), x, lettersY, paint);
            }

            // 3) One dot per day of the month
            float gridTop = lettersY + 3f * u;
            float radius = cell * 0.28f;
            for (int day = 1; day <= daysInMonth; day++) {
                int position = firstColumn + day - 1;           // 0, 1, 2 ... across the grid
                float x = gridLeft + (position % 7) * cell + cell / 2f;
                float y = gridTop + (position / 7) * cell + cell / 2f;

                if (day < todayNumber) {
                    // Already passed -> solid white dot
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(BRIGHT);
                    canvas.drawCircle(x, y, radius, paint);
                } else if (day == todayNumber) {
                    // Today -> solid white dot with a ring around it
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(BRIGHT);
                    canvas.drawCircle(x, y, radius, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(radius * 0.18f);
                    canvas.drawCircle(x, y, radius * 1.55f, paint);
                } else {
                    // Still to come -> grey outline
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(radius * 0.16f);
                    paint.setColor(DIM_GREY);
                    canvas.drawCircle(x, y, radius, paint);
                }
            }

            // 4) Big number, label and footer under the dots
            float gridBottom = gridTop + rows * cell;
            float bigNumberY = gridBottom + 30f * u;

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(BRIGHT);
            paint.setTypeface(thin);
            paint.setTextSize(30f * u);
            canvas.drawText(String.valueOf(MonthMath.daysLeft(today)), cx, bigNumberY, paint);

            paint.setTypeface(light);
            paint.setTextSize(4.6f * u);
            canvas.drawText(MonthMath.label(today), cx, bigNumberY + 8f * u, paint);

            paint.setTextSize(3.4f * u);
            paint.setColor(MID_GREY);
            canvas.drawText(MonthMath.footer(today), cx, bigNumberY + 15f * u, paint);
        }
    }
}
