package com.matemision.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import kotlin.random.Random

class MainActivity : Activity() {
    private val bg = Color.rgb(16, 24, 39)
    private val panel = Color.rgb(30, 41, 59)
    private val gold = Color.rgb(246, 183, 60)
    private val white = Color.WHITE
    private var points = 0
    private var currentTopic = ""
    private var currentAnswer = ""
    private var currentExplanation = ""
    private lateinit var root: LinearLayout
    private lateinit var prefs: android.content.SharedPreferences

    private val review = listOf(
        "Criterios de divisibilidad", "Mínimo común múltiplo (MCM)",
        "Máximo común divisor (MCD)", "Potencias", "Sistemas de ecuaciones",
        "Conversiones de unidades", "Gráficas", "Áreas y perímetros compuestos"
    )
    private val newStudy = listOf(
        "Leyes de los exponentes", "Raíz cuadrada",
        "Proporcionalidad inversa", "Notación científica"
    )
    private val explanations = mapOf(
        "Criterios de divisibilidad" to "Un número es divisible entre 2 si termina en cifra par; entre 5 si termina en 0 o 5; entre 10 si termina en 0. Para 3 o 9, suma sus cifras y revisa si la suma es múltiplo de 3 o 9.",
        "Mínimo común múltiplo (MCM)" to "Descompón los números en factores primos. Para el MCM toma cada factor primo con el mayor exponente que aparezca y multiplica.",
        "Máximo común divisor (MCD)" to "Descompón los números en factores primos. Para el MCD multiplica únicamente los factores comunes con el menor exponente.",
        "Potencias" to "Una potencia representa una multiplicación repetida: la base es el número que se repite y el exponente indica cuántas veces.",
        "Sistemas de ecuaciones" to "Un sistema tiene dos o más ecuaciones con incógnitas. Puedes resolverlo por sustitución, igualación o eliminación, buscando valores que cumplan todas las ecuaciones.",
        "Conversiones de unidades" to "En el sistema métrico, al pasar a una unidad más pequeña normalmente multiplicas y al pasar a una más grande divides. Identifica primero la unidad inicial y la unidad final.",
        "Gráficas" to "Lee primero el título, los ejes y sus unidades. Después compara las barras, puntos o sectores para identificar cantidades, diferencias y tendencias.",
        "Áreas y perímetros compuestos" to "Divide la figura en formas conocidas. Calcula cada área y súmalas; para el perímetro, recorre únicamente el contorno exterior.",
        "Leyes de los exponentes" to "Al multiplicar potencias de la misma base, suma exponentes. Al dividir, resta exponentes. Una potencia elevada a otra potencia multiplica exponentes.",
        "Raíz cuadrada" to "La raíz cuadrada de un número es el valor que, multiplicado por sí mismo, produce ese número. Busca cuadrados perfectos cercanos para estimarla.",
        "Proporcionalidad inversa" to "Dos cantidades son inversamente proporcionales cuando al aumentar una, la otra disminuye de modo que su producto permanece constante.",
        "Notación científica" to "Escribe un número como a × 10ⁿ, donde a es mayor o igual que 1 y menor que 10. Cuenta los lugares que desplazas el punto decimal."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("matemision", Context.MODE_PRIVATE)
        points = prefs.getInt("points", 0)
        showHome()
    }

    private fun setup(title: String) {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 24)
            setBackgroundColor(bg)
        }
        val scroller = ScrollView(this).apply { addView(root) }
        setContentView(scroller)
        val heading = TextView(this).apply {
            text = "🚀  MATE MISIÓN"
            textSize = 27f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 6)
        }
        root.addView(heading)
        val sub = TextView(this).apply {
            text = title
            textSize = 18f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 18)
        }
        root.addView(sub)
    }

    private fun button(label: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = label
            textSize = 16f
            isAllCaps = false
            setTextColor(Color.rgb(20, 27, 40))
            setBackgroundColor(gold)
            setPadding(12, 12, 12, 12)
            setOnClickListener { action() }
        }
        val lp = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 7, 0, 7) }
        root.addView(b, lp)
    }

    private fun label(text: String, size: Float = 16f) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(white)
            setPadding(8, 10, 8, 10)
        })
    }

    private fun showHome() {
        setup("¡Entrena tu mente y gana puntos!")
        label("⭐ Puntos: $points", 19f)
        label("Elige tu misión:")
        button("📘 REPASO") { showTopics("Repaso", review) }
        button("🆕 NUEVO ESTUDIO") { showTopics("Nuevo estudio", newStudy) }
        button("🏆 Mi progreso") {
            setup("Tu progreso")
            label("⭐ Puntos acumulados: $points", 21f)
            label("Las respuestas correctas suman 10 puntos. Tu avance se guarda en este dispositivo.")
            button("Volver al inicio") { showHome() }
        }
    }

    private fun showTopics(section: String, topics: List<String>) {
        setup(section)
        topics.forEach { topic -> button(topic) { showLesson(topic) } }
        button("⬅ Volver") { showHome() }
    }

    private fun showLesson(topic: String) {
        currentTopic = topic
        setup(topic)
        label("📚 EXPLICACIÓN", 19f)
        label(explanations[topic] ?: "Estudia la idea principal y observa los datos antes de resolver.")
        label("Cuando estés listo, comienza la práctica.")
        button("🎯 Practicar") { newQuestion(topic) }
        button("⬅ Temas") { showTopics(if (topic in review) "Repaso" else "Nuevo estudio", if (topic in review) review else newStudy) }
    }

    private fun newQuestion(topic: String) {
        currentTopic = topic
        val q = makeQuestion(topic)
        currentAnswer = q.first
        currentExplanation = q.second
        setup("Práctica · $topic")
        label(q.third, 19f)
        val input = EditText(this).apply {
            hint = "Escribe tu respuesta"
            textSize = 18f
            setSingleLine(true)
            setTextColor(white)
            setHintTextColor(Color.LTGRAY)
            setPadding(14, 12, 14, 12)
            setBackgroundColor(panel)
        }
        root.addView(input, LinearLayout.LayoutParams(-1, -2))
        val feedback = TextView(this).apply {
            textSize = 16f
            setTextColor(white)
            setPadding(8, 14, 8, 14)
        }
        root.addView(feedback)
        val check = Button(this).apply {
            text = "Comprobar"
            isAllCaps = false
            setOnClickListener {
                val answer = input.text.toString().trim().lowercase().replace(" ", "")
                val expected = currentAnswer.lowercase().replace(" ", "")
                isEnabled = false
                input.isEnabled = false
                if (answer == expected) {
                    points += 10
                    prefs.edit().putInt("points", points).apply()
                    feedback.text = "¡Correcto! +10 puntos ⭐\nTotal: $points"
                } else {
                    feedback.text = "Esta vez no fue correcto.\nRespuesta esperada: $currentAnswer\n\n¿Por qué? $currentExplanation"
                }
                button("➡ Otra pregunta") { newQuestion(topic) }
                button("Volver a la explicación") { showLesson(topic) }
            }
        }
        check.isAllCaps = false
        check.setBackgroundColor(gold)
        root.addView(check, LinearLayout.LayoutParams(-1, -2))
        button("⬅ Temas") { showTopics(if (topic in review) "Repaso" else "Nuevo estudio", if (topic in review) review else newStudy) }
    }

    private fun makeQuestion(topic: String): Triple<String, String, String> {
        return when (topic) {
            "Criterios de divisibilidad" -> {
                val n = listOf(24, 35, 42, 54, 75, 81, 90, 126).random()
                val d = listOf(2, 3, 5, 9, 10).random()
                val ans = if (n % d == 0) "si" else "no"
                Triple(ans, "Un número es divisible entre $d cuando la división es exacta y el residuo es cero.", "¿$n es divisible entre $d? Responde sí o no.")
            }
            "Potencias" -> {
                val a = Random.nextInt(2, 6); val b = Random.nextInt(2, 4)
                Triple(a.toDouble().let { Math.pow(it, b.toDouble()).toInt().toString() }, "Multiplica la base $a por sí misma $b veces.", "¿Cuánto vale $a elevado a $b?")
            }
            "Raíz cuadrada" -> {
                val n = listOf(16, 25, 36, 49, 64, 81, 100, 121, 144).random()
                Triple(kotlin.math.sqrt(n.toDouble()).toInt().toString(), "Busca el número que multiplicado por sí mismo da $n.", "¿Cuál es la raíz cuadrada de $n?")
            }
            "Leyes de los exponentes" -> {
                val a = Random.nextInt(2, 6); val x = Random.nextInt(1, 4); val y = Random.nextInt(1, 4)
                Triple((x+y).toString(), "Al multiplicar potencias de la misma base, se suman los exponentes: $x + $y.", "Simplifica: a^$x × a^$y. ¿Qué exponente queda?")
            }
            "Notación científica" -> {
                val n = listOf(3000, 45000, 720000, 8000000).random()
                val zeros = n.toString().length - 1
                Triple(zeros.toString(), "Mueve el punto decimal hasta dejar una cifra distinta de cero antes del punto. El exponente indica los lugares movidos.", "En $n, ¿qué exponente de 10 se usa en notación científica?")
            }
            "Proporcionalidad inversa" -> {
                val workers = listOf(2,3,4,6).random(); val days = 24 / workers
                val more = workers * 2
                Triple((days/2).toString(), "Al duplicar trabajadores, el tiempo se reduce a la mitad si todos trabajan al mismo ritmo.", "Si $workers trabajadores terminan una tarea en $days días, ¿cuántos días tardarían el doble de trabajadores?")
            }
            "Conversiones de unidades" -> {
                val m = listOf(2,3,5,7,9).random()
                Triple((m*100).toString(), "Cada metro equivale a 100 centímetros; multiplica los metros por 100.", "Convierte $m metros a centímetros.")
            }
            "Mínimo común múltiplo (MCM)" -> {
                val a = listOf(4,6,8,9,10).random(); val b = listOf(3,5,6,7,8).random()
                var v = a
                while (v % b != 0) v += a
                Triple(v.toString(), "Escribe múltiplos de ambos números hasta encontrar el primero que comparten.", "Calcula el MCM de $a y $b.")
            }
            "Máximo común divisor (MCD)" -> {
                val a = listOf(12,18,24,30,36).random(); val b = listOf(8,9,12,15,18).random()
                var d = minOf(a,b); while (a%d != 0 || b%d != 0) d--
                Triple(d.toString(), "Busca los divisores que comparten ambos números y elige el mayor.", "Calcula el MCD de $a y $b.")
            }
            "Gráficas" -> {
                val a = Random.nextInt(3,10); val b = Random.nextInt(10,18)
                Triple((b-a).toString(), "Compara las dos cantidades y resta la menor de la mayor: $b − $a.", "En una gráfica, una barra vale $a y otra vale $b. ¿Cuál es la diferencia?")
            }
            "Áreas y perímetros compuestos" -> {
                val w = Random.nextInt(3,8); val h = Random.nextInt(3,8)
                Triple((w*h).toString(), "Para un rectángulo, multiplica base por altura: $w × $h.", "Calcula el área de un rectángulo de $w cm por $h cm.")
            }
            else -> {
                val a = Random.nextInt(2,10); val b = Random.nextInt(2,10)
                Triple((a*b).toString(), "Multiplica las dos cantidades: $a × $b.", "Calcula $a × $b.")
            }
        }
    }
}
