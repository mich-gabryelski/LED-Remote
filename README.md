# LED Remote

A simple Android app that works as an infrared remote for RGB LED strips.

## Features

- Power on and off
- Brightness control (press and hold to repeat)
- Color selection
- FLASH, STROBE, FADE and SMOOTH effects
- Layout modeled on the common 24-key remote
- Pure black background for OLED screens

## Requirements

- Android 5.0 (API 21) or newer
- A phone with a built-in IR blaster
- An LED controller compatible with the standard 24-key remote (NEC, 38 kHz)

## Installation

1. Download the APK from the [latest release](../../releases/latest).
2. Open the downloaded file on your Android phone.
3. If prompted, allow your browser or file manager to install unknown apps.
4. Tap **Install**.

### Building from source

Open the project folder in Android Studio, wait for Gradle sync to finish and click **Run**.

## Usage

Point the phone's IR blaster at the controller's receiver and tap a button.

## Troubleshooting

- **"No IR transmitter" message:** your phone has no IR blaster, so the app cannot control the strip.

## Built with

Kotlin and the Android SDK (`ConsumerIrManager`).
