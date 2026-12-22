using System.IO;
using AstralTactics.Combat;
using UnityEditor;
using UnityEditor.Build.Reporting;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace AstralTactics.EditorTools
{
    public static class BattleProjectSetup
    {
        private const string ScenePath = "Assets/Scenes/BattleDemo.unity";
        private const string ApkPath = "Build/Android/AstralTactics.apk";

        [MenuItem("Astral Tactics/Create Demo Scene")]
        public static void CreateDemoScene()
        {
            Directory.CreateDirectory("Assets/Scenes");
            var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
            new GameObject("Battle Demo").AddComponent<BattleDemoController>();

            if (!EditorSceneManager.SaveScene(scene, ScenePath))
                throw new IOException("Could not save the demo scene to " + ScenePath);

            EditorBuildSettings.scenes = new[]
            {
                new EditorBuildSettingsScene(ScenePath, true)
            };
            PlayerSettings.applicationIdentifier = "com.astraltactics.prototype";
            PlayerSettings.defaultInterfaceOrientation = UIOrientation.Portrait;

            AssetDatabase.Refresh();
            Debug.Log("Demo scene created and added to the build settings.");
        }

        [MenuItem("Astral Tactics/Build Android APK")]
        public static void BuildAndroidApk()
        {
            if (!File.Exists(ScenePath))
            {
                Debug.LogError("Create the demo scene first: Astral Tactics > Create Demo Scene.");
                return;
            }

            Directory.CreateDirectory(Path.GetDirectoryName(ApkPath));
            var options = new BuildPlayerOptions
            {
                scenes = new[] { ScenePath },
                locationPathName = ApkPath,
                target = BuildTarget.Android,
                options = BuildOptions.None
            };

            var report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != BuildResult.Succeeded)
            {
                Debug.LogError("Android build failed: " + report.summary.result + ". Check the Unity Console for details.");
                return;
            }

            Debug.Log("APK created at " + ApkPath);
        }
    }
}
