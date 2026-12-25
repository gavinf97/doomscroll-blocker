# Ease Off

A small Android app that gets you off doomscrolling apps.

**[Download the APK](https://github.com/gavinf97/doomscroll-blocker/raw/main/dist/ease-off.apk)** (Android 8 or later)

| App | When you open it | After that |
| --- | --- | --- |
| YouTube, Chrome | Nothing | Prompt at 5 minutes, then every minute |
| Instagram, Facebook | 10-second "Do I have to?" pause | Prompt at 3 minutes, then every minute |
| Any app you add | 10-second pause | Prompt at 3 minutes, then every minute |

You can change the pause and the time limit for each app. Every pop-up has a joke picked for that app, plus two ways out: open Kindle, or exercise. Each pop-up suggests one of 24 short indoor moves, some with weights, and the Exercise button opens Google Health (the old Fitbit app).

## Install on a Samsung phone

1. Open the download link and install the file. If Samsung blocks it, turn off **Settings > Security and privacy > Auto Blocker**, install, then turn it back on.
2. Open Ease Off and follow its two steps. Android makes you tap **Allow restricted settings** in App info first, because the app didn't come from the Play Store.

## Privacy

Ease Off uses an accessibility service to learn which app is on screen. It doesn't request access to screen contents, and it has no internet permission. Settings and today's totals stay on the phone.

## How the timers work

- Leaving an app for under 5 minutes doesn't reset its timer.
- The pause shows again once you've been away for 30 seconds.
- Time stops counting while the screen is off or a pop-up is showing.

## Build

There is no Gradle and there are no dependencies. On Ubuntu 24.04:

```
sudo apt install default-jdk aapt apksigner zipalign dalvik-exchange libandroid-23-java
./build.sh
```

This also runs the timing tests. `test/device.sh` checks the finished APK on an emulator, and GitHub Actions runs it on every push.

Exercises live in [`Moves.java`](src/main/java/io/github/gavinf97/easeoff/Moves.java) and jokes in [`Jokes.java`](src/main/java/io/github/gavinf97/easeoff/Jokes.java). To add one, add a line.
