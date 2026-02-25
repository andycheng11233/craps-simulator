package com.craps.simulator

import kotlin.random.Random

enum class GamePhase { COME_OUT, POINT_PHASE, GAME_OVER }

data class RollResult(
    val die1: Int,
    val die2: Int,
    val total: Int,
    val headline: String,
    val details: String,
    val netChange: Double,
    val roundEnded: Boolean
)

/**
 * Interactive craps game engine.
 *
 * Accounting: bankroll = cash in hand. When a bet is placed, it is deducted from
 * bankroll and stored in bets map (chips on table). When a bet wins, bankroll receives
 * bet*2 (return + profit). When it loses, nothing happens (already deducted).
 *
 * Place bets persist between rounds:
 *   - COME_OUT phase: place bets are dormant (not resolved by 7/11/craps)
 *   - POINT_PHASE: place bets are active; hit number pays out, bet stays; 7 clears all
 */
class CrapsGame(private val startBankroll: Double = 1000.0) {

    var bankroll: Double = startBankroll
        private set
    var phase: GamePhase = GamePhase.COME_OUT
        private set
    var point: Int = 0
        private set
    var roundNumber: Int = 0
        private set

    // bets[key] = chip amount on table (deducted from bankroll when placed)
    // keys: "pass", "dontPass", "place4", "place5", "place6", "place8", "place9", "place10"
    private val bets = mutableMapOf<String, Double>()
    val rollHistory = mutableListOf<String>()

    fun getBet(key: String): Double = bets[key] ?: 0.0
    fun getTotalOnTable(): Double = bets.values.sum()

    fun canPlaceBet(key: String): Boolean {
        if (bankroll <= 0 || phase == GamePhase.GAME_OVER) return false
        return when {
            key == "pass" || key == "dontPass" -> phase == GamePhase.COME_OUT
            key.startsWith("place") -> phase == GamePhase.POINT_PHASE
            else -> false
        }
    }

    /** Returns error string, or empty string on success. */
    fun addBet(key: String, amount: Double): String {
        if (phase == GamePhase.GAME_OVER) return "Game over — start a new game"
        if (!canPlaceBet(key)) return when {
            key.startsWith("place") && phase == GamePhase.COME_OUT ->
                "Place bets only available after point is set"
            (key == "pass" || key == "dontPass") && phase == GamePhase.POINT_PHASE ->
                "Pass/Don't Pass only on come-out roll"
            else -> "Cannot place that bet right now"
        }
        if (amount > bankroll) return "Not enough funds! Available: $${bankroll.toInt()}"
        bets[key] = (bets[key] ?: 0.0) + amount
        bankroll -= amount
        return ""
    }

    fun removeBet(key: String) {
        val amt = bets[key] ?: return
        bankroll += amt
        bets.remove(key)
    }

    fun clearAllBets() {
        bankroll += bets.values.sum()
        bets.clear()
    }

    fun canRoll(): Boolean = bets.isNotEmpty() && phase != GamePhase.GAME_OVER

    fun roll(): RollResult {
        val die1 = Random.nextInt(1, 7)
        val die2 = Random.nextInt(1, 7)
        val total = die1 + die2
        var netChange = 0.0
        val parts = mutableListOf<String>()
        val headline: String
        var roundEnded = false

        when (phase) {
            GamePhase.COME_OUT -> {
                val passAmt = bets["pass"] ?: 0.0
                val dpAmt = bets["dontPass"] ?: 0.0
                // Place bets are OFF on come-out — not resolved

                when (total) {
                    7, 11 -> {
                        if (passAmt > 0) { netChange += passAmt * 2; parts.add("Pass +$${passAmt.toInt()}") }
                        if (dpAmt > 0)  { parts.add("Don't Pass -$${dpAmt.toInt()}") }
                        bets.remove("pass"); bets.remove("dontPass")
                        headline = "🎉 Natural $total! Pass Line wins!"
                        roundEnded = true
                    }
                    2, 3 -> {
                        if (dpAmt > 0) { netChange += dpAmt * 2; parts.add("Don't Pass +$${dpAmt.toInt()}") }
                        if (passAmt > 0) { parts.add("Pass -$${passAmt.toInt()}") }
                        bets.remove("pass"); bets.remove("dontPass")
                        headline = "💀 Craps $total! Don't Pass wins!"
                        roundEnded = true
                    }
                    12 -> {
                        if (dpAmt > 0) { netChange += dpAmt; parts.add("Don't Pass PUSH") }
                        if (passAmt > 0) { parts.add("Pass -$${passAmt.toInt()}") }
                        bets.remove("pass"); bets.remove("dontPass")
                        headline = "⚖️ Boxcars 12 — Pass loses, Don't Pass pushes"
                        roundEnded = true
                    }
                    else -> {
                        point = total
                        phase = GamePhase.POINT_PHASE
                        headline = "🎯 Point is $point! Add place bets or roll."
                        roundEnded = false
                    }
                }
            }

            GamePhase.POINT_PHASE -> {
                val passAmt = bets["pass"] ?: 0.0
                val dpAmt = bets["dontPass"] ?: 0.0

                when (total) {
                    7 -> {
                        // Seven out — Don't Pass wins, Pass and all place bets lose
                        if (dpAmt > 0) { netChange += dpAmt * 2; parts.add("Don't Pass +$${dpAmt.toInt()}") }
                        if (passAmt > 0) parts.add("Pass -$${passAmt.toInt()}")
                        val placeLost = listOf(4,5,6,8,9,10).sumOf { bets["place$it"] ?: 0.0 }
                        if (placeLost > 0) parts.add("Place bets -$${placeLost.toInt()}")
                        bets.clear()
                        headline = "💀 SEVEN OUT! Table cleared."
                        roundEnded = true
                        phase = GamePhase.COME_OUT
                        point = 0
                    }
                    point -> {
                        // Point made — Pass wins, Don't Pass loses
                        if (passAmt > 0) { netChange += passAmt * 2; parts.add("Pass +$${passAmt.toInt()}") }
                        if (dpAmt > 0) parts.add("Don't Pass -$${dpAmt.toInt()}")
                        bets.remove("pass"); bets.remove("dontPass")
                        // Resolve place bet on the point number
                        val placeAmt = bets["place$point"] ?: 0.0
                        if (placeAmt > 0) {
                            val payout = placePayout(total, placeAmt)
                            netChange += placeAmt + payout
                            parts.add("Place $point +$${payout.toInt()}")
                            bets.remove("place$point")
                        }
                        // Return remaining place bets (dormant until next point established)
                        // They stay in bets map — just deactivate by returning to come-out phase
                        headline = "🎉 POINT $point MADE! Pass wins!"
                        roundEnded = true
                        phase = GamePhase.COME_OUT
                        point = 0
                    }
                    else -> {
                        // Check place bet on this number
                        val placeAmt = bets["place$total"] ?: 0.0
                        if (placeAmt > 0) {
                            val payout = placePayout(total, placeAmt)
                            netChange += payout  // winnings only — bet stays on table
                            parts.add("Place $total +$${payout.toInt()}")
                            headline = "✨ $total hits! Place $total collects!"
                        } else {
                            headline = "Rolled $total — keep rolling for $point..."
                        }
                        roundEnded = false
                    }
                }
            }

            GamePhase.GAME_OVER -> {
                return RollResult(die1, die2, total, "Game Over!", "Start a new game.", 0.0, false)
            }
        }

        bankroll += netChange

        if (bankroll <= 0 && bets.isEmpty()) {
            bankroll = 0.0
            phase = GamePhase.GAME_OVER
        }

        val netStr = if (netChange >= 0) "+${"%.0f".format(netChange)}" else "${"%.0f".format(netChange)}"
        rollHistory.add(0, "${diceChar(die1)}${diceChar(die2)} ($total)  $netStr  $headline")
        if (rollHistory.size > 100) rollHistory.removeAt(rollHistory.size - 1)
        if (roundEnded) roundNumber++

        return RollResult(die1, die2, total, headline, parts.joinToString("   "), netChange, roundEnded)
    }

    private fun placePayout(number: Int, betAmount: Double): Double = when (number) {
        4, 10 -> betAmount * 9.0 / 5.0
        5, 9  -> betAmount * 7.0 / 5.0
        6, 8  -> betAmount * 7.0 / 6.0
        else  -> 0.0
    }

    fun diceChar(n: Int) = when (n) {
        1 -> "⚀"; 2 -> "⚁"; 3 -> "⚂"; 4 -> "⚃"; 5 -> "⚄"; 6 -> "⚅"; else -> "?"
    }

    fun reset(newBankroll: Double = startBankroll) {
        bankroll = newBankroll
        phase = GamePhase.COME_OUT
        point = 0
        roundNumber = 0
        bets.clear()
        rollHistory.clear()
    }
}
