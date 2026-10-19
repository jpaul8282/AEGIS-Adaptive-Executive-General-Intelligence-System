# 🛡️ AEGIS — Adaptive Executive & General Intelligence System

<div align="center">

![AEGIS Hero Banner](assets/hero_banner.jpg)

### **Next-Generation Security-First Executive AI Assistant & Multi-Domain Neural Core**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Gemini](https://img.shields.io/badge/AI-Gemini_3.5_Flash-8E75B2?style=for-the-badge&logo=google&logoColor=white)](https://ai.google.dev)
[![Room](https://img.shields.io/badge/Storage-Room_DB-00599C?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)

</div>

---

## 📖 Overview

**AEGIS** (Adaptive Executive & General Intelligence System) is a cybernetic, high-assurance AI copilot built natively for Android. Engineered with military-grade privacy gating, multi-domain routing, parallel dataset verification, and real-time offline-first Room database synchronization, AEGIS delivers executive-level situational awareness across 7 dedicated intelligence domains.

---

## 🖼️ Interface & Visual Showcase

<div align="center">

| Executive Command Banner | Directive & Task Management |
| :---: | :---: |
| ![AEGIS Command Center](assets/hero_banner.jpg) | ![Task & Directive Dashboard](assets/task_dashboard.jpg) |
| *Neural Core & Parallel Source Querying* | *Adaptive Executive Workflow & Metric Gauges* |

</div>

---

## 🌟 Core Architecture & Capabilities

### 🛡️ 1. Zero-Trust Security & Threat Defense Engine
- **Automated PII Neutralization**: Real-time regex and semantic scrubbing of sensitive data (Emails, Phone numbers, Social Security Numbers, API Keys) prior to any network dispatch.
- **SQLi & Code Injection Gating**: Pre-inference threat filters preventing prompt injection and destructive payloads.
- **Security Audit Vault**: Full cryptographic-style local ledger tracking every sanitization event, threat score, and clearance verification.

### 🌐 2. Multi-Domain Neural Specialization
AEGIS intelligently categorizes and routes inquiries through specialized cognitive models:
* 🛡️ **Security & Defense**: Threat analysis, cryptographic auditing, access token verification.
* 📊 **Data Analytics**: Schema inspection, BigQuery dataset analysis, and statistical aggregation.
* 🧮 **Math & Science**: Differential equations, quantum transitions, and symbolic proofs.
* 🎨 **Art & Creative**: Design system specifications, museum archives, and generative prompts.
* 💼 **Sales & Enterprise**: Revenue forecasting, pipeline velocity, and client contract auditing.
* 🌿 **Health & Wellness**: Vital metrics, circadian rhythm optimization, and biometric recovery.
* ⚡ **Executive Operations**: Priority sorting, OKR management, and strategic briefings.

### 📋 3. Adaptive Task & Directive Dashboard
- Interactive directive dashboard with real-time status badges (`URGENT`, `HIGH`, `MEDIUM`, `LOW`).
- Domain-categorized directive filtering and auto-extraction from natural language prompts.
- Offline Room database persistence with fast state reactivity.

### 🔍 4. Parallel Source Traceability
- Concurrent multi-source querying across domain-mapped reference repositories before response compilation.
- Transparent source attribution with confidence scoring.

### 🔐 5. Tri-Mode Identity & Security Clearance
- **Google Sign-In**: Native Android Credential Manager integration.
- **Enterprise Email/Password**: Secure authentication credential handling.
- **Executive Guest Mode**: Quick anonymous local sandbox clearance.

---

## 🛠️ Technology Stack

```mermaid
graph TD
    UI[Jetpack Compose M3 Dark HUD] --> VM[AegisViewModel]
    VM --> Sec[AegisSecurityEngine - PII/Threat Screening]
    VM --> Room[(Room Database - Messages & Directives)]
    VM --> Source[ParallelSourceEngine - Dataset Verification]
    VM --> Gemini[Gemini 3.5 Flash REST API]
```

- **UI Framework**: Modern Jetpack Compose with Material Design 3 and custom cybernetic HUD aesthetics
- **Programming Language**: Kotlin (Coroutines + Flow + StateFlow)
- **Local Persistence**: AndroidX Room Database with KSP code generation
- **AI Integration**: Google Gemini 3.5 Flash REST API with streaming/offline fallback
- **Authentication**: AndroidX Credential Manager (`GetSignInWithGoogleOption`) & Firebase Auth
- **Architecture**: Clean Architecture / MVVM Pattern with unidirectional data flow (UDF)

---

## 🚀 Setup & Installation

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish / Koala (2024.1+)
- **Android SDK**: Minimum SDK 24 (Android 7.0), Target SDK 34 (Android 14)
- **Java Development Kit**: JDK 17 recommended

### API Key Configuration
1. Obtain an API key from [Google AI Studio](https://aistudio.google.com/).
2. Add your key to your `.env` file or environment variables:
   ```env
   GEMINI_API_KEY=your_gemini_api_key_here
   ```
3. When running without an API key, AEGIS automatically transitions into **Offline Local Intelligence Mode** without breaking execution.

---

## 📱 Navigation & Directives

| Action | UI Affordance | Description |
| :--- | :--- | :--- |
| **Domain Switcher** | Horizontal Top Bar | Select specific intelligence domain (Security, Data, Math, etc.) |
| **Task Dashboard** | Top Header `Tasks` / Menu | Open the executive task & directive manager |
| **Security Audit** | Top Header `Shield` | Inspect live security sanitization logs & audit ledger |
| **Clearance Manager** | Top Header `Key` / Profile | Switch between Google Auth, Email, and Guest clearance |
| **Voice Directives** | Mic Icon in Input Bar | Activate speech-to-text directive capture with live waveform visualizer |

---

## 📄 License & Attribution

Developed with Google AI Studio. Built for mission-critical executive management and intelligence synthesis.
