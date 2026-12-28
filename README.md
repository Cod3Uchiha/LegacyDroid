# LegacyDroid

A native Android interface-replacement prototype by **Cod3uchiha**.

LegacyDroid provides selectable classic Android interface profiles on modern Android 12+ devices without root.

## Profiles
- Android 4.4 KitKat
- Android 5.0 Lollipop
- Android 6.0 Marshmallow
- Android 8.0 Oreo

## Prototype capabilities
- Profile selection
- User-approved overlay service
- Notification-listener integration (explicit user permission required)
- Custom notification panel prototype
- Three-button navigation overlay
- Accessibility-based Back, Home and Recents actions

## Platform limitations
This is an interface overlay, not a virtual machine or a replacement Android operating system. Ordinary applications cannot replace privileged SystemUI, intercept every status-bar gesture, or fully own the system navigation bar. Some Quick Settings operations are restricted by Android. Notification access and accessibility access must be enabled manually by the device owner.

## Build
Open the project in Android Studio, sync Gradle, and build the `app` debug variant.

- Minimum SDK: 31 (Android 12)
- Compile SDK: 35
- Language: Kotlin
- Application ID: `com.cod3uchiha.legacydroid`
