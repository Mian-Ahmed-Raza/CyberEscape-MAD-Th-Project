# CyberEscape 🛡️

**CyberEscape** is an offline-first Android application that teaches cybersecurity through short learning lessons, interactive missions, quizzes, and gamified challenges. It is designed to make cybersecurity awareness more engaging by combining education with an escape-room-style experience.

## Features

The application is organized into six core modules:

1. **User Authentication & Account Management** – Register, log in, and manage a local user account.
2. **Cybersecurity Learning Hub** – Learn essential cybersecurity concepts through structured lessons.
3. **Cybersecurity Mission Center** – Complete interactive scenarios based on common cyber threats.
4. **Cyber Challenges & Quizzes** – Test your knowledge with quizzes and daily challenges.
5. **Rewards & Gamification** – Earn XP, level up, maintain progress, and unlock badges.
6. **Leaderboard & User Profile** – View personal progress and compare scores with users registered on the same device.

### Included learning topics

- Introduction to Cybersecurity
- Password Security & Hygiene
- Phishing Attack Identification
- Social Engineering Awareness
- Safe Internet Browsing
- Online Privacy & Data Protection

### Interactive missions

- The Phishing Trap
- Password Vault
- Suspicious Website
- Social Engineering
- Secure the System

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Android application logic |
| XML | User interface layouts |
| SQLite | Local database and progress storage |
| Android SDK | Native Android development |
| RecyclerView | Displaying lists of lessons, missions, and other content |
| Material Components | UI components and styling |

## Project Highlights

- **Offline-first:** Core learning and gameplay data is stored locally.
- **Local data storage:** SQLite manages user accounts, lessons, missions, quiz results, rewards, and progress.
- **Gamified learning:** XP, levels, badges, streaks, and daily challenges encourage continued learning.
- **Device-based leaderboard:** Rankings are based on users registered locally on the same device; there is no online multiplayer or cloud leaderboard.
- **Native Android development:** Built with Java and XML.

## Requirements

- Android Studio
- Android SDK Platform 37
- Java 11-compatible development environment
- Android device or emulator running **Android 6.0 (API 23) or higher**

## Getting Started

1. Clone this repository:

   ```bash
   git clone https://github.com/Mian-Ahmed-Raza/CyberEscape-MAD-Th-Project.git
   ```

2. Open **Android Studio**.
3. Select **Open** and choose the cloned `CyberEscape-MAD-Th-Project` folder.
4. Allow Gradle to sync and install any required Android SDK components.
5. Start an Android emulator or connect an Android device with USB debugging enabled.
6. Click **Run** to build and launch the application.

The Android application is located in the `app/` module.

## Application Configuration

| Setting | Value |
|---|---|
| Application ID | `com.example.cyberescapemadthproject` |
| Minimum SDK | API 23 (Android 6.0) |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Java compatibility | Java 11 |
| Version | 1.0 |

## Project Structure

The project follows a native Android application structure, with code and resources organized under the `app/src/main/` directory.

- `java/` – Activities, fragments, adapters, models, database helpers, and utility classes.
- `res/layout/` – XML layouts for application screens and components.
- `res/drawable/` – Drawable resources used by the interface.
- `res/values/` – Colors, strings, themes, and other shared resources.
- `AndroidManifest.xml` – Application components and configuration.

## Academic Project

CyberEscape was developed as a **Mobile Application Development (MAD) semester project** using native Android development.

### Team

- Hasnain Abbas
- Ahmed Raza
- Rabia Rasheed

---

**Note:** CyberEscape is an educational project intended to improve cybersecurity awareness. Its scenarios are for learning and practice, not for conducting real cyberattacks.
