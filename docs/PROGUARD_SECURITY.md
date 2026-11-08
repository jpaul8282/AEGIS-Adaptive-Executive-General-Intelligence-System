# 🛡️ AEGIS SSF (Secure Software Framework) & ProGuard Security Specification

```
   █████╗ ███████╗ ██████╗ ██╗███████╗   ███████╗███████╗███████╗
  ██╔══██╗██╔════╝██╔════╝ ██║██╔════╝   ██╔════╝██╔════╝██╔════╝
  ███████║█████╗  ██║  ███╗██║███████╗   ███████╗███████╗█████╗  
  ██╔══██║██╔══╝  ██║   ██║██║╚════██║   ╚════██║╚════██║██╔══╝  
  ██║  ██║███████╗╚██████╔╝██║███████║   ███████║███████║██║     
  ╚═╝  ╚═╝╚══════╝ ╚═════╝ ╚═╝╚══════╝   ╚══════╝╚══════╝╚═╝     
  // SYSTEM SECURITY FACTOR // GRADE-V HIGH-ASSURANCE BYTECODE DEFENSE
```

---

## 📑 Executive Summary

The **AEGIS Secure Software Framework (SSF)** is a military-grade security standard designed for mission-critical mobile endpoints. It implements proactive defense-in-depth across the entire application lifecycle, combining:
1. **R8 / ProGuard Bytecode Hardening & Obfuscation**
2. **Cryptographic KeyStore Hardware Isolation (AES-256 GCM)**
3. **Symbol Stripping & Play Store De-obfuscation Pipeline**
4. **Anti-Tampering & Reflection Armor**
5. **Zero-Trust Audit Ledger & Telemetry Sanitization**

Compliance benchmarks: **NIST SSDF SP 800-218**, **OWASP Mobile Application Security Verification Standard (MASVS v2.1.0 Level-2)**, and **PCI-SSF (Payment Card Industry Software Security Framework)**.

---

## ⚙️ ProGuard / R8 Obfuscation Architecture

The compiler configuration in `app/proguard-rules.pro` governs the transformation of Kotlin and Java bytecode into an obfuscated, hardened binary.

### 1. Multi-Pass Optimization (`-optimizationpasses 5`)
- Executes 5 consecutive optimization passes.
- Analyzes control-flow graphs (CFGs) to eliminate dead branches, collapse unreachable exception handlers, and evaluate static expressions at compile time.

### 2. Namespace Flattening (`-repackageclasses 'com.example.shield'`)
- All unkept classes are extracted from their original directory hierarchies (e.g. `com.example.network.internal.api.*`) and repackaged into a flattened pseudo-namespace: `com.example.shield.*`.
- **Thwarts Static Reconnaissance**: An attacker using decompiler suites like JADX, Ghidra, or CFR cannot deduce application architecture from package layouts.

### 3. Source File Stripping & Line Number Retraceability
- `-renamesourcefileattribute SourceFile`: Erases confidential local file paths and internal class names from bytecode.
- `-keepattributes SourceFile,LineNumberTable`: Preserves numeric line offsets in conjunction with obfuscated labels.
- **Result**: Stack traces emitted during production crashes can be retraced cleanly using the Play Console `mapping.txt`, while decompiled binaries yield no original source filenames.

### 4. Debug Log Neutralization
- `-assumenosideeffects class android.util.Log { ... }`:
- Automatically strips `Log.v()`, `Log.d()`, and `Log.i()` invocations from release builds.
- Prevents accidental exposure of authorization tokens, clearance hashes, or user payloads in logcat.

---

## 🔒 Reflection & Cryptographic Protection Matrix

Aggressive shrinking can inadvertently break reflection-dependent libraries. AEGIS establishes explicit preservation boundaries:

| Component | Library / Package | ProGuard Rule Strategy | Security Purpose |
| :--- | :--- | :--- | :--- |
| **Encrypted Storage** | `androidx.security.crypto.*`, `com.google.crypto.tink.**` | `-keep class ... { *; }` | Guards Tink AEAD primitives and Android KeyStore SPI bindings from name mangling. |
| **Room Database** | `androidx.room.*`, `@Entity`, `@Dao` | `-keep @androidx.room.Entity class *` | Preserves KSP-generated SQLite schemas, tables, DAOs, and room compiler wrappers. |
| **JSON Serialization** | `com.squareup.moshi.*`, `@JsonClass` | `-keep @com.squareup.moshi.JsonClass class *` | Preserves constructor parameters and `@Json` field mappings for REST payloads. |
| **Coroutines & Flow** | `kotlinx.coroutines.**` | `-keepnames class ...MainDispatcherFactory` | Protects coroutine continuation state machines and atomic volatile fields. |
| **Jetpack Compose** | `androidx.compose.runtime.**` | `-keepclassmembers ... @Composable <methods>;` | Protects Compose slot tables, restart groups, and recomposition lambdas. |
| **Credential Manager** | `androidx.credentials.**`, `googleid.**` | `-keep class androidx.credentials.** { *; }` | Keeps Google One-Tap and passkey authentication entry points intact. |

---

## 📊 Crash & ANR De-obfuscation Pipeline (Google Play Console)

When building release APKs or Android App Bundles (`.aab`), Gradle generates two critical artifact files:

### 1. The ProGuard Mapping File (`mapping.txt`)
- Located at: `app/build/outputs/mapping/release/mapping.txt`
- Maps obfuscated class and method names (e.g., `com.example.shield.a.b(c.d)`) back to original symbols (`com.example.data.CryptoVaultRepository.decrypt(String)`).
- Upload to Google Play Console under: **App Bundle Explorer > Downloads > ProGuard mapping file**.

### 2. NDK Native Debug Symbols (`native-debug-symbols.zip`)
- Configured in `app/build.gradle.kts`:
  ```kotlin
  ndk {
      debugSymbolLevel = "FULL"
  }
  ```
- Strips heavy debug symbols from native binaries while packaging full symbol files into `native-debug-symbols.zip`.
- Upload to Google Play Console under: **Release > App Bundle Explorer > Native debug symbols**.
- Enables Play Console to convert raw memory addresses in crash stack traces (e.g. `libnative.so + 0x14f2c`) into file and line numbers.

---

## 🛡️ SSF Level-V Compliance Checklist

- [x] **Zero Hardcoded Secrets**: All keys provisioned via hardware-backed KeyStore or `.env` Secrets Gradle plugin.
- [x] **Bytecode Obfuscation**: Class, method, and variable renaming enabled via R8.
- [x] **Anti-Tampering Packaging**: Signed with release certificate with custom SHA-256 fingerprint validation.
- [x] **Source File Attribute Redaction**: Stripped and unified to `SourceFile`.
- [x] **PII & Payload Redaction**: Sanitized in real-time through the `AegisSecurityEngine`.
- [x] **Zero-Trust Audit Log**: Every threat score and sanitization event logged into local encrypted Room database.
- [x] **Hardware Keystore Binding**: AES-256 GCM MasterKey generated with `KeyGenParameterSpec.PURPOSE_ENCRYPT or PURPOSE_DECRYPT`.
- [x] **Executive Biometric Verification**: AndroidX `BiometricPrompt` with Class 3 (Strong) fingerprint & facial scan authentication for SSF Level-V clearance elevation.

---

## 🧬 Biometric Security & SSF Level-V Clearance Elevation

The AEGIS system integrates the AndroidX `BiometricPrompt` API (`androidx.biometric:biometric:1.1.0`) to provide hardware-backed executive authentication:

1. **Hardware Tier Detection**: Probes device biometric sensors using `BiometricManager.canAuthenticate(BIOMETRIC_STRONG)`.
2. **KeyStore Attestation**: Authenticates executive sessions against Android KeyStore-backed AES-256 encryption keys.
3. **Graceful Fallbacks**: Seamlessly transitions between Class 3 Strong biometrics (fingerprint/face geometry) and system device credentials (PIN/pattern/password).
4. **ProGuard Protection**: Strict rules in `app/proguard-rules.pro` preserve `androidx.biometric.**` callback interfaces and prompt info builders under aggressive R8 shrinking.
5. **Clearance Elevation**: Successful scans elevate the operator to **Top-Secret SSF Level-V**, unlocking classified defense directives and encrypted vault master keys.

---

## 🚀 Verifying ProGuard Rules Locally

To verify and dry-run ProGuard rules against your release build:

```bash
# 1. Run local JVM and Robolectric unit tests
gradle :app:testDebugUnitTest

# 2. Compile release APK with R8 shrinking
gradle :app:assembleRelease

# 3. Inspect generated mapping file
cat app/build/outputs/mapping/release/mapping.txt | head -n 50
```

---

*AEGIS Defense Operations // System Security Factor Grade-V Specification*
