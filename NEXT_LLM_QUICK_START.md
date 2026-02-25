# 🚀 QUICK START - For Next LLM Building Android Apps

**When building a new Android app, follow these 3 steps:**

---

## 1️⃣ COPY TEMPLATE FILES

Copy these files from `GRADLE_TEMPLATE/` to your new project:

```
your-new-app/
├── build.gradle                 ← Copy from GRADLE_TEMPLATE/
├── settings.gradle              ← Copy from GRADLE_TEMPLATE/
├── gradle.properties            ← Copy from GRADLE_TEMPLATE/
└── app/
    ├── build.gradle             ← Use GRADLE_TEMPLATE/app_build.gradle as base
    └── src/main/
        └── AndroidManifest.xml  ← Use GRADLE_TEMPLATE/AndroidManifest.xml as base
```

---

## 2️⃣ UPDATE PACKAGE NAMES

Replace `com.example.app` with your app's package name in these 3 files:

### In `settings.gradle`:
```gradle
rootProject.name = "Your App Name"
```

### In `app/build.gradle`:
```gradle
android {
    namespace = "com.yourdomain.yourapp"          // ← Change
    ...
    defaultConfig {
        applicationId "com.yourdomain.yourapp"    // ← Change
        ...
    }
}
```

### In `AndroidManifest.xml`:
```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="com.yourdomain.yourapp">              <!-- ← Change -->
```

---

## 3️⃣ BUILD & INSTALL

```bash
cd your-new-app
./gradlew.bat clean assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## ✅ WHAT'S ALREADY FIXED IN THIS TEMPLATE

✓ Gradle 8.5 (stable, proven with AGP 8.2.0)
✓ AndroidX enabled in gradle.properties
✓ Java 17 compatible JVM args
✓ Modern repository management (no allprojects)
✓ All dependency versions tested together
✓ `namespace` requirement (AGP 8.2.0+)

---

## ⚠️ IF YOU GET BUILD ERRORS

### Error: "Namespace not specified"
→ Add to app/build.gradle:
```gradle
android {
    namespace = "com.yourdomain.yourapp"
}
```

### Error: "AndroidX dependencies ... not enabled"
→ Make sure gradle.properties has:
```properties
android.useAndroidX=true
android.enableJetifier=true
```

### Error: "Unrecognized VM option 'MaxPermSize'"
→ In gradle.properties, use:
```properties
org.gradle.jvmargs=-Xmx2048m
# (without MaxPermSize)
```

### Error: "attribute android:textMonospace not found"
→ In XML layouts, change:
```xml
<!-- ❌ WRONG -->
android:textMonospace="true"

<!-- ✅ RIGHT -->
android:typeface="monospace"
```

### Kotlin compilation error with elvis operator
→ Extract values first:
```kotlin
val minVal = results.minOrNull() ?: 0.0
val maxVal = results.maxOrNull() ?: 0.0
return mapOf(
    "min" to minVal,
    "max" to maxVal
)
```

---

## 📂 MASTER TEMPLATE LOCATION

```
C:\Users\yccch\AndroidStudioProjects\GRADLE_TEMPLATE\
```

**Files:**
- build.gradle
- settings.gradle
- gradle.properties
- app_build.gradle (rename to build.gradle)
- gradle-wrapper.properties
- AndroidManifest.xml
- README.md (detailed docs)

---

## 🎯 KEY PRINCIPLE

> **Copy template → Update 3 package names → Build**

No more Gradle surprises! ✅

---

**Last tested**: Feb 23, 2026 (craps-simulator app)
