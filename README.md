# Wi-Fi Awake

A small Android app that stops the phone's Wi-Fi chip from falling asleep.

## Why it exists

On one Pixel 8 Pro, Wi-Fi died a few minutes after a restart and only came back after the next one.
The phone's log showed that the Wi-Fi chip naps after about 0.4 seconds without traffic, and that
sometimes it did not wake up again.

## What it does

- Sends a tiny message (a ping) to your own router five times a second, so the chip never naps.
- Starts by itself after every restart, even before the phone is unlocked.
- Has one switch to turn it on or off. It is on from the first start.
- Sends nothing to the internet and collects no data.

## Good to know

- This is a way around the problem, not a repair. It cannot help if the chip itself is broken.
- It keeps the phone from sleeping deeply while it is on Wi-Fi, so it uses extra battery.
- It has been tested on one Pixel 8 Pro with Android 17, and only for a short time so far.
- It needs Android 14 or newer, and a router with an IPv4 address.

## Install

1. Download the `.apk` file from the [latest release](https://github.com/Kassan424kh/wifi-awake/releases/latest) on your phone.
2. Open it and allow the installation.
3. Open the app once. From then on it starts by itself.

## Build it yourself

You need the Android SDK and a JDK, for example the one that comes with Android Studio.

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Licence

[MIT](LICENSE)
