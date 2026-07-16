# Dynatrace Compose touch-freeze — minimal reproducer

A tiny Kotlin Multiplatform / Jetpack Compose app that freezes the main thread on every
touch/scroll ONLY because Dynatrace OneAgent Compose auto-instrumentation is enabled.

## What it shows
`App()` renders a small scrolling list plus 24 full-screen `alpha(0)` (invisible) layers,
each a 16-deep stack of Boxes. Nothing visual changes, but any touch overlaps ~hundreds of
layout nodes. With Dynatrace Compose instrumentation ON, the OneAgent walks that Compose
tree on every touch-DOWN and saturates the main thread for 300 ms-1 s per gesture.

## Config that causes it
`build.gradle.kts` applies `com.dynatrace.instrumentation` 8.341.1.1004 with Compose
auto-instrumentation at its default (ON). No real Dynatrace tenant is needed — the freeze is
caused at build time by the injected Compose hooks (beacon URL is a dummy).

## Build & run
Requires JDK 17 + Android SDK.
    JAVA_HOME=/path/to/jdk17 ./gradlew :composeApp:assembleDebug
    adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
Open the app and scroll. It stutters/freezes on each swipe.

## Prove it is Dynatrace (instruments, no guessing)
- `adb logcat -s DTSTALL` — main-thread watchdog prints peak stall ms + `dyn=true` +
  the Dynatrace frame on the stack (e.g. `TouchUserInteractionHandler.calculateLayoutPosition`).
- Main-thread CPU over a gesture (should jump from ~2 ms idle to 300 ms+):
    PID=$(adb shell pidof com.example.dtrepro)
    adb shell cat /proc/$PID/task/$PID/schedstat   # field 1 = ns on-CPU
- Synthetic gesture (no finger needed): `adb shell input swipe 540 1700 540 500 180`

## Control
Remove the `com.dynatrace.instrumentation` plugin + `dynatrace {}` block, rebuild → smooth,
no DTSTALL. That is the whole difference.
