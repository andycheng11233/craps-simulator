package com.craps.simulator

import kotlin.math.sqrt
import kotlin.math.pow

/**
 * Strategy Optimizer - Finds optimal betting fractions
 * Goal: Maximize probability of staying within acceptable range (e.g., ±5%)
 */
class StrategyOptimizer(
    private val initialBankroll: Double,
    private val lowerBound: Double,
    private val upperBound: Double
) {
    
    data class OptimalStrategy(
        val dontPassFraction: Double,
        val placeBetFraction: Double,
        val successProbability: Double,
        val testResults: List<Double>
    )
    
    data class OptimizationProgress(
        val currentCombo: Int,
        val totalCombos: Int,
        val currentFraction: String,
        val bestProbability: Double
    )
    
    /**
     * Test a specific betting strategy combination
     */
    fun testStrategy(
        dontPassFraction: Double,
        placeBetFraction: Double,
        selectedNumbers: List<Int>,
        numCalibrationSessions: Int,
        numRoundsPerSession: Int,
        simulator: CrapsSimulator
    ): Double {
        // Calculate bet amounts
        val dontPassBet = if (dontPassFraction > 0) initialBankroll * dontPassFraction else 0.0
        val placeBets = if (placeBetFraction > 0) {
            selectedNumbers.associateWith { initialBankroll * placeBetFraction }
        } else {
            emptyMap()
        }
        
        // Minimum bet check (must be at least $1)
        if (dontPassFraction > 0 && dontPassBet < 1) return 0.0
        if (placeBetFraction > 0 && placeBets.values.any { it < 1 }) return 0.0
        
        // Run calibration simulations
        val results = simulator.runMultipleSimulations(
            numSimulations = numCalibrationSessions,
            numShoes = 1,
            numRoundsPerShoe = numRoundsPerSession,
            dontPassBet = dontPassBet,
            placeBets = placeBets,
            initialBankroll = initialBankroll
        )
        
        // Calculate probability of being within acceptable range
        return results.count { it >= lowerBound && it <= upperBound }.toDouble() / results.size * 100
    }
    
    /**
     * Find optimal strategy by testing multiple combinations
     * Reports progress via callback
     */
    fun optimizeStrategy(
        selectedNumbers: List<Int>,
        numCalibrationSessions: Int,
        numRoundsPerSession: Int,
        simulator: CrapsSimulator,
        progressCallback: ((OptimizationProgress) -> Unit)? = null
    ): OptimalStrategy {
        
        // Define search space
        val dontPassFractions = (0..20).map { it * 0.002 }  // 0% to 2% in 0.2% steps
        val placeBetFractions = (0..10).map { it * 0.001 }  // 0% to 1% in 0.1% steps
        
        val totalCombos = dontPassFractions.size * placeBetFractions.size
        var comboCount = 0
        var bestProb = -1.0
        var bestDpFrac = 0.0
        var bestPlaceFrac = 0.0
        var bestResults = emptyList<Double>()
        
        for (dpFrac in dontPassFractions) {
            for (placeFrac in placeBetFractions) {
                comboCount++
                
                // Skip trivial all-zero bet
                if (dpFrac == 0.0 && placeFrac == 0.0) continue
                
                progressCallback?.invoke(
                    OptimizationProgress(
                        currentCombo = comboCount,
                        totalCombos = totalCombos,
                        currentFraction = "DP: ${String.format("%.2f", dpFrac * 100)}%, Place: ${String.format("%.2f", placeFrac * 100)}%",
                        bestProbability = bestProb
                    )
                )
                
                val prob = testStrategy(
                    dontPassFraction = dpFrac,
                    placeBetFraction = placeFrac,
                    selectedNumbers = selectedNumbers,
                    numCalibrationSessions = numCalibrationSessions,
                    numRoundsPerSession = numRoundsPerSession,
                    simulator = simulator
                )
                
                if (prob > bestProb) {
                    bestProb = prob
                    bestDpFrac = dpFrac
                    bestPlaceFrac = placeFrac
                }
            }
        }
        
        // Run final validation with best strategy
        val finalDpBet = if (bestDpFrac > 0) initialBankroll * bestDpFrac else 0.0
        val finalPlaceBets = if (bestPlaceFrac > 0) {
            selectedNumbers.associateWith { initialBankroll * bestPlaceFrac }
        } else {
            emptyMap()
        }
        
        bestResults = CrapsSimulator().runMultipleSimulations(
            numSimulations = numCalibrationSessions,
            numShoes = 1,
            numRoundsPerShoe = numRoundsPerSession,
            dontPassBet = finalDpBet,
            placeBets = finalPlaceBets,
            initialBankroll = initialBankroll
        )
        
        return OptimalStrategy(
            dontPassFraction = bestDpFrac,
            placeBetFraction = bestPlaceFrac,
            successProbability = bestProb,
            testResults = bestResults
        )
    }
    
    /**
     * Calculate statistics from simulation results
     */
    fun calculateStats(results: List<Double>): Map<String, Double> {
        val sorted = results.sorted()
        val mean = results.average()
        val median = if (results.size % 2 == 0) {
            (sorted[results.size / 2 - 1] + sorted[results.size / 2]) / 2
        } else {
            sorted[results.size / 2]
        }
        
        val variance = results.map { (it - mean).pow(2) }.average()
        val stdDev = sqrt(variance)
        
        val p5 = sorted[(results.size * 0.05).toInt()]
        val p95 = sorted[(results.size * 0.95).toInt()]
        val probInRange = results.count { it >= lowerBound && it <= upperBound }.toDouble() / results.size * 100
        
        val minVal = results.minOrNull() ?: 0.0
        val maxVal = results.maxOrNull() ?: 0.0
        
        return mapOf(
            "mean" to mean,
            "median" to median,
            "stdDev" to stdDev,
            "p5" to p5,
            "p95" to p95,
            "probInRange" to probInRange,
            "min" to minVal,
            "max" to maxVal
        )
    }
}
