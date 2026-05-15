# 🌿 Gandha-Siri — Sandalwood Farmer's Digital Guard

> Android App Development using Gen-AI | Natural Resources Track

---

## 📋 Project Overview
Gandha-Siri is a complete Android app that helps Karnataka sandalwood farmers:
- **Register & track** every tree with photo, GPS, and girth measurements
- **Generate unique Tree IDs** (format: GS-KA-2024-00001)
- **Estimate heartwood maturity** using a growth model
- **Panic Alert** — send simulated SMS to neighbours in danger
- **Legal Guide** — step-by-step Forest Department harvest procedure
- **AI Chatbot** — Gen-AI powered farming assistant

---

## 🛠️ Tech Stack
| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material Design 3 |
| Architecture | MVVM + Repository Pattern |
| Database | Room DB (offline-first) |
| DI | Hilt |
| Location | FusedLocationProviderClient |
| Camera | CameraX / Gallery Picker |
| Notifications | FCM + NotificationCompat |
| AI | Claude API (anthropic) |
| Maps | Google Maps SDK |
| Image Loading | Coil |

---

## 🚀 Setup Instructions (Step by Step for Beginners)

### Step 1: Install Android Studio
- Download from: https://developer.android.com/studio
- Install with default settings

### Step 2: Open the Project
1. Open Android Studio
2. Click **File → Open**
3. Select the **GandhaSiri** folder
4. Wait for Gradle sync to complete (~2-5 minutes)

### Step 3: Add your API Keys
Open `app/build.gradle.kts` and replace:
```kotlin
buildConfigField("String", "GEMINI_API_KEY", "\"YOUR_GEMINI_API_KEY_HERE\"")
manifestPlaceholders["MAPS_API_KEY"] = "YOUR_MAPS_API_KEY_HERE"
```

**Get a free Claude API key:** https://console.anthropic.com
**Get a free Maps API key:** https://console.cloud.google.com

### Step 4: Run the App
1. Connect your Android phone (USB debugging ON)
   OR use the built-in Emulator (AVD Manager)
2. Click the green **▶ Run** button in Android Studio
3. Select your device and click OK

---

## 📱 App Screens

| Screen | Description |
|---|---|
| Splash | Animated logo with tagline |
| Onboarding | 3-slide intro to the app |
| Home Dashboard | Farm summary + quick action cards |
| Tree List | All registered trees with girth progress bars |
| Tree Register | Photo + GPS + Girth entry form |
| Tree Detail | Full tree info + maturity + growth |
| Growth Tracker | Girth history bar chart |
| Maturity Calculator | Circular % dial + harvest year estimate |
| Security Checklist | Toggle-based farm security score |
| Panic Alert | Pulsing red button + contact management |
| Legal Guide | 7-step harvest procedure checklist |
| AI Chat | Gen-AI chatbot with quick questions |
| Tree Map | GPS coordinates list (+ Maps when key added) |
| Profile | Farmer stats + app info |

---

## 🎨 Colour Palette
| Name | Hex | Usage |
|---|---|---|
| Sandalwood Brown | `#4A2C0A` | Primary / Top bars |
| Warm Chestnut | `#7B4A1E` | Secondary / Buttons |
| Sandalwood Tan | `#C8864B` | Borders / Accents |
| Parchment Cream | `#FDF6EC` | Background |
| Forest Green | `#2E7D32` | Success / FAB |
| Heartwood Gold | `#D4A017` | Highlights / IDs |

---

## 🗂️ Project Structure
```
GandhaSiri/
├── app/src/main/java/com/gandhasiri/app/
│   ├── MainActivity.kt
│   ├── GandhaSiriApp.kt
│   ├── data/
│   │   ├── local/
│   │   │   ├── GandhaSiriDatabase.kt
│   │   │   ├── dao/Daos.kt
│   │   │   └── entities/Entities.kt
│   │   └── repository/GandhaSiriRepository.kt
│   ├── viewmodel/GandhaSiriViewModel.kt
│   ├── ui/
│   │   ├── theme/Theme.kt, Typography.kt
│   │   └── screens/
│   │       ├── SplashOnboarding.kt
│   │       ├── HomeScreen.kt
│   │       ├── TreeScreens.kt
│   │       ├── DetailScreens.kt
│   │       ├── SecurityScreens.kt
│   │       └── OtherScreens.kt
│   ├── navigation/NavGraph.kt, NavRoutes.kt
│   └── utils/AppModule.kt
├── app/src/main/res/
│   ├── values/colors.xml, themes.xml
│   └── xml/file_paths.xml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml
```

---

## ✅ Success Criteria Checklist
- [x] Unique Tree ID generated (GS-KA-YYYY-NNNNN)
- [x] Security Alert with simulated SMS + notification
- [x] Sandalwood colour palette applied throughout
- [x] Growth graph with girth history
- [x] Heartwood maturity calculator
- [x] Offline Room DB for all tree data
- [x] Legal Harvest Guide (7 steps)
- [x] Gen-AI chatbot integration
- [x] Panic Button with pulsing animation
- [x] MVVM architecture

---

## 📞 Need Help?
If you get build errors:
1. Check that Java 17 is installed
2. Run **File → Invalidate Caches → Restart**
3. Make sure internet is available for first Gradle sync

---

*Built for Karnataka's Green Gold 🌿 — Protecting Sandalwood Farmers*
