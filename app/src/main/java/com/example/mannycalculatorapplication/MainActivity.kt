package com.example.mannycalculatorapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mannycalculatorapplication.ui.theme.MannyCalculatorApplicationTheme
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MannyCalculatorApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorApp(modifier: Modifier = Modifier) {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        // Display Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.LightGray,
                textAlign = TextAlign.End,
                maxLines = 2
            )
            Text(
                text = result,
                style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }

        // Buttons Grid
        val buttons = listOf(
            "C", "(", ")", "^", "/",
            "sin", "cos", "tan", "sqrt", "*",
            "log", "ln", "nCr", "nPr", "-",
            "7", "8", "9", "π", "+",
            "4", "5", "6", "E", "!",
            "1", "2", "3", "⌫", "=",
            "0", "."
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().weight(2f, fill = false)
        ) {
            items(buttons) { button ->
                CalculatorButton(
                    text = button,
                    onClick = {
                        when (button) {
                            "C" -> {
                                expression = ""
                                result = ""
                            }
                            "⌫" -> {
                                if (expression.isNotEmpty()) {
                                    expression = expression.dropLast(1)
                                }
                            }
                            "=" -> {
                                if (expression.isNotEmpty()) {
                                    result = evaluateExpression(expression)
                                }
                            }
                            "sin", "cos", "tan", "sqrt", "log", "ln" -> {
                                expression += "$button("
                            }
                            "nCr", "nPr" -> expression += button
                            "π" -> expression += "PI"
                            "E" -> expression += "E"
                            "!" -> expression += "!"
                            else -> {
                                expression += button
                            }
                        }
                    },
                    color = getButtonColor(button)
                )
            }
        }
    }
}

@Composable
fun CalculatorButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = if (text.length > 3) 14.sp else 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

fun getButtonColor(button: String): Color {
    return when (button) {
        "C", "⌫" -> Color(0xFFF44336) // Red
        "/", "*", "-", "+", "=", "^" -> Color(0xFFFF9800) // Orange
        "sin", "cos", "tan", "sqrt", "log", "ln", "!", "(", ")", "nCr", "nPr" -> Color(0xFF2196F3) // Blue
        "π", "E" -> Color(0xFF9C27B0) // Purple
        else -> Color(0xFF333333) // Dark Gray
    }
}

// Simple expression evaluator
fun evaluateExpression(expr: String): String {
    return try {
        val result = object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < expr.length) expr[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else return x
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) x /= parseFactor() // division
                    else if (eat('n'.code)) {
                        if (eat('C'.code) && eat('r'.code)) {
                            val r = parseFactor()
                            x = nCr(x, r)
                        } else if (eat('P'.code) && eat('r'.code)) {
                            val r = parseFactor()
                            x = nPr(x, r)
                        } else return x
                    } else return x
                }
            }

            fun nCr(n: Double, r: Double): Double {
                return factorial(n) / (factorial(r) * factorial(n - r))
            }

            fun nPr(n: Double, r: Double): Double {
                return factorial(n) / factorial(n - r)
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
                    while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, pos).toDouble()
                } else if (ch >= 'A'.code && ch <= 'Z'.code) { // constants
                    while (ch >= 'A'.code && ch <= 'Z'.code) nextChar()
                    val constant = expr.substring(startPos, pos)
                    x = when (constant) {
                        "PI" -> PI
                        "E" -> E
                        else -> throw RuntimeException("Unknown constant: $constant")
                    }
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = expr.substring(startPos, pos)
                    x = parseFactor()
                    x = when (func) {
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "sinh" -> sinh(x)
                        "cosh" -> cosh(x)
                        "tanh" -> tanh(x)
                        "sqrt" -> sqrt(x)
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }

                if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation
                if (eat('!'.code)) { // factorial
                    x = factorial(x)
                }

                return x
            }

            fun factorial(n: Double): Double {
                if (n < 0) throw RuntimeException("Factorial of negative number")
                if (n == 0.0) return 1.0
                var res = 1.0
                for (i in 1..n.toInt()) res *= i
                return res
            }
        }.parse()
        
        if (result == result.toLong().toDouble()) {
            result.toLong().toString()
        } else {
            result.toString()
        }
    } catch (e: Exception) {
        "Error"
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    MannyCalculatorApplicationTheme {
        CalculatorApp()
    }
}
