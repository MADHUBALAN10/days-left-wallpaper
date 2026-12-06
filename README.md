# Days Left - Month Dots Live Wallpaper (Android)

A minimal **black-and-white live wallpaper** for Android.
Every day of the current month is a dot, and a big number shows how many days are left until the month ends.
It redraws itself automatically every day. No internet, no permissions, no animation, so it uses almost no battery.

<img src="preview.png" width="270" alt="Preview for 6 December 2026: 25 days left" />

| Dot | Meaning |
|-----|---------|
| ● solid white | day already passed |
| ◉ white with ring | today |
| ○ grey outline | day still to come |

---

## How it updates every day

```
                 ┌──────────────────────────────────────┐
                 │   DaysLeftWallpaperService (Service) │
                 │        └── DaysLeftEngine            │
                 └──────────────────┬───────────────────┘
                                    │ calls drawFrame()
        ┌───────────────────────────┼────────────────────────────┐
        │                           │                            │
 ① Wallpaper becomes        ② Midnight timer             ③ Android broadcast
    visible                    (Handler.postDelayed)        DATE_CHANGED /
 (unlock / home screen)        while screen is on           TIME_CHANGED /
                                                            TIMEZONE_CHANGED
        │                           │                            │
        └───────────────────────────┼────────────────────────────┘
                                    ▼
                    LocalDate.now()  →  MonthMath  →  Canvas
                    (today's date)     (maths/text)   (dots + text)
```

Why three triggers? Each one alone can miss:
- The timer pauses while the phone is in deep sleep.
- `DATE_CHANGED` is not always sent.
- So the wallpaper **also** redraws every time it becomes visible. Whenever you look at it, it shows today.

---

## Project structure

```
app/src/main/
├── AndroidManifest.xml              declares the wallpaper Service + launcher Activity
├── java/com/madhubalan/daysleft/
│   ├── DaysLeftWallpaperService.java   Engine: life cycle, timer, drawing on Canvas
│   ├── MonthMath.java                  pure Java date maths + text (no Android code)
│   └── MainActivity.java               opens the "set live wallpaper" preview
└── res/
    ├── xml/wallpaper.xml               name, description, thumbnail for the picker
    ├── drawable/                       vector icon + thumbnail
    └── values/strings.xml

app/src/test/java/.../MonthMathTest.java   JUnit tests (leap year, last day, midnight timer...)
```

---

## Download the APK (no Android Studio needed)

Every push to `main` runs [.github/workflows/build-apk.yml](.github/workflows/build-apk.yml) on GitHub Actions.
It runs the unit tests, builds the APK and puts `DaysLeft.apk` on this repo's **Releases** page.

## Build and install (Android Studio on Windows)

1. Open Android Studio, then **File → Open** and choose this folder. Wait for "Gradle sync" to finish.
   If it offers to upgrade the Android Gradle Plugin, you can accept.
2. On your phone: **Settings → About phone →** tap **Build number** 7 times. This turns on Developer options.
   Then **Settings → Developer options → USB debugging: ON**.
3. Connect the phone with a USB cable and allow the "USB debugging" prompt on the phone.
4. Pick your phone in the device list at the top and press **Run ▶**.
5. The preview screen opens. Tap **Set wallpaper**, then choose **Home and lock screens**.

To get an APK file instead, use **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.

## Run the tests

Right-click `MonthMathTest.java` and choose **Run 'MonthMathTest'**, or run `gradlew test` in the terminal.

---

## Learned from (inspiration only, no code copied)

| Repository | What I studied |
|------------|----------------|
| [meoyawn/CountdownWallpaper](https://github.com/meoyawn/CountdownWallpaper) (MPL-2.0) | Countdown live wallpaper in Kotlin: `onVisibilityChanged` + `lockCanvas` pattern |
| [flyingrub/Alea-Live-Wallpaper-Android](https://github.com/flyingrub/Alea-Live-Wallpaper-Android) (GPL-2.0) | A Java `WallpaperService` with a `Handler` loop and clean-up in `onDestroy` |
| [disruptorh/Life-Calendar-Wallpaper-Android](https://github.com/disruptorh/Life-Calendar-Wallpaper-Android) (Apache-2.0) | A different design: a *static* wallpaper bitmap re-set at midnight with `AlarmManager` |

## Ideas to extend
- Settings screen: choose Sunday or Monday as the first day of the week
- "Year mode": 365 dots, days left until 31 Dec
- Shift the drawing with `onOffsetsChanged` for launchers that scroll the wallpaper
