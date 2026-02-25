# Craps Simulator - Android App

An authentic craps game simulator with built-in betting strategy optimizer. Find optimal betting strategies that maintain healthy bankroll fluctuations (±5% or custom range).

## Features

### Authentic Craps Game Rules
- **Come-out Roll**: Craps (2,3), Natural (7,11), Barred (12), or Point established
- **Point Phase**: Roll until point is made (Pass wins) or 7 is rolled (Don't Pass wins)
- **Place Bets**: Accurate payouts for Place 4/10 (9/5), 5/9 (7/5), 6/8 (7/6)
- **Don't Pass Betting**: Full support for Don't Pass line bets

### Strategy Optimization
- **Multi-combination search**: Tests all combinations of betting fractions
- **Calibration-based evaluation**: Quick 300-session runs per combination
- **Success probability**: Finds strategy with highest probability of staying in target range
- **Visual feedback**: Real-time progress and statistics

### Simulation & Analysis
- **Multiple sessions**: Run 100+ sessions per simulation
- **Bankroll tracking**: Monitor profit/loss across sessions
- **Statistical analysis**: Mean, median, std dev, percentiles, success rate
- **Distribution chart**: Visualize outcome distribution

## How to Build & Run

### Prerequisites
- Android Studio 2024+ with Kotlin plugin
- Android SDK 24+
- Gradle 8.0+

### Build Steps

1. **Open in Android Studio**
   ```
   File → Open → C:\Users\yccch\AndroidStudioProjects\craps-simulator
   ```

2. **Sync Gradle** (File → Sync Now)

3. **Build APK**
   ```
   Build → Build Bundle(s) / APK(s) → Build APK(s)
   ```

4. **Install on Device**
   - Enable USB Debugging on phone
   - Connect to PC
   - Run button (green triangle) in Android Studio
   - Or use: adb install app/build/outputs/apk/debug/app-debug.apk

## Usage

### Manual Simulation
1. Set **Initial Bankroll** (default: $100,000)
2. Set **Sessions** (default: 300)
3. Set **Rounds per Session** (default: 30)
4. Set **Target Range** (default: ±5%)
5. Enter **Don't Pass Bet** amount
6. Enter **Place Bet** amounts (optional)
7. Click **Run Manual**

### Strategy Optimization
1. Configure bankroll, sessions, rounds, and target range
2. Select **Place Numbers** to test (4, 5, 6, 8, 9, 10)
3. Click **Optimize Strategy**
4. App tests all combinations and finds the best one
5. Results show optimal betting fractions and success probability

## Game Rules (from Python craps_gui.py)

### Come-out Roll Outcomes
- **2, 3**: Craps (Don't Pass wins, except 12 = push)
- **7, 11**: Natural (Pass wins)
- **12**: Barred (Push, no one wins)
- **4, 5, 6, 8, 9, 10**: Point established

### Point Phase
- **Point made**: Pass wins, Don't Pass loses
- **7 rolled**: Seven out (Don't Pass wins, all place bets lost)
- **Other numbers**: Keep rolling, place bet winnings accumulate

### Place Bet Payouts (true odds)
| Number | Payout | Ratio  |
|--------|--------|--------|
| 4/10   | 9/5    | 1.8x   |
| 5/9    | 7/5    | 1.4x   |
| 6/8    | 7/6    | ~1.167x|

## Project Structure

```
craps-simulator/
├── app/
│   ├── src/main/
│   │   ├── java/com/craps/simulator/
│   │   │   ├── MainActivity.kt          # UI and main logic
│   │   │   ├── CrapsSimulator.kt        # Authentic game engine
│   │   │   └── StrategyOptimizer.kt     # Betting strategy finder
│   │   ├── res/
│   │   │   ├── layout/activity_main.xml # UI layout
│   │   │   └── values/                  # Colors, strings, themes
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
└── settings.gradle
```

## Dependencies
- **MPAndroidChart** (v3.1.0) - Charts and visualizations
- **AndroidX** - Core Android libraries
- **Kotlin Stdlib** (1.9.0) - Kotlin standard library
- **Material Design Components** (1.11.0) - Modern UI

## Strategy Optimization Details

### Search Space
- **Don't Pass fractions**: 0% to 2% in 0.2% steps (10 values)
- **Place bet fractions**: 0% to 1% in 0.1% steps (11 values)
- **Total combinations**: ~110 per search

### Optimization Process
1. **Quick calibration**: Run 300 sessions per combination (fast)
2. **Evaluate success**: Count sessions within target range
3. **Find best**: Track combination with highest success rate
4. **Final validation**: Run full simulation with optimal bets

### Output Statistics
- **Mean**: Average profit/loss percentage across sessions
- **Median**: Middle value (50th percentile)
- **Std Dev**: Volatility measure
- **5th/95th percentile**: Worst 5% and best 5% outcomes
- **Success rate**: % of sessions within acceptable range

## Example Scenarios

### Conservative (Low Variance)
```
Bankroll: $100,000
Target: ±2%
Sessions: 300
Rounds/Session: 30
```
Expected output: Lower std dev, more stable results

### Aggressive (Higher Returns)
```
Bankroll: $100,000
Target: ±5%
Sessions: 300
Rounds/Session: 50
```
Expected output: Higher mean profit, larger variance

## Tips for Finding Optimal Strategies

1. **Start with ±5% range** - Good baseline for health bankroll
2. **Use 300+ sessions** - More data = more reliable stats
3. **Test all place numbers** - Diversification helps
4. **Run multiple times** - Randomness matters; best strategy varies
5. **Check both extremes** - Small bets vs larger bets have different risk profiles

## License
Personal use for craps strategy research

## Notes
- Payouts match authentic Las Vegas craps table rules
- Simulations use pseudorandom number generation
- No house edge modeling (pure pass/don't pass probabilities)
- Bankroll must cover all placed bets to continue session
