package com.example.calculator
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var tvExpression: TextView

    private var currentInput = ""
    private var operator = ""
    private var firstOperand = 0.0
    private var isNewInput = false
    private var justEvaluated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)
        tvExpression = findViewById(R.id.tvExpression)

        // Number buttons
        val numberIds = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        numberIds.forEach { (id, digit) ->
            findViewById<Button>(id).setOnClickListener { appendDigit(digit) }
        }

        // Operator buttons
        findViewById<Button>(R.id.btnAdd).setOnClickListener { setOperator("+") }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { setOperator("−") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { setOperator("×") }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { setOperator("÷") }

        // Special buttons
        findViewById<Button>(R.id.btnClear).setOnClickListener { clear() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { toggleSign() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { percentage() }
        findViewById<Button>(R.id.btnDecimal).setOnClickListener { appendDecimal() }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { evaluate() }
    }

    // ── Input handling ──────────────────────────────────────────

    private fun appendDigit(digit: String) {
        if (justEvaluated) { currentInput = ""; justEvaluated = false }
        if (isNewInput)    { currentInput = ""; isNewInput = false }
        if (currentInput == "0" && digit != ".") currentInput = ""
        currentInput += digit
        tvResult.text = currentInput
    }

    private fun appendDecimal() {
        if (justEvaluated) { currentInput = "0"; justEvaluated = false }
        if (isNewInput)    { currentInput = "0"; isNewInput = false }
        if (!currentInput.contains(".")) {
            if (currentInput.isEmpty()) currentInput = "0"
            currentInput += "."
            tvResult.text = currentInput
        }
    }

    private fun setOperator(op: String) {
        if (currentInput.isNotEmpty() && !isNewInput) {
            if (operator.isNotEmpty()) evaluate(silent = true)
            else firstOperand = currentInput.toDouble()
        }
        operator      = op
        isNewInput    = true
        justEvaluated = false
        tvExpression.text = "${formatNumber(firstOperand)} $operator"
    }

    private fun evaluate(silent: Boolean = false) {
        if (currentInput.isEmpty() || operator.isEmpty()) return
        val second = currentInput.toDouble()
        val result = when (operator) {
            "+"  -> firstOperand + second
            "−"  -> firstOperand - second
            "×"  -> firstOperand * second
            "÷"  -> {
                if (second == 0.0) { tvResult.text = "Error"; clear(); return }
                firstOperand / second
            }
            else -> return
        }
        if (!silent) {
            tvExpression.text =
                "${formatNumber(firstOperand)} $operator ${formatNumber(second)} ="
        }
        firstOperand  = result
        currentInput  = formatNumber(result)
        operator      = ""
        isNewInput    = true
        justEvaluated = !silent
        tvResult.text = currentInput
    }

    // ── Operations ──────────────────────────────────────────────

    private fun clear() {
        currentInput  = ""
        operator      = ""
        firstOperand  = 0.0
        isNewInput    = false
        justEvaluated = false
        tvResult.text     = "0"
        tvExpression.text = ""
    }

    private fun toggleSign() {
        if (currentInput.isEmpty() || currentInput == "0") return
        val value = currentInput.toDouble() * -1
        currentInput  = formatNumber(value)
        tvResult.text = currentInput
    }

    private fun percentage() {
        if (currentInput.isEmpty()) return
        val value = currentInput.toDouble() / 100.0
        currentInput  = formatNumber(value)
        tvResult.text = currentInput
    }

    // ── Helper ──────────────────────────────────────────────────

    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            "%.9f".format(value).trimEnd('0').trimEnd('.')
        }
    }
}