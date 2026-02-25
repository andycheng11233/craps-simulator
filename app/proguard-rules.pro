# Craps Simulator ProGuard Rules

# Keep MainActivity and related classes
-keep class com.craps.simulator.MainActivity { *; }
-keep class com.craps.simulator.CrapsSimulator { *; }
-keep class com.craps.simulator.StrategyOptimizer { *; }

# Keep data classes
-keep class com.craps.simulator.DiceRoll { *; }
-keep class com.craps.simulator.CrapsRoundResult { *; }
-keep class com.craps.simulator.SimulationResults { *; }
-keep class com.craps.simulator.StrategyOptimizer$OptimalStrategy { *; }
-keep class com.craps.simulator.StrategyOptimizer$OptimizationProgress { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Kotlin
-keepclasseswithmembernames class ** {
    native <methods>;
}

# Parcelable
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# AppCompat
-keep public class androidx.appcompat.app.AppCompatDelegate {
    public static *** getDefaultNightMode();
    public static void setDefaultNightMode(int);
}

# Preserve line numbers for debugging
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
