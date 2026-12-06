# Visa Agent — native builds (FreeMilk theme)

Same app, same screens, same logic as https://snbwallet365-ops.github.io/teamily/
Three targets: iOS (SwiftUI), Android (Compose), Web (PWA).

## 1. Screens in the existing app (nothing removed)

| # | Screen | Contents | Actions |
|---|--------|----------|---------|
| 1 | Chats | chat list, unread badge, last message, hero stats | open chat, new chat |
| 2 | Chat sheet | messages, typing state, quick replies, composer | send, close |
| 3 | Agents | 10 visa specialists, skills chips | chat, edit, delete, add |
| 4 | Teams | 3 case teams, member avatars | open team chat, edit, add |
| 5 | Automations | 3 schedules with switches | toggle, run now, edit, add |
| 6 | Discover | catalogue + try agents | adopt, search |
| 7 | Memory | applicant facts | add, edit, delete |
| 8 | Artifacts | saved outputs grid | open, delete |
| 9 | Studio | preview, GitHub, Vercel, AI build plan | connect, push, redeploy, generate |
| 10 | Settings | AI provider, key, model, theme, export, reset | save, clear, export |

## 2. Structure

```
teamily/
  index.html                     web + PWA (FreeMilk theme)
  manifest.webmanifest, sw.js
  ios-nativo/VisaAgent/
    project.yml                  XcodeGen spec
    Sources/App.swift
    Sources/Theme.swift          FreeMilk palette
    Sources/Models/{Models,Store,Seed}.swift
    Sources/Views/{RootView,ChatsView,AgentsView,WorkViews,SettingsView,StudioView}.swift
    Sources/Resources/Assets.xcassets
  android/
    settings.gradle.kts, build.gradle.kts, gradle.properties
    app/build.gradle.kts
    app/src/main/AndroidManifest.xml
    app/src/main/java/com/visamotion/visaagent/
      MainActivity.kt
      data/{Models,Store}.kt
      ui/{Theme,App,Screens,Studio}.kt
```

## 3. iOS

```bash
brew install xcodegen
cd ios-nativo/VisaAgent
xcodegen generate
open VisaAgent.xcodeproj      # set your team, run on device
```
Archive for App Store: Product > Archive > Distribute App. Needs a paid Apple Developer account.
Persistence: JSON in Application Support. Keys stay on device.

## 4. Android

```bash
cd android
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew bundleRelease        # AAB for Play Store
```
Open in Android Studio: File > Open > android/
Persistence: DataStore Preferences (JSON). Release signing: add a keystore and signingConfig.

## 5. Web

Already live on GitHub Pages. Vercel or Cloudflare Pages: import the repo, build command empty,
output directory `/`, done.

## 6. Theme tokens (FreeMilk)

canvas #FFFBF2 · surface #FFFFFF · surface2 #F3EFE8 · ink #111111 · dim #6B6560 · line #EAE3D8
primary button #111 on white text, pill · success #2FB457 · accents #8ECBF5 / #A8E6B0 / #FFD9B3
card radius 24, shadow 0 12px 40px rgba(17,17,17,0.08), frosted sheets 70% white + blur.

## 7. Honest status

The Swift and Kotlin sources are complete and wired, but this machine has no Xcode or Android SDK,
so they are not compiled here. Open them on a Mac / in Android Studio and build; expect small
warning-level fixes on first build. The web target is built, tested and live.
