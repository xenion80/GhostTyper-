# GhostTyper

A Java-based Windows desktop utility that adds customizable sound effects to global keyboard input.

KeyboardFX listens for keyboard events globally and plays randomized sound effects for supported keys. It supports multiple dynamically discovered sound packs, volume control, concurrent audio playback, system-tray controls, and Windows startup.

The project was built primarily to explore Java concurrency, native keyboard event handling, audio processing, filesystem operations, and desktop application packaging.

---

## Features

- Global keyboard event detection using JNativeHook
- Custom keyboard sound effects
- Multiple sound packs
- Dynamic sound-pack discovery from folders
- Random sound selection from the active sound pack
- Enable / Disable functionality
- Windows system-tray integration
- Sound-pack switching from the system tray
- Volume control
- Asynchronous audio playback
- Controlled concurrent audio playback
- Semaphore-based audio limiting
- Automatic audio resource cleanup
- Windows startup support
- Windows application packaging using `jpackage`

---

## How It Works

The application follows an event-driven architecture:

```text
                  Keyboard Input
                        │
                        ▼
              JNativeHook Listener
                        │
                        ▼
                  Key Filtering
                        │
                        ▼
                Configuration Check
                        │
                        ▼
                 Active SoundPack
                        │
                        ▼
              Random Sound Selection
                        │
                        ▼
                   AudioPlayer
                        │
              ┌─────────┴─────────┐
              ▼                   ▼
       ExecutorService        Semaphore
              │                   │
              └─────────┬─────────┘
                        ▼
                   Audio Clip
                        │
                        ▼
                  Volume Control
                        │
                        ▼
                   Sound Output
```

---

# Technical Design

## 1. Global Keyboard Detection

KeyboardFX uses **JNativeHook** to receive keyboard events globally.

This means the application does not need to have focus to detect keyboard
input.

For every keyboard event, the application checks whether the key belongs to
the configured set of sound-producing keys.

Currently supported keys include:

- `A-Z`
- `0-9`
- `Space`
- `Enter`
- `Backspace`

Keys such as `Shift`, `Ctrl`, and `Alt` do not produce sound.

---

## 2. Concurrent Audio Playback

One of the main technical challenges was handling audio while the user is
typing rapidly.

A naive implementation could create a new thread for every keyboard event:

```text
Key Press
    ↓
Create Thread
    ↓
Play Sound
```

With rapid typing, this could create an unnecessary number of concurrent
tasks.

KeyboardFX instead uses Java's `ExecutorService`:

```text
Keyboard Event
      ↓
ExecutorService
      ↓
Worker Thread
      ↓
Audio Playback
```

The application uses a fixed-size thread pool to limit the number of
concurrent audio tasks.

---

## 3. Semaphore-Based Audio Limiting

The application also uses a `Semaphore` to control the maximum number of
sounds that can play simultaneously.

```text
Keyboard Events
      │
      ├── Sound 1 ──► Permit ──► Play
      ├── Sound 2 ──► Permit ──► Play
      ├── Sound 3 ──► Permit ──► Play
      ├── Sound 4 ──► Permit ──► Play
      │
      └── Sound 5 ──► No Permit ──► Ignored
```

This prevents a large number of overlapping sounds from consuming excessive
resources.

A permit is released when the audio clip finishes playing.

This was one of the main reasons for using concurrency primitives in the
project rather than simply creating threads manually.

---

## 4. Audio Playback

KeyboardFX uses the Java Sound API for audio playback.

The main audio components are:

- `AudioSystem`
- `AudioInputStream`
- `Clip`
- `FloatControl`
- `LineListener`

Audio clips are closed after playback finishes, and the corresponding audio
stream is also closed.

This prevents audio resources from remaining open unnecessarily.

---

## 5. Volume Control

KeyboardFX uses `FloatControl.MASTER_GAIN` when supported by the audio clip.

The configured volume is converted into the gain range supported by the
audio system:

```text
Configured Volume
       ↓
    0.0 - 1.0
       ↓
   MASTER_GAIN
       ↓
   Audio Clip
```

If the audio system does not support `MASTER_GAIN`, playback still proceeds
without applying custom volume control.

---

# Sound Packs

Sound effects are organized into folders.

Example:

```text
sounds/
├── Keyboard/
│   ├── sound1.wav
│   ├── sound2.wav
│   └── sound3.wav
│
├── Meme/
│   ├── sound1.wav
│   └── sound2.wav
│
└── Gaming/
    ├── sound1.wav
    └── sound2.wav
```

Each folder represents a `SoundPack`.

At startup, `SoundPackManager` scans the sounds directory and dynamically
loads available sound packs.

The active sound pack can then be changed from the system tray.

---

# System Tray

KeyboardFX runs primarily as a background application.

Instead of keeping a console window open, the application provides a Windows
system-tray menu.

Example:

```text
KeyboardFX
────────────────
Enable
Disable
────────────────
Sound Pack >
    Keyboard
    Meme
    Gaming
────────────────
Volume >
    25%
    50%
    75%
    100%
────────────────
Exit
```

The system tray allows the user to:

- Enable keyboard sounds
- Disable keyboard sounds
- Change the active sound pack
- Change the volume
- Exit the application

---

# Windows Startup

KeyboardFX can be configured to start automatically when Windows starts.

This allows the application to run as a background utility without requiring
manual startup.

---

# Project Structure

```text
KeyStrokes/
│
├── src/
│   ├── AudioPlayer.java
│   ├── Config.java
│   ├── KeyboardFX.java
│   ├── SoundPack.java
│   └── SoundPackManager.java
│
├── sounds/
│   ├── Keyboard/
│   ├── Meme/
│   └── Gaming/
│
├── lib/
│   └── jnativehook-2.2.2.jar
│
├── README.md
├── .gitignore
└── LICENSE
```

Build and packaging directories such as `out/`, `app/`, and `package/` are
not required in the source repository and should normally be excluded using
`.gitignore`.

---

# Requirements

## Development

- Windows
- Java JDK 25
- JNativeHook 2.2.2
- PowerShell or Command Prompt

## Packaging

The Windows application is packaged using Java `jpackage`.

Creating a Windows installer requires the WiX Toolset.

---

# Running From Source

Clone the repository:

```bash
git clone https://github.com/xenion80/GhostTyper-
cd KeyStrokes
```

Compile:

```powershell
javac -cp "lib\jnativehook-2.2.2.jar" -d out src\*.java
```

Run:

```powershell
java -cp "out;lib\jnativehook-2.2.2.jar" src.KeyboardFX
```

Make sure the `sounds` directory is available to the application.

---

# Adding a Sound Pack

Create a new directory inside `sounds`:

```text
sounds/
└── MyPack/
```

Add `.wav` files:

```text
sounds/
└── MyPack/
    ├── sound1.wav
    ├── sound2.wav
    └── sound3.wav
```

Restart KeyboardFX.

The new sound pack should automatically appear in the system-tray menu.

---

# Configuration

Application configuration is handled through the `Config` class.

Current configurable behavior includes:

- Whether keyboard sounds are enabled
- Volume
- Maximum simultaneous sounds
- Available sound packs

---

# Design Decisions

## Why `ExecutorService`?

Creating a new thread for every keyboard event is unnecessary and can become
expensive during rapid typing.

A fixed thread pool provides controlled asynchronous execution.

## Why `Semaphore`?

The thread pool controls how many tasks can execute concurrently, while the
semaphore explicitly controls how many audio clips are allowed to consume
audio playback slots at the same time.

This prevents excessive overlapping audio.

## Why `SoundPack`?

Instead of hardcoding every sound file into `AudioPlayer`, sounds are grouped
into independent packs.

This separates:

```text
Sound Pack Management
```

from:

```text
Audio Playback
```

and makes adding new packs possible without modifying the playback logic.

## Why a System Tray Application?

KeyboardFX is intended to run continuously in the background.

A system tray interface provides access to application controls without
requiring a visible application window.

---

# Known Limitations

- Currently designed primarily for Windows.
- Audio files are expected to be compatible with the Java Sound API.
- Volume control depends on `MASTER_GAIN` being supported by the audio clip.
- The number of simultaneously playing sounds is intentionally limited.
- Sound-pack availability depends on the files present in the `sounds`
  directory.

---

# Future Improvements

Possible future improvements include:

- Persistent user configuration
- Remembering the last selected sound pack
- Remembering the last volume level
- Custom key-to-sound mappings
- Per-key sound effects
- User-created sound-pack management
- More flexible volume control
- Application settings UI
- Automatic application updates

---

# Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application |
| JNativeHook | Global keyboard event detection |
| Java Sound API | Audio playback |
| ExecutorService | Asynchronous audio processing |
| Semaphore | Limiting concurrent audio |
| Java NIO | Filesystem operations |
| AWT SystemTray | Windows tray integration |
| jpackage | Windows application packaging |
| WiX Toolset | Windows installer generation |

---

# Learning Objectives

This project was built as a practical exploration of several Java concepts,
particularly areas that are difficult to understand through isolated examples.

The project provided practical experience with:

- Multithreading
- Thread pools
- Semaphores
- Event-driven programming
- Resource management
- File and directory processing
- Object-oriented design
- Java Sound API
- Native system interaction
- Desktop application development
- Application packaging and distribution

---

# License

This project is licensed under the MIT License.

See `LICENSE` for more information.

---

# Author

**Karan Sardar**

Built as a Java systems-oriented desktop project to explore concurrency,
audio processing, native keyboard hooks, and Windows application development.
