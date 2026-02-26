package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.round

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var btnAC: Button

    private var currentInput = ""
    private var lastNumber = 0.0
    private var secondNumber = 0.0
    private var operation = ""
    private var lastOperation = ""
    private var justCalculated = false
    private var acMode = true // true = "AC", false = "C"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)
        btnAC = findViewById(R.id.btnAC)

        // Números
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        numberButtons.forEach { id ->
            findViewById<Button>(id).setOnClickListener { onNumberClick(it as Button) }
        }

        // Operações básicas
        findViewById<Button>(R.id.btnPlus).setOnClickListener { onOperatorClick("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { onOperatorClick("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperatorClick("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperatorClick("÷") }

        // Funções
        findViewById<Button>(R.id.btnEqual).setOnClickListener { onEqualClick() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { toggleSign() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { applyPercent() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { addDecimal() }

        btnAC.setOnClickListener { onACClick() }

        // --- Botões da Lei de Ohm ---
        findViewById<Button>(R.id.btnV).setOnClickListener { calcularTensao() }
        findViewById<Button>(R.id.btnI).setOnClickListener { calcularCorrente() }
        findViewById<Button>(R.id.btnR).setOnClickListener { calcularResistencia() }

        updateDisplay("0")
    }

    // === Funções da calculadora ===

    private fun onNumberClick(button: Button) {
        if (justCalculated) {
            currentInput = ""
            justCalculated = false
        }

        if (acMode) {
            btnAC.text = "C"
            acMode = false
        }

        if (currentInput == "0" && button.text != ",") {
            currentInput = button.text.toString()
        } else {
            currentInput += button.text
        }

        updateDisplay(currentInput)
    }

    private fun onOperatorClick(op: String) {
        if (currentInput.isEmpty()) return
        lastNumber = currentInput.replace(",", ".").toDouble()
        operation = op
        currentInput = ""
        justCalculated = false
    }

    private fun onEqualClick() {
        if (operation.isEmpty() && lastOperation.isEmpty()) return

        if (!justCalculated) {
            secondNumber = if (currentInput.isNotEmpty())
                currentInput.replace(",", ".").toDouble()
            else secondNumber
            lastOperation = operation
        }

        val result = when (lastOperation) {
            "+" -> lastNumber + secondNumber
            "-" -> lastNumber - secondNumber
            "×" -> lastNumber * secondNumber
            "÷" -> if (secondNumber != 0.0) lastNumber / secondNumber else Double.NaN
            else -> 0.0
        }

        lastNumber = result
        updateDisplay(formatResult(result))
        currentInput = formatResult(result)
        justCalculated = true
    }

    private fun onACClick() {
        if (acMode) clearAll() else clearCurrent()
    }

    private fun clearCurrent() {
        currentInput = ""
        updateDisplay("0")
        btnAC.text = "AC"
        acMode = true
    }

    private fun clearAll() {
        currentInput = ""
        lastNumber = 0.0
        secondNumber = 0.0
        operation = ""
        lastOperation = ""
        justCalculated = false
        btnAC.text = "AC"
        acMode = true
        updateDisplay("0")
    }

    private fun toggleSign() {
        if (currentInput.isEmpty()) return
        val num = currentInput.replace(",", ".").toDouble() * -1
        currentInput = formatResult(num)
        updateDisplay(currentInput)
    }

    private fun applyPercent() {
        if (currentInput.isEmpty()) return
        val num = currentInput.replace(",", ".").toDouble() / 100
        currentInput = formatResult(num)
        updateDisplay(currentInput)
    }

    private fun addDecimal() {
        if (!currentInput.contains(",")) {
            if (currentInput.isEmpty()) currentInput = "0"
            currentInput += ","
            updateDisplay(currentInput)
        }
    }

    private fun updateDisplay(value: String) {
        tvResult.text = value
    }

    private fun formatResult(value: Double): String {
        val rounded = round(value * 1_000_000) / 1_000_000
        val text = if (rounded % 1 == 0.0)
            rounded.toInt().toString()
        else
            rounded.toString()
        return text.replace(".", ",")
    }

    // === LEI DE OHM ===

    private fun calcularTensao() {
        showOhmDialog("V", "Corrente (I em A)", "Resistência (R em Ω)") { i, r ->
            val result = i * r
            showResultDialog("Tensão", "V = I × R = $i × $r = ${formatResult(result)} V")
        }
    }

    private fun calcularCorrente() {
        showOhmDialog("I", "Tensão (V em V)", "Resistência (R em Ω)") { v, r ->
            val result = if (r != 0.0) v / r else Double.NaN
            showResultDialog("Corrente", "I = V ÷ R = $v ÷ $r = ${formatResult(result)} A")
        }
    }

    private fun calcularResistencia() {
        showOhmDialog("R", "Tensão (V em V)", "Corrente (I em A)") { v, i ->
            val result = if (i != 0.0) v / i else Double.NaN
            showResultDialog("Resistência", "R = V ÷ I = $v ÷ $i = ${formatResult(result)} Ω")
        }
    }

    private fun showOhmDialog(
        title: String,
        campo1: String,
        campo2: String,
        calcular: (Double, Double) -> Unit
    ) {
        val layout = layoutInflater.inflate(R.layout.dialog_ohm, null)
        val campoA = layout.findViewById<TextView>(R.id.etCampoA)
        val campoB = layout.findViewById<TextView>(R.id.etCampoB)

        AlertDialog.Builder(this)
            .setTitle("Calcular $title")
            .setView(layout)
            .setPositiveButton("Calcular") { _, _ ->
                val a = campoA.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
                val b = campoB.text.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
                calcular(a, b)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showResultDialog(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
        updateDisplay(mensagem.split("=").last().trim())
    }
}