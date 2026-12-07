# Accessibility Manager

A clean-room Android implementation of the observed Accessibility Manager functionality.

- Lists installed and enabled accessibility services.
- Opens Android accessibility settings.
- Runs an optional foreground daemon.
- Uses device-protected storage in the boot receiver, so direct-boot broadcasts do not crash before the user unlocks the device.
- Keeps the UI independent from Shizuku and vendor-specific APIs.

The original APK was analyzed as a shipped artifact. This repository contains an independent implementation and does not include decompiled source or original assets.
