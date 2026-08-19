

## Version 1 — Global Keyboard Detection

### Added

- Initial Java application.
- Global keyboard event detection using JNativeHook.
- Detection of keyboard input outside the application window.
- Console output for detected keys.
- **ESC** key used to terminate the application.

### Concepts Learned

- Native keyboard hooks
- Event listeners
- Java interfaces
- Exception handling

---

## Version 2 — Basic Audio Playback

### Added

- Integrated Java Sound **API**.
- Added **WAV** audio playback.
- Connected keyboard events to sound playback.
- Created the `AudioPlayer` class.

### Concepts Learned

- `AudioSystem`
- `AudioInputStream`
- `Clip`
- Basic resource management

---

## Version 3 — Asynchronous Audio

### Added

- Moved audio playback to background threads.
- Prevented audio playback from blocking keyboard event handling.

### Concepts Learned

- Threads
- Concurrent execution
- Background tasks

---

## Version 4 — Semaphore-Based Audio Control

### Added

- Introduced `ExecutorService`.
- Added a fixed-size thread pool.
- Added `Semaphore` to limit simultaneous audio playback.
- Prevented excessive overlapping sounds during rapid typing.

### Concepts Learned

- Thread pools
- Semaphores
- Concurrency control
- Resource limiting

### Architecture

```text
### Keyboard Event
      ↓
ExecutorService
      ↓
Semaphore
      ↓
### Audio Clip
````

---

## Version 5 — Keyboard Filtering

### Added

- Added filtering for keys that should produce sounds.
- Alphabetic keys produce sounds.
- Number keys produce sounds.
- Space, Enter, and Backspace produce sounds.
- Modifier keys such as Shift do not produce sounds.

### Improved

- Prevented unwanted sound effects from modifier keys.
- Improved keyboard event handling.

---

## Version 6 — Improved Key Detection

### Added

- Reworked key filtering logic.
- Replaced problematic key-code range conditions with explicit key checks.
- Added diagnostic output for key codes during debugging.

### Fixed

- Incorrect logical conditions involving key-code ranges.
- Unwanted sound playback from unsupported keys.

---

## Version 7 — Randomized Sound Effects

### Added

- Added multiple sound effects.
- Randomly selected a sound whenever a supported key was pressed.
- Removed dependency on a single hardcoded sound.

### Concepts Learned

- `Random`
- Arrays
- Random selection

---

## Version 8 — Configuration

### Added

- Introduced the `Config` class.
- Centralized application configuration.
- Added enable/disable state.
- Added maximum simultaneous sound configuration.
- Added configurable volume.

### Improved

- Reduced hardcoded configuration values.
- Separated configuration from application logic.

---

## Version 9 — System Tray Integration

### Added

- Added Windows system-tray support.
- Added tray icon.
- Added Enable option.
- Added Disable option.
- Added Exit option.

### Improved

- KeyboardFX can now run as a background utility.
- Reduced dependence on the console for application control.

---

## Version 10 — Audio Volume Control

### Added

- Added audio volume control using `FloatControl`.
- Added support for `MASTER_GAIN`.
- Added configurable volume values.
- Added fallback behavior when `MASTER_GAIN` is unavailable.

### Improved

- Audio playback now respects the configured volume.

---

## Version 11 — Sound Pack System

### Added

- Introduced the `SoundPack` class.
- Introduced `SoundPackManager`.
- Added filesystem-based sound-pack discovery.
- Sound packs are represented by folders.
- Removed the need to hardcode individual sound files.

### Example

```text sounds/ ├── Keyboard/ ├── Meme/ └── Gaming/ ```

### Concepts Learned

- Object-oriented design
- Java **NIO**
- Filesystem traversal
- Collections

---

## Version 12 — Dynamic Sound Pack Selection

### Added

- Added dynamic sound-pack selection.
- Added Sound Pack submenu to the system tray.
- Users can switch sound packs without restarting the application.

### Architecture

```text
SoundPackManager
       ↓
List<SoundPack>
       ↓
### System Tray
       ↓
Selected SoundPack
       ↓
AudioPlayer
```

---

## Version 13 — Audio Resource Management

### Improved

- Added `LineListener`-based cleanup.
- Audio clips are closed after playback.
- Audio input streams are closed after playback.
- Semaphore permits are released when playback finishes.
- Added cleanup during application shutdown.

### Goal

Prevent audio resources and concurrency permits from being left in an invalid state.

---

## Version 14 — Windows Startup

### Added

- Configured KeyboardFX to start automatically with Windows.
- Added Windows Startup shortcut.
- Changed background execution to use `javaw`.
- KeyboardFX can now run as a background utility after Windows login.

---

## Version 15 — Application Packaging

### Added

- Created a standalone application image using `jpackage`.
- Packaged the Java runtime with the application.
- Included required JNativeHook dependencies.
- Included sound-pack resources.
- Tested the packaged application independently of the development environment.

### Result

```text KeyboardFX/ ├── KeyboardFX.exe ├── runtime/ └── application resources ```

---

## Version 16 — Windows Installer

### Added

- Added Windows `.exe` installer generation.
- Integrated WiX Toolset with `jpackage`.
- Added Start Menu integration.
- Added desktop shortcut option.
- Prepared KeyboardFX for distribution outside the development environment.

### Result

```text KeyboardFX-1.0.0.exe ```

---

# Development Progress

KeyboardFX evolved incrementally from a simple keyboard-event experiment into a packaged Windows desktop utility.

```text
### Global Keyboard Hook
        ↓
### Audio Playback
        ↓
### Asynchronous Audio
        ↓
Semaphore
        ↓
### Key Filtering
        ↓
### Random Sounds
        ↓
Configuration
        ↓
### System Tray
        ↓
### Volume Control
        ↓
### Sound Packs
        ↓
### Dynamic Pack Switching
        ↓
### Resource Management
        ↓
### Windows Startup
        ↓
### Application Packaging
        ↓
### Windows Installer
```

---

# Current Version

## Version 16 — Windows Installer

Current functionality includes:

- Global keyboard detection
- Custom keyboard sound effects
- Randomized audio playback
- Concurrent audio processing
- Semaphore-based audio limiting
- Volume control
- Multiple sound packs
- Dynamic sound-pack switching
- System-tray controls
- Enable/Disable functionality
- Windows startup
- Standalone application packaging
- Windows installer

---

# Future Development

Potential future versions:

## Version 17 — Persistent Configuration

Possible additions:

- Save volume between launches.
- Remember the last selected sound pack.
- Remember enabled/disabled state.

## Version 18 — Advanced Key Mapping

Possible additions:

- Assign different sounds to individual keys.
- Custom key-to-sound mappings.
- User-defined keyboard profiles.

## Version 19 — Sound Pack Management

Possible additions:

- Create sound packs from the application.
- Import/export sound packs.
- Delete or rename sound packs.
- Sound-pack metadata.

## Version 20 — Application UI

Possible additions:

- Dedicated settings window.
- Visual volume slider.
- Sound-pack browser.
- Keyboard mapping interface.
- Application statistics.

---
