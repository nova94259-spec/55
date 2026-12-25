# NEXUS AI - Android source project

A futuristic, animated, pseudo-3D electrical waveform avatar built with native Android Canvas and Kotlin. No external graphics libraries or assets required.

## Build
Open this folder in Android Studio, let Gradle sync, then Build > Build APK(s). Requires Android SDK 35, Gradle/Android plugin 8.7.3 and Kotlin 2.0.21. Minimum Android 8 (API 26).

## Included
- Animated perspective-projected energy sphere, orbiting HUD rings, luminous particles, oscillating waveforms.
- Persian command entry and optional system voice recognition (availability/offline behavior depends on the device's speech service).
- Spoken responses using Android TextToSpeech (Persian voice depends on installed TTS engine).
- Flashlight toggle (camera permission), settings, camera, dialer (never places calls automatically), volume, alarms, maps, browser.
- API endpoint and key configuration screen. HTTPS OpenAI-compatible chat completions API calls are implemented for unmatched local commands. Configure full HTTPS endpoint, key and model ID. Provider compatibility is not guaranteed. The saved values are local app preferences, not hardened encrypted secret storage. Never store production secrets in a distributed APK; use a secure backend.

## Important limitations
This is a functional source prototype, not a compiled/tested APK, not a full autonomous AI agent. Android permissions and OS protections prevent unrestricted phone control. No accessibility automation, root, background surveillance, or unrestricted device actions are implemented. Visual is simulated 3D projected onto a 2D Canvas, not a 3D mesh renderer. Some Android versions may require adjustments to system intent handling.

## API key safety
No supplied key is embedded in this repository. If a real key was shared in a chat, revoke/rotate it at the provider before use.

## AI integration
Configure the full Chat Completions endpoint URL, model identifier, and API key in the app. Commands not recognized by the local engine are sent to the configured provider via HTTPS. The API reply is text only; it does not trigger phone actions. No provider is preconfigured.
