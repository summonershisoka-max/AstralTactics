# Astral Tactics

An original, offline-first Android team RPG prototype. It uses familiar turn-based combat conventions while keeping its setting, characters, names, UI, and assets original.

## Open and run in Unity

1. Install Unity 2022.3 LTS with Android Build Support, Android SDK & NDK Tools, and OpenJDK from Unity Hub.
2. Open this folder with Unity.
3. In the Unity menu, choose **Astral Tactics > Create Demo Scene**.
4. Open `Assets/Scenes/BattleDemo.unity` and press **Play**. The scene controller builds the battle interface at runtime.
5. To make an APK, choose **Astral Tactics > Build Android APK**. Unity writes it to `Build/Android/AstralTactics.apk`.

The combat rules are independent of Unity and have a small .NET check project in `Tests`.

## Test on Android without Unity

`AndroidApp` contains a small native Android edition of the same original combat prototype. GitHub Actions builds a debug APK on pushes to `main` or `feat/unity-android-prototype`.

The Android battle formation has three active heroes, one reserve support who automatically replaces the first hero knocked out, and a four-enemy line-up.

To download it, open the repository's **Actions** tab, choose **Build Android APK**, open the latest successful run, and download the `astral-tactics-debug-apk` artifact. Extract the ZIP on your phone and install the APK. Android may ask you to allow installs from your browser or file manager.
