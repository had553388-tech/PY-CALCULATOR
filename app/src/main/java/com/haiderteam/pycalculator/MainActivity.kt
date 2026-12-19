package com.haiderteam.pycalculator

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.DecimalFormat
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val navy = Color.rgb(9, 14, 31)
    private val panel = Color.rgb(20, 29, 53)
    private val blue = Color.rgb(35, 91, 190)
    private val white = Color.rgb(237, 243, 255)
    private val muted = Color.rgb(151, 169, 201)
    private lateinit var expression: EditText
    private lateinit var result: TextView
    private lateinit var historyList: LinearLayout
    private var lastAnswer = 0.0
    private val prefs by lazy { getSharedPreferences("py_calculator", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        window.decorView.systemUiVisibility = 0
        buildScreen()
        refreshHistory()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(10))
            setBackgroundColor(navy)
        }
        root.addView(label("PY CALCULATOR", 21f, white, true).apply {
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(42)))

        expression = EditText(this).apply {
            textSize = 23f
            setTextColor(white)
            setHintTextColor(muted)
            hint = "اكتب العملية الحسابية"
            isSingleLine = true
            textDirection = View.TEXT_DIRECTION_LTR
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setPadding(dp(12), 0, dp(12), 0)
            background = rounded(panel, 12)
            isFocusableInTouchMode = true
        }
        root.addView(expression, LinearLayout.LayoutParams(-1, dp(58)).apply {
            topMargin = dp(8)
        })

        result = label("0", 29f, Color.rgb(93, 165, 255), true).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("PY CALCULATOR result", text))
                android.widget.Toast.makeText(this@MainActivity, "تم نسخ النتيجة", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(result, LinearLayout.LayoutParams(-1, dp(52)))

        val keys = listOf(
            listOf("sin(", "cos(", "tan(", "√("),
            listOf("asin(", "acos(", "atan(", "log("),
            listOf("ln(", "π", "e", "fact("),
            listOf("(", ")", "^", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "⌫"),
            listOf("AC", "%", "Ans", "=")
        )
        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = keys.size
            useDefaultMargins = false
        }
        keys.forEach { row ->
            row.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = 16f
                    setTextColor(white)
                    isAllCaps = false
                    typeface = Typeface.DEFAULT_BOLD
                    background = rounded(if (key == "=") blue else panel, 10)
                    setPadding(0, 0, 0, 0)
                    setOnClickListener { press(key) }
                }
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(43)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(3), dp(3), dp(3), dp(3))
                }
                grid.addView(button, params)
            }
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1.0f))

        root.addView(label("سجل العمليات", 14f, muted, true).apply {
            gravity = Gravity.CENTER_VERTICAL
        }, LinearLayout.LayoutParams(-1, dp(30)))

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            isVerticalScrollBarEnabled = true
        }
        historyList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(historyList)
        root.addView(scroll, LinearLayout.LayoutParams(-1, dp(112)))
        setContentView(root)
    }

    private fun press(key: String) {
        val current = expression.text.toString()
        when (key) {
            "AC" -> { expression.setText(""); result.text = "0" }
            "⌫" -> expression.setText(current.dropLast(1))
            "=" -> solve()
            "Ans" -> insert("Ans")
            "π" -> insert("pi")
            "√(" -> insert("sqrt(")
            "±" -> expression.setText(if (current.startsWith("-")) current.drop(1) else "-$current")
            "%" -> insert("/100")
            "×" -> insert("*")
            "÷" -> insert("/")
            "−" -> insert("-")
            else -> insert(key)
        }
        expression.setSelection(expression.text.length)
    }

    private fun insert(value: String) {
        val start = expression.selectionStart.coerceAtLeast(0)
        val end = expression.selectionEnd.coerceAtLeast(start)
        expression.text.replace(start, end, value)
    }

    private fun solve() {
        val source = expression.text.toString()
        try {
            val value = CalculatorEngine.calculate(source, lastAnswer)
            lastAnswer = value
            val formatted = DecimalFormat("0.############").format(value)
            result.text = formatted
            saveHistory(source, formatted)
            refreshHistory()
            (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
                .hideSoftInputFromWindow(expression.windowToken, 0)
        } catch (error: Exception) {
            result.text = error.message ?: "خطأ بالحساب"
        }
    }

    private fun saveHistory(source: String, answer: String) {
        val entries = readHistory()
        entries.put(JSONObject().put("expression", source).put("result", answer))
        while (entries.length() > 100) entries.remove(0)
        prefs.edit().putString("history", entries.toString()).apply()
    }

    private fun readHistory(): JSONArray {
        return try { JSONArray(prefs.getString("history", "[]")) }
        catch (_: Exception) { JSONArray() }
    }

    private fun refreshHistory() {
        historyList.removeAllViews()
        val entries = readHistory()
        for (i in entries.length() - 1 downTo 0) {
            val item = entries.optJSONObject(i) ?: continue
            val source = item.optString("expression")
            val answer = item.optString("result")
            val row = TextView(this).apply {
                text = "$source  =  $answer"
                textSize = 13f
                setTextColor(white)
                gravity = Gravity.CENTER_VERTICAL or Gravity.END
                setPadding(dp(10), 0, dp(10), 0)
                background = rounded(panel, 8)
                setOnClickListener {
                    expression.setText(source)
                    expression.setSelection(expression.text.length)
                }
            }
            historyList.addView(row, LinearLayout.LayoutParams(-1, dp(34)).apply {
                bottomMargin = dp(4)
            })
        }
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
