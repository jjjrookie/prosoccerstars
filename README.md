# Soccer Strike 3D

**Soccer Strike 3D** is an offline, local-multiplayer 3D tabletop soccer game for Android built natively with **Kotlin**, **Jetpack Compose**, **OpenGL ES 3.0**, **Jetpack DataStore**, and a deterministic **120 Hz fixed-timestep physics engine**.

## Features

- **Real 3D Rendering (OpenGL ES 3.0):** Procedural stadium turf with crisp pitch markings, beveled 3D soccer discs with customizable patterns, geodesic 3D soccer ball with rolling kinematics, tubular goalposts & translucent nets, soft ground shadows, dynamic camera framing, and 3D collision/confetti particles.
- **5 Distinct 3D Arenas:** Sunny Park, Neon Stadium, Beach Arena, Sunset Stadium, and Frost Arena.
- **5 Game Modes:** Quick Match, Local 2-Player, Custom Match (score, duration, turn timer, 3v3–5v5 discs, ball speed, physics intensity, golden goal, undo), Practice Mode, and a 6-step Interactive Tutorial.
- **7 Tactical Formations:** 2-2-1, 1-3-1, 3-1-1, 2-1-2, 1-2-2, 2-3, and 3-2 with live mini-pitch previews.
- **Offline Audio, Haptics & Persistence:** Original procedural PCM WAV sound effects via `SoundPool`, optional haptic feedback, full team/ball customization, settings, and career statistics stored locally via DataStore.

## Architecture

- `com.example.core` — `GameEngine`, `GameState`, `GameConfig`, `GameViewModel`
- `com.example.physics` — `PhysicsWorld`, `PhysicsBody`, `CollisionDetector`, `CollisionResolver`, `PhysicsConstants`
- `com.example.rendering` — `Renderer3D`, `Camera3D`, `ShaderManager`, `MeshFactory`, `ParticleSystem`, `ArenaGLSurfaceView`
- `com.example.gameplay` — `FormationManager`, `GoalDetector`, `MatchRules`, `TurnManager`, `ShotController`, `TutorialManager`
- `com.example.entities` — `Arena`, `TeamStyle`, `GameEntities`
- `com.example.audio` — `SoundSynthesizer`, `AudioManager`, `HapticManager`
- `com.example.data` — `PreferencesRepository`, `StatisticsRepository`
- `com.example.ui` — `MainMenuScreen`, `MatchSetupScreen`, `StadiumSelectScreen`, `GameHUD`, `PauseMenu`, `SettingsScreen`, `CustomizationScreen`, `StatisticsScreen`, `Components`

## Build & Test Instructions

- **Compile Debug APK:** `gradle assembleDebug` (outputs to `app/build/outputs/apk/debug/app-debug.apk`)
- **Run Unit & Robolectric Tests:** `gradle :app:testDebugUnitTest`
- **Open in Android Studio:** Open the root project folder and run the `app` configuration on any Android device or emulator (API 24+, OpenGL ES 3.0).
