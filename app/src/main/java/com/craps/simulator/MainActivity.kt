package com.craps.simulator

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var game: CrapsGame
    private var selectedChip: Double = 25.0

    // Header
    private lateinit var tvBankroll: TextView
    private lateinit var tvOnTable: TextView
    private lateinit var tvRound: TextView
    private lateinit var tvPoint: TextView

    // Status
    private lateinit var tvStatus: TextView
    private lateinit var tvDetails: TextView

    // Dice
    private lateinit var tvDie1: TextView
    private lateinit var tvDie2: TextView
    private lateinit var tvSum: TextView

    // Bet buttons
    private lateinit var btnPass: Button
    private lateinit var btnDontPass: Button
    private val placeButtons = mutableMapOf<Int, Button>()

    // Chip buttons
    private val chipButtons = mutableListOf<Button>()
    private val chipValues = listOf(5.0, 10.0, 25.0, 100.0, 500.0)

    // Actions
    private lateinit var btnRoll: Button
    private lateinit var btnClear: Button
    private lateinit var btnNewGame: Button

    // History
    private lateinit var tvHistory: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        game = CrapsGame(1000.0)
        bindViews()
        setupChipButtons()
        setupBetButtons()
        setupActionButtons()
        showNewGameDialog(firstLaunch = true)  // always ask bankroll on start
    }

    private fun bindViews() {
        tvBankroll   = findViewById(R.id.tvBankroll)
        tvOnTable    = findViewById(R.id.tvOnTable)
        tvRound      = findViewById(R.id.tvRound)
        tvPoint      = findViewById(R.id.tvPoint)
        tvStatus     = findViewById(R.id.tvStatus)
        tvDetails    = findViewById(R.id.tvDetails)
        tvDie1       = findViewById(R.id.tvDie1)
        tvDie2       = findViewById(R.id.tvDie2)
        tvSum        = findViewById(R.id.tvSum)
        btnPass      = findViewById(R.id.btnPass)
        btnDontPass  = findViewById(R.id.btnDontPass)
        placeButtons[4]  = findViewById(R.id.btnPlace4)
        placeButtons[5]  = findViewById(R.id.btnPlace5)
        placeButtons[6]  = findViewById(R.id.btnPlace6)
        placeButtons[8]  = findViewById(R.id.btnPlace8)
        placeButtons[9]  = findViewById(R.id.btnPlace9)
        placeButtons[10] = findViewById(R.id.btnPlace10)
        chipButtons.add(findViewById(R.id.btnChip5))
        chipButtons.add(findViewById(R.id.btnChip10))
        chipButtons.add(findViewById(R.id.btnChip25))
        chipButtons.add(findViewById(R.id.btnChip100))
        chipButtons.add(findViewById(R.id.btnChip500))
        btnRoll    = findViewById(R.id.btnRoll)
        btnClear   = findViewById(R.id.btnClear)
        btnNewGame = findViewById(R.id.btnNewGame)
        tvHistory  = findViewById(R.id.tvHistory)
    }

    private fun setupChipButtons() {
        chipButtons.forEachIndexed { i, btn ->
            btn.setOnClickListener { selectedChip = chipValues[i]; updateChipSelection() }
        }
        updateChipSelection()
    }

    private fun updateChipSelection() {
        chipButtons.forEachIndexed { i, btn ->
            val active = chipValues[i] == selectedChip
            btn.backgroundTintList = ColorStateList.valueOf(
                if (active) Color.parseColor("#FFD700") else Color.parseColor("#455A64")
            )
            btn.setTextColor(if (active) Color.BLACK else Color.WHITE)
        }
    }

    private fun setupBetButtons() {
        btnPass.setOnClickListener { placeBet("pass") }
        btnDontPass.setOnClickListener { placeBet("dontPass") }
        // Long press removes the bet
        btnPass.setOnLongClickListener { game.removeBet("pass"); updateUI(null); true }
        btnDontPass.setOnLongClickListener { game.removeBet("dontPass"); updateUI(null); true }
        listOf(4, 5, 6, 8, 9, 10).forEach { num ->
            placeButtons[num]?.setOnClickListener { placeBet("place$num") }
            placeButtons[num]?.setOnLongClickListener { game.removeBet("place$num"); updateUI(null); true }
        }
    }

    private fun placeBet(key: String) {
        val error = game.addBet(key, selectedChip)
        if (error.isNotEmpty()) Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
        updateUI(null)
    }

    private fun setupActionButtons() {
        btnRoll.setOnClickListener {
            if (!game.canRoll()) {
                Toast.makeText(this, "Place at least one bet first!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val result = game.roll()
            updateUI(result)
        }
        btnClear.setOnClickListener { game.clearAllBets(); updateUI(null) }
        btnNewGame.setOnClickListener { showNewGameDialog() }
        findViewById<Button>(R.id.btnSimulate).setOnClickListener {
            startActivity(Intent(this, SimulateActivity::class.java))
        }
    }

    private fun showNewGameDialog(firstLaunch: Boolean = false) {
        val labels  = arrayOf("$100", "$500", "$1,000", "$5,000", "$10,000", "Custom amount…")
        val amounts = doubleArrayOf(100.0, 500.0, 1000.0, 5000.0, 10000.0, -1.0)
        val builder = AlertDialog.Builder(this)
            .setTitle(if (firstLaunch) "Welcome to Craps! Choose your starting bankroll" else "New Game — Choose Bankroll")
            .setItems(labels) { _, which ->
                val chosen = amounts[which]
                if (chosen < 0) {
                    showCustomBankrollDialog()
                } else {
                    startNewGame(chosen)
                }
            }
        if (!firstLaunch) builder.setNegativeButton("Cancel", null)
        builder.show()
    }

    private fun showCustomBankrollDialog() {
        val input = android.widget.EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Enter amount (e.g. 2500)"
            setPadding(50, 30, 50, 30)
        }
        AlertDialog.Builder(this)
            .setTitle("Custom Starting Bankroll")
            .setView(input)
            .setPositiveButton("Start") { _, _ ->
                val amount = input.text.toString().toDoubleOrNull()
                if (amount != null && amount >= 10) {
                    startNewGame(amount)
                } else {
                    Toast.makeText(this, "Please enter a valid amount (min $10)", Toast.LENGTH_SHORT).show()
                    showCustomBankrollDialog()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun startNewGame(bankroll: Double) {
        game.reset(bankroll)
        tvDie1.text = "🎲"
        tvDie2.text = ""
        tvSum.text  = ""
        updateUI(null)
    }

    private fun tintBtn(btn: Button, color: String) {
        btn.backgroundTintList = ColorStateList.valueOf(Color.parseColor(color))
    }

    private fun updateUI(result: RollResult?) {
        // Header
        tvBankroll.text = "💰 $${"%,.0f".format(game.bankroll)}"
        val onTable = game.getTotalOnTable()
        tvOnTable.text = if (onTable > 0) "On table: $${"%,.0f".format(onTable)}" else ""
        tvRound.text = "Round ${game.roundNumber}"
        tvPoint.text = if (game.point > 0) "● Point: ${game.point}" else "Come-Out"

        // Status
        if (result != null) {
            tvStatus.text = result.headline
            tvStatus.setTextColor(when {
                result.netChange > 0  -> Color.parseColor("#76FF03")
                result.netChange < 0  -> Color.parseColor("#FF5252")
                else                  -> Color.WHITE
            })
            tvDetails.text = result.details
            tvDetails.visibility = if (result.details.isNotEmpty()) View.VISIBLE else View.GONE
            tvDie1.text = game.diceChar(result.die1)
            tvDie2.text = game.diceChar(result.die2)
            tvSum.text  = "= ${result.total}"
        } else {
            val msg = when (game.phase) {
                GamePhase.COME_OUT   -> "Place Pass or Don't Pass bet, then roll"
                GamePhase.POINT_PHASE -> "🎯 Point is ${game.point} — add place bets or roll"
                GamePhase.GAME_OVER  -> "💸 GAME OVER — tap New Game"
            }
            tvStatus.text = msg
            tvStatus.setTextColor(Color.WHITE)
            tvDetails.visibility = View.GONE
        }

        // Pass button
        val passBet = game.getBet("pass")
        btnPass.text = "PASS LINE\n$${"%.0f".format(passBet)}"
        btnPass.alpha = if (game.canPlaceBet("pass")) 1.0f else 0.6f
        tintBtn(btnPass, if (passBet > 0) "#FF8F00" else "#2E7D32")

        // Don't Pass button
        val dpBet = game.getBet("dontPass")
        btnDontPass.text = "DON'T PASS\n$${"%.0f".format(dpBet)}"
        btnDontPass.alpha = if (game.canPlaceBet("dontPass")) 1.0f else 0.6f
        tintBtn(btnDontPass, if (dpBet > 0) "#FF8F00" else "#C62828")

        // Place bet buttons
        listOf(4, 5, 6, 8, 9, 10).forEach { num ->
            val btn = placeButtons[num] ?: return@forEach
            val bet = game.getBet("place$num")
            val odds = when (num) { 4, 10 -> "9:5"; 5, 9 -> "7:5"; else -> "7:6" }
            btn.text = "$num  ($odds)\n$${"%.0f".format(bet)}"
            btn.alpha = if (game.canPlaceBet("place$num")) 1.0f else 0.6f
            tintBtn(btn, if (bet > 0) "#FF8F00" else "#1565C0")
        }

        // Roll button
        btnRoll.isEnabled = game.canRoll()
        btnRoll.alpha = if (game.canRoll()) 1.0f else 0.5f

        // History
        tvHistory.text = game.rollHistory.take(30).joinToString("\n")
    }
}
