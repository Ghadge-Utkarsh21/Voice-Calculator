# 🎙️ Voice-Calculator

### An Accessible Talking Calculator for Blind and Visually Impaired People

Voice-Calculator is an accessibility-focused Android application designed to help blind and visually impaired individuals perform mathematical calculations independently using voice commands and audio feedback. The project aims to make everyday calculations easier through speech interaction, spoken results, and an accessible user interface.

---

## 📌 1. Project Overview

Traditional calculator applications mainly depend on visual interaction, making them difficult to use for people with visual impairments.

**Voice-Calculator** aims to solve this problem by providing a voice-based calculation experience. Users will be able to interact with the calculator through speech and receive audio confirmation of their mathematical operations and results.

The main goal is to promote digital accessibility and provide visually impaired users with a simple, convenient, and independent way to perform calculations.

**Project Type:** Android Application  
**Project Category:** Accessibility / Assistive Technology  
**Target Users:** Blind and Visually Impaired People  
**Repository:** [Voice-Calculator](https://github.com/Ghadge-Utkarsh21/Voice-Calculator)

---

## 🎯 2. Project Objectives

- Develop an accessible calculator for blind and visually impaired users.
- Enable mathematical calculations through voice commands.
- Provide audio feedback for entered numbers and calculation results.
- Support basic and scientific mathematical operations.
- Make the application easy to navigate using accessibility features.
- Reduce dependency on visual interaction.
- Improve digital independence for visually impaired individuals.

---

## ✨ 3. Key Features

The following features describe the project's intended functionality. Features still under development should be marked complete only after implementation and testing.

### 🗣️ Voice Interaction
- Voice-based mathematical input.
- Speech recognition for calculation commands.
- Spoken confirmation of entered numbers and operations.
- Audio announcement of calculation results.

### 🔢 Basic Calculator
- Addition (+)
- Subtraction (-)
- Multiplication (×)
- Division (÷)
- Percentage (%)
- Decimal calculations.
- Clear and delete operations.

### 🔬 Scientific Calculator
- Square and square root.
- Cube and cube root.
- Power and exponent calculations.
- Sine, cosine, and tangent.
- Logarithmic functions.
- Factorial calculations.
- Pi and other mathematical constants.

### 🔊 Audio Accessibility
- Text-to-Speech (TTS) feedback.
- Spoken mathematical expressions.
- Spoken calculation results.
- Adjustable speech speed.
- Repeat and stop speech controls.

### ♿ Accessibility
- Large and easy-to-use buttons.
- High-contrast interface.
- Screen reader compatibility.
- Android TalkBack support.
- Simple and user-friendly navigation.

---

## 🛠️ 4. Technologies and Development Environment

The project uses an Android Gradle project structure.

| Technology / Tool | Purpose |
|---|---|
| Android Studio | Android application development |
| Android SDK | Android development environment |
| Gradle | Project build automation |
| Kotlin / Java | Application programming language (confirm actual source language) |
| Git | Version control |
| GitHub | Source code management |

Additional technologies and libraries should be documented here as they are integrated into the application.

---

## 📂 5. Project Structure

The repository follows an Android Gradle project structure.

```text
Voice-Calculator/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   └── Application source code and resources
│   │   │
│   │   └── test/
│   │       └── Unit tests
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
│   └── Gradle wrapper configuration
│
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
│
└── README.md
```

### Important Files

- **app/** – Contains the Android application module.
- **app/src/main/** – Contains the main application source code and resources.
- **app/src/test/** – Contains unit tests.
- **app/build.gradle.kts** – Application module build configuration.
- **build.gradle.kts** – Root-level Gradle configuration.
- **settings.gradle.kts** – Defines project modules and settings.
- **gradle.properties** – Contains Gradle configuration properties.
- **gradlew / gradlew.bat** – Gradle wrapper scripts.
- **README.md** – Project documentation.

Note: `.gradle/`, `build/`, and `local.properties` are generated or machine-specific files. They generally should not be committed to Git. Use `.gitignore` to exclude them.

---

## 🚀 6. Installation and Setup

Follow these steps to set up the project on your computer.

### Prerequisites

Before starting, install:

1. Android Studio.
2. Android SDK and required build tools.
3. Git.
4. Android Emulator or a physical Android device.
5. A compatible JDK (use the version required by the project's Gradle configuration).

### Step 1: Clone the Repository

Open your terminal and execute:

```bash
git clone https://github.com/Ghadge-Utkarsh21/Voice-Calculator.git
```

### Step 2: Open the Project

1. Open Android Studio.
2. Select **Open an Existing Project**.
3. Navigate to the downloaded `Voice-Calculator` folder.
4. Select the project root directory.
5. Wait for Gradle synchronization to complete.

### Step 3: Configure Android SDK

Make sure the required Android SDK components are installed.

Android Studio can create or update the local SDK configuration automatically.

### Step 4: Run the Application

1. Connect your Android device or launch an emulator.
2. Enable USB debugging if using a physical device.
3. Select your target device in Android Studio.
4. Click the **Run ▶** button.
5. Wait for the application to build and launch.

---

## ⚙️ 7. Build the APK

You can build the Android application using the Gradle wrapper.

**For Windows:**

```powershell
.\gradlew.bat assembleDebug
```

**For macOS / Linux:**

```bash
./gradlew assembleDebug
```

After a successful build, the debug APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

You can install this APK on a compatible Android device for testing.

---

## 🧪 8. Testing

Testing is important to ensure that the calculator works correctly and is accessible to visually impaired users.

The following areas should be tested:

- Mathematical calculation accuracy.
- Voice command recognition.
- Text-to-Speech output.
- Basic and scientific calculations.
- Error handling.
- TalkBack compatibility.
- Accessibility navigation.
- Large buttons and text visibility.
- Performance on Android devices.

To run available unit tests using Windows:

```powershell
.\gradlew.bat test
```

Testing results should be updated as the project develops.

---

## ♿ 9. Accessibility and Social Impact

Accessibility is the main focus of this project.

Many visually impaired individuals face difficulties while using traditional calculator applications because they depend heavily on visual buttons and displays.

Voice-Calculator aims to provide an alternative through:

- Voice-based interaction.
- Spoken calculation results.
- Screen reader-friendly controls.
- Easy navigation.
- Accessible design.

The project aims to encourage independence, improve accessibility, and make everyday digital tools more inclusive.

---

## 🔮 10. Future Enhancements

The following improvements can be added in future versions:

- Multilingual voice support.
- More advanced scientific calculations.
- Improved natural-language voice commands.
- Calculation history with audio navigation.
- Customizable voice settings.
- Multiple high-contrast themes.
- Haptic feedback.
- Improved offline speech support where available.
- More comprehensive accessibility testing.

---

## 👨‍💻 11. Development and GitHub Workflow

This project is maintained using Git and GitHub for source code management.

Clone the repository:

```bash
git clone https://github.com/Ghadge-Utkarsh21/Voice-Calculator.git
```

Switch to the main branch:

```bash
git switch main
```

Create a feature branch:

```bash
git switch -c feature-name
```

Add and commit your changes:

```bash
git add .
git commit -m "Add new calculator feature"
```

Push your branch:

```bash
git push -u origin feature-name
```

After testing, create a Pull Request to merge your changes into the appropriate project branch.

---

## 🤝 12. Contributing

Contributions, suggestions, and improvements are welcome.

To contribute:

1. Fork this repository.
2. Clone your fork.
3. Create a new feature branch.
4. Implement your changes.
5. Test your changes.
6. Commit and push your code.
7. Submit a Pull Request.

Please ensure that contributions maintain the project's accessibility and usability goals.

---

## 👨‍🎓 13. Author

**Utkarsh Ghadge**

Project Creator and Developer

GitHub: [@Ghadge-Utkarsh21](https://github.com/Ghadge-Utkarsh21)

Project: [Voice-Calculator](https://github.com/Ghadge-Utkarsh21/Voice-Calculator)

---

## 📜 14. License

No open-source license has been specified yet. A license can be added when the project owner decides how the source code may be used, modified, and distributed.

---

## ❤️ 15. Final Note

Voice-Calculator is an initiative toward making technology more accessible and inclusive.

**Our goal is simple: Make calculations easier for everyone, regardless of visual ability.**

*Technology should empower everyone, not create barriers.*
