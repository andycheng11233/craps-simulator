package com.craps.simulator

import kotlin.math.pow
import kotlin.random.Random

/**
 * Authentic Craps Game Simulator
 * 
 * Real Craps Rules:
 * Come-out Roll:
 *   - 2, 3, 12: Craps (Pass loses, Don't Pass wins/pushes on 12)
 *   - 7, 11: Natural (Pass wins, Don't Pass loses)
 *   - 4, 5, 6, 8, 9, 10: Point established
 *
 * Point Phase:
 *   - Roll point number: Point made (Pass wins, Don't Pass loses)
 *   - Roll 7: Seven out (Pass loses, Don't Pass wins)
 *   - Other numbers: Keep rolling
 *
 * Place Bets:
 *   - 4, 10: Win 9/5 (1.8x)
 *   - 5, 9: Win 7/5 (1.4x)
 *   - 6, 8: Win 7/6 (~1.167x)
 *   - All place bets lost if 7 is rolled
 *   - Place bets stay active until removed or 7 is rolled
 */

data class DiceRoll(val die1: Int, val die2: Int) {
    val total: Int = die1 + die2
    
    fun toDisplay(): String = "$die1 + $die2 = $total"
}

data class CrapsRoundResult(
    val rolls: List<DiceRoll>,
    val comeOutRoll: DiceRoll,
    val point: Int?,
    val pointMade: Boolean,
    val sevenOut: Boolean,
    val passWin: Boolean,
    val dontPassWin: Boolean,
    val passProfit: Double,
    val dontPassProfit: Double,
    val placeBetProfit: Double,
    val totalProfit: Double,
    val roundNumber: Int
)

data class SimulationResults(
    val totalRounds: Int,
    val totalShoes: Int,
    val finalBankroll: Double,
    val profitLoss: Double,
    val profitLossPercent: Double,
    val bankrollHistory: List<Double>,
    val roundResults: List<CrapsRoundResult>,
    val passWins: Int,
    val dontPassWins: Int,
    val pushes: Int,
    val placeBetWins: Int,
    val placeBetLosses: Int,
    val totalPlaceBetsPlaced: Int
)

class CrapsSimulator(private val random: Random = Random(System.currentTimeMillis())) {
    
    private fun rollDice(): DiceRoll {
        val die1 = random.nextInt(1, 7)
        val die2 = random.nextInt(1, 7)
        return DiceRoll(die1, die2)
    }
    
    /**
     * Simulate a single craps round
     * Returns profit/loss based on Don't Pass bet and Place bets
     */
    private fun simulateRound(
        dontPassBet: Double,
        placeBets: Map<Int, Double>,
        roundNumber: Int
    ): CrapsRoundResult {
        val rolls = mutableListOf<DiceRoll>()
        var placeBetProfit = 0.0
        var passProfit = 0.0
        var dontPassProfit = 0.0
        var passWin = false
        var dontPassWin = false
        var point: Int? = null
        var pointMade = false
        var sevenOut = false
        
        // Come-out roll
        val comeOutRoll = rollDice()
        rolls.add(comeOutRoll)
        
        when (comeOutRoll.total) {
            2, 3 -> {
                // Craps: Don't Pass wins
                dontPassWin = true
                dontPassProfit = dontPassBet
                passProfit = -dontPassBet
            }
            7, 11 -> {
                // Natural: Pass wins, Don't Pass loses
                passWin = true
                passProfit = dontPassBet
                dontPassWin = false
                dontPassProfit = -dontPassBet
            }
            12 -> {
                // Barred twelve: Don't Pass pushes, Pass loses
                dontPassProfit = 0.0
                passProfit = -dontPassBet
            }
            else -> {
                // Point established
                point = comeOutRoll.total
                
                // Point phase
                while (true) {
                    val roll = rollDice()
                    rolls.add(roll)
                    
                    // Check place bets
                    if (roll.total in placeBets.keys) {
                        val amount = placeBets[roll.total]!!
                        placeBetProfit += when (roll.total) {
                            4, 10 -> amount * 9 / 5
                            5, 9 -> amount * 7 / 5
                            6, 8 -> amount * 7 / 6
                            else -> 0.0
                        }
                    }
                    
                    when {
                        roll.total == 7 -> {
                            // Seven out: Don't Pass wins, all place bets lost
                            sevenOut = true
                            dontPassWin = true
                            dontPassProfit = dontPassBet
                            passProfit = -dontPassBet
                            placeBetProfit -= placeBets.values.sum()
                            break
                        }
                        roll.total == point -> {
                            // Point made: Pass wins, Don't Pass loses
                            pointMade = true
                            passWin = true
                            passProfit = dontPassBet
                            dontPassWin = false
                            dontPassProfit = -dontPassBet
                            // Place bets on point already counted above; others stay (but we remove at round end)
                            break
                        }
                    }
                }
            }
        }
        
        val totalProfit = dontPassProfit + placeBetProfit
        
        return CrapsRoundResult(
            rolls = rolls,
            comeOutRoll = comeOutRoll,
            point = point,
            pointMade = pointMade,
            sevenOut = sevenOut,
            passWin = passWin,
            dontPassWin = dontPassWin,
            passProfit = passProfit,
            dontPassProfit = dontPassProfit,
            placeBetProfit = placeBetProfit,
            totalProfit = totalProfit,
            roundNumber = roundNumber
        )
    }
    
    /**
     * Simulate a complete session (multiple rounds with same bankroll)
     */
    private fun simulateSession(
        numRounds: Int,
        dontPassBet: Double,
        placeBets: Map<Int, Double>,
        initialBankroll: Double
    ): Pair<Double, List<CrapsRoundResult>> {
        var bankroll = initialBankroll
        val results = mutableListOf<CrapsRoundResult>()
        val totalNeeded = dontPassBet + placeBets.values.sum()
        
        for (round in 1..numRounds) {
            // Stop if bankroll insufficient
            if (bankroll < totalNeeded && totalNeeded > 0) {
                break
            }
            
            val roundResult = simulateRound(dontPassBet, placeBets, round)
            results.add(roundResult)
            bankroll += roundResult.totalProfit
        }
        
        return Pair(bankroll, results)
    }
    
    /**
     * Run multiple sessions for strategy evaluation
     */
    fun runSimulation(
        numShoes: Int,
        numRoundsPerShoe: Int,
        dontPassBet: Double,
        placeBets: Map<Int, Double>,
        initialBankroll: Double
    ): SimulationResults {
        var bankroll = initialBankroll
        val bankrollHistory = mutableListOf(initialBankroll)
        val allResults = mutableListOf<CrapsRoundResult>()
        var totalPassWins = 0
        var totalDontPassWins = 0
        var totalPushes = 0
        var totalPlaceBetWins = 0
        var totalPlaceBetLosses = 0
        var totalPlaceBetsPlaced = 0
        
        for (shoe in 1..numShoes) {
            val (finalBankroll, results) = simulateSession(
                numRoundsPerShoe,
                dontPassBet,
                placeBets,
                bankroll
            )
            
            allResults.addAll(results)
            bankroll = finalBankroll
            bankrollHistory.add(bankroll)
            
            // Calculate stats
            for (result in results) {
                if (result.passWin) totalPassWins++
                if (result.dontPassWin) totalDontPassWins++
                if (result.passProfit == 0.0 && result.dontPassProfit == 0.0) totalPushes++
                if (result.placeBetProfit > 0) totalPlaceBetWins++
                if (result.placeBetProfit < 0) totalPlaceBetLosses++
                if (placeBets.isNotEmpty()) totalPlaceBetsPlaced++
            }
        }
        
        val profitLoss = bankroll - initialBankroll
        val profitLossPercent = (profitLoss / initialBankroll) * 100
        
        return SimulationResults(
            totalRounds = allResults.size,
            totalShoes = numShoes,
            finalBankroll = bankroll,
            profitLoss = profitLoss,
            profitLossPercent = profitLossPercent,
            bankrollHistory = bankrollHistory,
            roundResults = allResults,
            passWins = totalPassWins,
            dontPassWins = totalDontPassWins,
            pushes = totalPushes,
            placeBetWins = totalPlaceBetWins,
            placeBetLosses = totalPlaceBetLosses,
            totalPlaceBetsPlaced = totalPlaceBetsPlaced
        )
    }
    
    /**
     * Run multiple simulations and return profit/loss percentages
     */
    fun runMultipleSimulations(
        numSimulations: Int,
        numShoes: Int,
        numRoundsPerShoe: Int,
        dontPassBet: Double,
        placeBets: Map<Int, Double>,
        initialBankroll: Double
    ): List<Double> {
        val results = mutableListOf<Double>()
        for (sim in 1..numSimulations) {
            val simResult = runSimulation(numShoes, numRoundsPerShoe, dontPassBet, placeBets, initialBankroll)
            results.add(simResult.profitLossPercent)
        }
        return results
    }
}
