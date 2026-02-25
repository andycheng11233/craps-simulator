# Craps Simulator - Quick Start Guide

## Project Location
```
C:\Users\yccch\AndroidStudioProjects\craps-simulator
```

## Open in Android Studio

1. Launch Android Studio
2. Click **File → Open**
3. Navigate to: `C:\Users\yccch\AndroidStudioProjects\craps-simulator`
4. Click **OK** and wait for Gradle sync

## Build APK

### Via Android Studio GUI
1. Menu: **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. Wait for build to complete
3. APK location: `app/build/outputs/apk/debug/app-debug.apk`

### Via Command Line
```powershell
cd C:\Users\yccch\AndroidStudioProjects\craps-simulator
./gradlew.bat assembleDebug
```

## Install & Run on Device

1. **Enable USB Debugging** on your Android phone:
   - Settings → Developer Options → USB Debugging (toggle on)
   
2. **Connect phone** to PC with USB cable

3. **In Android Studio**:
   - Click the **Run** button (green play triangle)
   - Select your device
   - Click **OK**

4. **Or via command line**:
   ```powershell
   ./gradlew.bat installDebug
   ```

## Using the App

### Manual Simulation Tab
```
1. Set Initial Bankroll: $100,000
2. Set Sessions: 300
3. Set Rounds per Session: 30
4. Set Lower Bound: -5%
5. Set Upper Bound: +5%
6. Enter Don't Pass Bet: $500
7. Enter Place Bet amounts (optional)
8. Click "Run Manual"
```

### Optimize Strategy Tab
```
1. Configure Bankroll, Sessions, Rounds, Bounds
2. Check which Place Numbers to test (4,5,6,8,9,10)
3. Click "Optimize Strategy"
4. Wait for optimization to complete
5. View optimal betting fractions and success rate
```

## Output Interpretation

### Success Metrics
- **Mean**: Average profit/loss as % of bankroll
- **Std Dev**: Volatility (lower is "healthier")
- **Success Rate**: % of sessions within target range
- **5th/95th percentile**: Worst/best 5% of outcomes

### Goal
Keep sessions within **±5% fluctuation** for stable, healthy bankroll growth.

## Code Overview

### CrapsSimulator.kt
**Realistic game engine**
- `rollDice()`: Generates 2d6
- `simulateRound()`: One complete craps round
- `simulateSession()`: Multiple rounds with bankroll tracking
- `runSimulation()`: Multi-session run with stats

### StrategyOptimizer.kt
**Find optimal betting strategy**
- `testStrategy()`: Evaluate single bet combination
- `optimizeStrategy()`: Search all combinations
- `calculateStats()`: Compute statistics from results

### MainActivity.kt
**User interface**
- Input fields for all parameters
- "Run Manual" button for fixed bets
- "Optimize Strategy" button for search
- Real-time progress updates
- Results chart and statistics display

## Customization

### Change Place Numbers
Edit `activity_main.xml`, line ~300 checkboxes:
```xml
<CheckBox android:id="@+id/placeCheck4" android:text="4" />
```

### Adjust Optimization Search Range
Edit `StrategyOptimizer.kt` lines 45-46:
```kotlin
val dontPassFractions = (0..20).map { it * 0.002 }  // 0% to 2%
val placeBetFractions = (0..10).map { it * 0.001 }  // 0% to 1%
```

### Change Place Payouts
Edit `CrapsSimulator.kt` lines 185-190:
```kotlin
when (roll.total) {
    4, 10 -> amount * 9 / 5       // 1.8x
    5, 9 -> amount * 7 / 5         // 1.4x
    6, 8 -> amount * 7 / 6         // ~1.167x
}
```

## Troubleshooting

### Build Fails
```powershell
# Clean and rebuild
./gradlew.bat clean
./gradlew.bat assembleDebug
```

### Gradle Sync Issues
- File → Sync Now
- Or delete `.gradle` folder and resync

### App Crashes on Launch
- Check API level (min 24, target 34)
- Ensure all dependencies downloaded
- Check logcat for error messages

### Slow Optimization
- Use fewer sessions (default 300 is calibration-only)
- Reduce round count (default 30 per session)
- Uncheck unused place numbers

## Statistics Explained

**For ±5% target on $100,000 bankroll:**

| Session Outcome | Example | Status |
|-----------------|---------|--------|
| +8% profit | +$8,000 | ❌ Out of range |
| +5% profit | +$5,000 | ✅ Edge of success |
| 0% (break-even) | $0 | ✅ Success |
| -3% loss | -$3,000 | ✅ Success |
| -5% loss | -$5,000 | ✅ Edge of success |
| -7% loss | -$7,000 | ❌ Out of range |

**Success Rate**: % of sessions hitting within the ±5% range

## Real Craps Rules Implemented

**Come-out Roll:**
- 2, 3, 12: Craps (Don't Pass wins, except 12 = push)
- 7, 11: Natural (Pass wins)
- 4, 5, 6, 8, 9, 10: Point established

**Point Phase:**
- Point number rolled: Point made (Pass wins)
- 7 rolled: Seven out (Don't Pass wins)
- Place bet payouts on any number rolled

---

## Example Session

```
Bankroll: $100,000
Don't Pass: $500
Place 6: $100
Place 8: $100

Round 1:
  Come-out: 7 → Natural (Don't Pass loses $500)
  Bankroll: $99,500

Round 2:
  Come-out: 6 → Point established
  Roll: 5 → Place bet doesn't hit
  Roll: 6 → Point made! (Don't Pass loses $500)
  Bankroll: $98,900 (lost $100 place bet + $500 DP)

Round 3:
  Come-out: 8 → Point established
  Roll: 8 → Point made (Don't Pass loses $500)
  Bankroll: $98,300

...after 30 rounds and final bankroll calculation:
Final: $101,500 → +1.5% (within ±5% success range!)
```

---

**Ready to find your optimal craps betting strategy!** 🎲
