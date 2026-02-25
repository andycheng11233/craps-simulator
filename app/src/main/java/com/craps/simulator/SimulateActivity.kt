package com.craps.simulator

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SimulateActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var statsText: TextView
    private lateinit var runManualBtn: Button
    private lateinit var optimizeBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simulate)

        val bankrollInput  = findViewById<EditText>(R.id.bankrollInput)
        val sessionsInput  = findViewById<EditText>(R.id.sessionsInput)
        val roundsInput    = findViewById<EditText>(R.id.roundsInput)
        val dontPassInput  = findViewById<EditText>(R.id.dontPassInput)
        val lowerInput     = findViewById<EditText>(R.id.lowerBoundInput)
        val upperInput     = findViewById<EditText>(R.id.upperBoundInput)
        val placeCheck4    = findViewById<CheckBox>(R.id.placeCheck4)
        val placeCheck5    = findViewById<CheckBox>(R.id.placeCheck5)
        val placeCheck6    = findViewById<CheckBox>(R.id.placeCheck6)
        val placeCheck8    = findViewById<CheckBox>(R.id.placeCheck8)
        val placeCheck9    = findViewById<CheckBox>(R.id.placeCheck9)
        val placeCheck10   = findViewById<CheckBox>(R.id.placeCheck10)
        val placeInput4    = findViewById<EditText>(R.id.placeInput4)
        val placeInput5    = findViewById<EditText>(R.id.placeInput5)
        val placeInput6    = findViewById<EditText>(R.id.placeInput6)
        val placeInput8    = findViewById<EditText>(R.id.placeInput8)
        val placeInput9    = findViewById<EditText>(R.id.placeInput9)
        val placeInput10   = findViewById<EditText>(R.id.placeInput10)
        runManualBtn       = findViewById(R.id.runManualBtn)
        optimizeBtn        = findViewById(R.id.optimizeBtn)
        progressBar        = findViewById(R.id.progressBar)
        progressText       = findViewById(R.id.progressText)
        statsText          = findViewById(R.id.statsText)

        findViewById<Button>(R.id.backBtn).setOnClickListener { finish() }

        // ── Run Manual ──────────────────────────────────────────────────
        runManualBtn.setOnClickListener {
            val bankroll      = parseDouble(bankrollInput,  1000.0) ?: return@setOnClickListener
            val numSessions   = parseInt(sessionsInput,     300)    ?: return@setOnClickListener
            val roundsPerSess = parseInt(roundsInput,       30)     ?: return@setOnClickListener
            val dontPassBet   = parseDouble(dontPassInput,  0.0)    ?: 0.0
            val lowerBound    = parseDouble(lowerInput,     -5.0)   ?: -5.0
            val upperBound    = parseDouble(upperInput,      5.0)   ?: 5.0

            if (bankroll <= 0 || numSessions <= 0 || roundsPerSess <= 0) {
                toast("Values must be positive"); return@setOnClickListener
            }

            val placeBets = buildPlaceBets(placeInput4, placeInput5, placeInput6,
                                           placeInput8, placeInput9, placeInput10)

            setRunning(true, "Running $numSessions sessions…")

            Thread {
                try {
                    val results = CrapsSimulator().runMultipleSimulations(
                        numSimulations   = numSessions,
                        numShoes         = 1,
                        numRoundsPerShoe = roundsPerSess,
                        dontPassBet      = dontPassBet,
                        placeBets        = placeBets,
                        initialBankroll  = bankroll
                    )
                    val stats = StrategyOptimizer(bankroll, lowerBound, upperBound)
                        .calculateStats(results)
                    runOnUiThread {
                        statsText.text = formatStats(
                            "Manual Simulation", numSessions, roundsPerSess, bankroll,
                            dontPassBet, placeBets, stats
                        )
                        setRunning(false)
                        toast("Done!")
                    }
                } catch (e: Exception) {
                    runOnUiThread { setRunning(false); toast("Error: ${e.message}") }
                }
            }.start()
        }

        // ── Optimize Strategy ───────────────────────────────────────────
        optimizeBtn.setOnClickListener {
            val bankroll      = parseDouble(bankrollInput,  1000.0) ?: return@setOnClickListener
            val numSessions   = parseInt(sessionsInput,     300)    ?: return@setOnClickListener
            val roundsPerSess = parseInt(roundsInput,       30)     ?: return@setOnClickListener
            val lowerBound    = parseDouble(lowerInput,     -5.0)   ?: -5.0
            val upperBound    = parseDouble(upperInput,      5.0)   ?: 5.0

            if (bankroll <= 0 || numSessions <= 0 || roundsPerSess <= 0) {
                toast("Values must be positive"); return@setOnClickListener
            }

            val selectedNumbers = mutableListOf<Int>().apply {
                if (placeCheck4.isChecked)  add(4)
                if (placeCheck5.isChecked)  add(5)
                if (placeCheck6.isChecked)  add(6)
                if (placeCheck8.isChecked)  add(8)
                if (placeCheck9.isChecked)  add(9)
                if (placeCheck10.isChecked) add(10)
            }

            setRunning(true, "Optimizing… (this takes ~30 seconds)")

            Thread {
                try {
                    val optimizer = StrategyOptimizer(bankroll, lowerBound, upperBound)
                    val strategy  = optimizer.optimizeStrategy(
                        selectedNumbers        = selectedNumbers,
                        numCalibrationSessions = numSessions,
                        numRoundsPerSession    = roundsPerSess,
                        simulator              = CrapsSimulator(),
                        progressCallback       = { p ->
                            runOnUiThread {
                                progressBar.progress = (p.currentCombo * 100 / p.totalCombos)
                                progressText.text = "Testing ${p.currentFraction}  |  Best: ${"%.1f".format(p.bestProbability)}%"
                            }
                        }
                    )
                    val stats = StrategyOptimizer(bankroll, lowerBound, upperBound)
                        .calculateStats(strategy.testResults)
                    runOnUiThread {
                        val dpAmt    = bankroll * strategy.dontPassFraction
                        val placeAmt = bankroll * strategy.placeBetFraction
                        statsText.text = buildString {
                            appendLine("OPTIMIZED STRATEGY  (target ${"%.0f".format(lowerBound)}% to +${"%.0f".format(upperBound)}%)")
                            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
                            appendLine("Don't Pass : ${"%.2f".format(dpAmt)}  (${"%.2f".format(strategy.dontPassFraction*100)}% of bankroll)")
                            appendLine("Place Bets : ${"%.2f".format(placeAmt)}  (${"%.2f".format(strategy.placeBetFraction*100)}% of bankroll)")
                            appendLine("Numbers    : ${selectedNumbers.joinToString(",")}")
                            appendLine()
                            appendLine("$numSessions sessions × $roundsPerSess rounds")
                            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
                            appendLine("Mean       : ${"%+.2f".format(stats["mean"])}%")
                            appendLine("Median     : ${"%+.2f".format(stats["median"])}%")
                            appendLine("Std Dev    : ${"%.2f".format(stats["stdDev"])}%")
                            appendLine("5th pct    : ${"%+.2f".format(stats["p5"])}%")
                            appendLine("95th pct   : ${"%+.2f".format(stats["p95"])}%")
                            append    ("In range   : ${"%.1f".format(stats["probInRange"])}%  ✅")
                        }
                        setRunning(false)
                        toast("Optimization complete!")
                    }
                } catch (e: Exception) {
                    runOnUiThread { setRunning(false); toast("Error: ${e.message}") }
                }
            }.start()
        }
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private fun setRunning(running: Boolean, message: String = "") {
        runManualBtn.isEnabled  = !running
        optimizeBtn.isEnabled   = !running
        progressBar.visibility  = if (running) View.VISIBLE else View.GONE
        progressText.visibility = if (running) View.VISIBLE else View.GONE
        if (running) {
            progressBar.progress = 0
            progressText.text    = message
            statsText.text       = message
        }
    }

    private fun parseDouble(et: EditText, default: Double): Double? {
        val s = et.text.toString().trim()
        if (s.isEmpty()) return default
        return s.toDoubleOrNull() ?: run { toast("Invalid number: ${et.hint}"); null }
    }

    private fun parseInt(et: EditText, default: Int): Int? {
        val s = et.text.toString().trim()
        if (s.isEmpty()) return default
        return s.toIntOrNull() ?: run { toast("Invalid number: ${et.hint}"); null }
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun buildPlaceBets(
        i4: EditText, i5: EditText, i6: EditText,
        i8: EditText, i9: EditText, i10: EditText
    ): Map<Int, Double> = buildMap {
        mapOf(4 to i4, 5 to i5, 6 to i6, 8 to i8, 9 to i9, 10 to i10).forEach { (n, et) ->
            val v = et.text.toString().toDoubleOrNull() ?: 0.0
            if (v > 0) put(n, v)
        }
    }

    private fun formatStats(
        title: String, sessions: Int, rounds: Int, bankroll: Double,
        dpBet: Double, placeBets: Map<Int, Double>, stats: Map<String, Double>
    ): String = buildString {
        appendLine(title)
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        appendLine("$sessions sessions × $rounds rounds")
        appendLine("Bankroll : $${"%.0f".format(bankroll)}")
        if (dpBet > 0)         appendLine("Don't Pass : $${"%.0f".format(dpBet)}")
        if (placeBets.isNotEmpty()) appendLine("Place bets : ${placeBets.entries.joinToString { "${it.key}=$${it.value.toInt()}" }}")
        appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        appendLine("Mean       : ${"%+.2f".format(stats["mean"])}%")
        appendLine("Median     : ${"%+.2f".format(stats["median"])}%")
        appendLine("Std Dev    : ${"%.2f".format(stats["stdDev"])}%")
        appendLine("5th pct    : ${"%+.2f".format(stats["p5"])}%")
        appendLine("95th pct   : ${"%+.2f".format(stats["p95"])}%")
        append    ("In ±5%     : ${"%.1f".format(stats["probInRange"])}%")
    }
}