# ViPER4Android ClassicPlus

ClassicPlus is a community fork of [ViPER4Android Frontier](https://github.com/dungxnd/ViPER4Android-Frontier). It aims to pair Frontier's modern ViPERDSP engine and driver support with a compact, familiar control screen. The project keeps Frontier's effects and device features available while giving each effect a focused settings panel.

The app and its source are licensed under GPL-3.0. See [LICENSE](LICENSE) and the upstream project for attribution and driver details. ClassicPlus is not an official ViPER Acoustic or Frontier release.

## Project status

The ClassicPlus interface is under development. Its design groups established effects and newer controls, keeps a direct switch on each effect row, and opens detailed controls separately. A newer DSP does not by itself guarantee that sound will match another ViPER4Android build; audio behavior must be compared with matched settings on real devices.

## Effects and features

The app retains Frontier's available effect controls, including:

- Master limiter, playback gain, FET and multiband compressors, and LUFS targeting
- ViPER bass, bass mono, psychoacoustic bass, clarity, tube simulation, and AnalogX
- ViPER-DDC, spectrum extension, equalizer, dynamic EQ, and convolver
- Field and differential surround, stereo imager, headphone surround+, and reverberation
- Dynamic system, auditory protection, and speaker optimization
- AIDL and legacy HAL support, per-device profiles, presets, global and per-app modes

Exact support depends on the installed compatible driver and the device's audio stack.

## Build

Use JDK 21 and Android SDK Platform 37, then run:

```sh
./gradlew assembleDebug
```

The debug APK is written under `app/build/outputs/apk/debug/`. This build is for development and sideloading. It is not a signed production release.

## Install and driver

ClassicPlus uses application ID `com.skaymer.viper4android.classicplus`, separate from the upstream app package. It therefore installs as a separate app and does not update or replace an existing ViPER4Android installation. Both app frontends can still send settings to the same installed audio driver, so use one frontend at a time.

Install only a driver release documented as compatible with the Frontier/ClassicPlus app. Follow the driver's own instructions for Magisk, KernelSU, APatch, AIDL or HIDL. This repository does not install or flash a driver automatically.

## Contributing

Open an issue or pull request with a focused change and include the device, Android version, app version, driver variant, and steps to reproduce any audio or UI issue. Do not include private profiles, device identifiers, signing keys, or other personal data.
