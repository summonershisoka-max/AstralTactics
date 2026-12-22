# Astral Tactics

An original, offline-first Android team RPG prototype. It uses familiar turn-based combat conventions while keeping its setting, characters, names, UI, and assets original.

## Open and run in Unity

1. Install Unity 2022.3 LTS with Android Build Support, Android SDK & NDK Tools, and OpenJDK from Unity Hub.
2. Open this folder with Unity.
3. In the Unity menu, choose **Astral Tactics > Create Demo Scene**.
4. Open `Assets/Scenes/BattleDemo.unity` and press **Play**. The scene controller builds the battle interface at runtime.
5. To make an APK, choose **Astral Tactics > Build Android APK**. Unity writes it to `Build/Android/AstralTactics.apk`.

The combat rules are independent of Unity and have a small .NET check project in `Tests`.
