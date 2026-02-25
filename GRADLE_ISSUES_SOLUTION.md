# ⚠️ GRADLE BUILD ISSUES - SOLUTIONS & BEST PRACTICES

**Date**: Feb 23, 2026
**Status**: SOLVED ✅
**App**: craps-simulator (built successfully after fixing these issues)

---

## 🔴 PROBLEMS ENCOUNTERED

This project faced **5 different Gradle/build errors** during development:

### 1. Repository Configuration Error
```
Build was configured to prefer settings repositories over project repositories 
but repository 'Google' was added by build file 'build.gradle'
```

**Cause**: Using deprecated `allprojects { repositories { } }` block

**Solution**: Use `dependencyResolutionManagement` in `settings.gradle` instead

---

### 2. Missing Namespace Error
```
Namespace not specified. Specify a namespace in the module's build file. 
See https://d.android.com/r/tools/upgrade-assistant/set-namespace
```

**Cause**: Android Gradle Plugin 8.2.0+ requires `namespace` declaration

**Solution**: Add to `app/build.gradle`:
```gradle
android {
    namespace = "com.craps.simulator"  // ← REQUIRED
    compileSdk 34
    ...
}
```

---

### 3. AndroidX Dependency Conflict
```
Configuration `:app:debugRuntimeClasspath` contains AndroidX dependencies, 
but the `android.useAndroidX` property is not enabled
```

**Cause**: gradle.properties missing AndroidX flags

**Solution**: Add to `gradle.properties`:
```properties
android.useAndroidX=true
android.enableJetifier=true
```

---

### 4. JVM Option Error
```
Unrecognized VM option 'MaxPermSize=512m'
Error: Could not create the Java Virtual Machine.
```

**Cause**: `MaxPermSize` was removed in Java 11+, incompatible with Java 17

**Solution**: Change `gradle.properties`:
```properties
# ❌ OLD (breaks with Java 17)
org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m

# ✅ NEW (Java 17 compatible)
org.gradle.jvmargs=-Xmx2048m
```

---

### 5. Missing Resource Attributes
```
error: attribute android:textMonospace not found.
```

**Cause**: `textMonospace` attribute not available in lower API levels

**Solution**: Use `typeface` attribute instead:
```xml
<!-- ❌ OLD -->
android:textMonospace="true"

<!-- ✅ NEW -->
android:typeface="monospace"
```

---

### 6. Kotlin Compilation Type Mismatch
```
Type mismatch: inferred type is Serializable but Pair<TypeVariable(K), TypeVariable(V)> 
was expected
```

**Cause**: Elvis operator `?:` with map values causing type inference issues

**Solution**: Extract values to variables first:
```kotlin
// ❌ PROBLEMATIC
return mapOf(
    "min" to results.minOrNull() ?: 0.0,  // Type inference fails
    "max" to results.maxOrNull() ?: 0.0
)

// ✅ WORKING
val minVal = results.minOrNull() ?: 0.0
val maxVal = results.maxOrNull() ?: 0.0
return mapOf(
    "min" to minVal,
    "max" to maxVal
)
```

---

## ✅ WORKING CONFIGURATION

### `build.gradle` (Top-level)
```gradle
plugins {
    id 'com.android.application' version '8.2.0' apply false
    id 'org.jetbrains.kotlin.android' version '1.9.0' apply false
}
// DO NOT add allprojects or repositories here!
```

### `settings.gradle`
```gradle
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}

rootProject.name = "Craps Simulator"
include ':app'
```

### `gradle.properties`
```properties
android.useAndroidX=true
android.enableJetifier=true
org.gradle.jvmargs=-Xmx2048m
org.gradle.caching=true
org.gradle.parallel=true
```

### `app/build.gradle`
```gradle
plugins {
    id 'com.android.application'
    id 'kotlin-android'
}

android {
    namespace = "com.craps.simulator"  // ← CRITICAL
    compileSdk 34
    
    defaultConfig {
        applicationId "com.craps.simulator"
        minSdk 24
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }
    
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
    
    kotlinOptions {
        jvmTarget = '11'
    }
}

dependencies {
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'com.google.android.material:material:1.11.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'org.jetbrains.kotlin:kotlin-stdlib:1.9.0'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.1'
    implementation 'org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1'
    implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'
}
```

### `gradle/wrapper/gradle-wrapper.properties`
```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
```

---

## 🚀 BUILD PROCESS

```bash
# Clean build
./gradlew.bat clean assembleDebug

# Install on device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Or run directly
./gradlew.bat installDebug
```

---

## 📋 CHECKLIST FOR NEXT PROJECT

When creating a new Android app, verify:

- [ ] `gradle.properties` has `android.useAndroidX=true`
- [ ] `gradle.properties` has `android.enableJetifier=true`
- [ ] `gradle.properties` JVM args: `-Xmx2048m` (no MaxPermSize!)
- [ ] `app/build.gradle` has `namespace = "com.domain.app"`
- [ ] `settings.gradle` uses `dependencyResolutionManagement` (not `allprojects`)
- [ ] Gradle version is 8.5+ (stable)
- [ ] AGP version is 8.2.0+
- [ ] AndroidManifest doesn't reference missing icon resources
- [ ] No deprecated attributes like `textMonospace` in XML layouts
- [ ] Kotlin type issues: extract values before mapOf() if using elvis operator

---

## 🎯 MASTER GRADLE TEMPLATE

**Location**: `C:\Users\yccch\AndroidStudioProjects\GRADLE_TEMPLATE\`

This folder contains a **proven, reusable configuration** for all future Android projects.

**Use it like this:**
```bash
# 1. Copy template files
Copy-Item GRADLE_TEMPLATE\build.gradle my-app\
Copy-Item GRADLE_TEMPLATE\settings.gradle my-app\
Copy-Item GRADLE_TEMPLATE\gradle.properties my-app\

# 2. Update package names in 3 places
# - settings.gradle: rootProject.name
# - app/build.gradle: namespace + applicationId
# - AndroidManifest.xml: package

# 3. Build
./gradlew.bat clean assembleDebug
```

**Files in template:**
- `build.gradle` - Top-level plugins only (correct structure)
- `settings.gradle` - Modern repository management
- `gradle.properties` - All critical flags pre-configured
- `app_build.gradle` - Proven dependency versions
- `gradle-wrapper.properties` - Gradle 8.5 (stable)
- `AndroidManifest.xml` - Minimal correct template
- `README.md` - Complete documentation

---

## 🔑 KEY TAKEAWAYS

1. **Android tooling evolves** - What worked in 2024 may not work in 2026
2. **Gradle errors are systematic** - Usually missing one critical flag
3. **Use modern approaches** - `dependencyResolutionManagement` over `allprojects`
4. **Version compatibility matters** - Gradle 8.5 + AGP 8.2.0 + Kotlin 1.9.0 work together
5. **Template solves 90% of issues** - Reuse the master template for all new projects

---

## 📚 REFERENCES

- Android Gradle Plugin (AGP): https://developer.android.com/studio/releases/gradle-plugin
- Gradle Versions: https://gradle.org/releases/
- AndroidX Migration: https://developer.android.com/jetpack/androidx/migrate
- Kotlin Coroutines: https://kotlinlang.org/docs/coroutines-overview.html

---

**Last Updated**: Feb 23, 2026
**Status**: ✅ All issues resolved, app successfully built and installed
**Next LLM**: Use this guide + GRADLE_TEMPLATE to build future Android apps without issues!
