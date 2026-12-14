package com.example.coloracionvoraz

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Interfaz de la app: se escriben las aristas de una gráfica (una por línea,
 * con el formato "u v", vértices numerados desde 1) y se colorea con el
 * algoritmo voraz, mostrando el color asignado a cada vértice paso a paso.
 * El ejemplo precargado es la gráfica de Petersen.
 */
class MainActivity : Activity() {

    private lateinit var entradaAristas: EditText
    private lateinit var ordenPorGrado: CheckBox
    private lateinit var vista: VistaGrafo
    private lateinit var resultado: TextView

    private val nombresColores = listOf(
        "rojo", "azul", "verde", "amarillo", "morado",
        "naranja", "rosa", "café", "gris", "negro"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val raiz = LinearLayout(this)
        raiz.orientation = LinearLayout.VERTICAL
        val pad = dp(16)
        raiz.setPadding(pad, pad, pad, pad)

        raiz.addView(titulo("Coloración voraz"))
        raiz.addView(
            texto(
                "Escribe las aristas de la gráfica, una por línea, con el formato: " +
                    "u v (vértices numerados desde 1). El ejemplo precargado es la " +
                    "gráfica de Petersen."
            )
        )

        entradaAristas = areaTexto(
            "1 2\n" +
                "2 3\n" +
                "3 4\n" +
                "4 5\n" +
                "5 1\n" +
                "1 6\n" +
                "2 7\n" +
                "3 8\n" +
                "4 9\n" +
                "5 10\n" +
                "6 8\n" +
                "8 10\n" +
                "10 7\n" +
                "7 9\n" +
                "9 6"
        )
        raiz.addView(entradaAristas)

        ordenPorGrado = CheckBox(this)
        ordenPorGrado.text = "Ordenar por grado descendente (Welsh-Powell)"
        raiz.addView(ordenPorGrado)

        val boton = Button(this)
        boton.text = "Colorear"
        boton.setOnClickListener { ejecutar() }
        raiz.addView(boton)

        vista = VistaGrafo(this)
        vista.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(380)
        )
        raiz.addView(vista)

        resultado = texto("")
        raiz.addView(resultado)

        val scroll = ScrollView(this)
        scroll.addView(raiz)
        setContentView(scroll)

        dibujarInicial()
    }

    /** Dibuja la gráfica del ejemplo al abrir la app, sin colorear. */
    private fun dibujarInicial() {
        val datos = leerAristas() ?: return
        vista.mostrar(datos.first, datos.second, null)
    }

    private fun ejecutar() {
        val datos = leerAristas() ?: return
        val (n, aristas) = datos

        // Orden en que se colorean los vértices.
        val orden: List<Int> = if (ordenPorGrado.isChecked) {
            val grado = IntArray(n)
            for ((u, v) in aristas) {
                grado[u]++
                grado[v]++
            }
            (0 until n).sortedByDescending { grado[it] }
        } else {
            (0 until n).toList()
        }

        val res = coloracionVoraz(n, aristas, orden)
        vista.mostrar(n, aristas, res.colorDe)

        val sb = StringBuilder()
        sb.append("Orden de coloreo: ")
        sb.append(orden.joinToString(", ") { (it + 1).toString() })
        sb.append("\n\nPasos del algoritmo:\n")
        for (paso in res.pasos) {
            sb.append("• ").append(paso).append("\n")
        }
        sb.append("\nColor de cada vértice:\n")
        for (v in 0 until n) {
            val c = res.colorDe[v]
            val nombre = nombresColores.getOrElse(c) { "color ${c + 1}" }
            sb.append("Vértice ${v + 1}: color ${c + 1} ($nombre)\n")
        }
        sb.append("\nColores usados en total: ${res.coloresUsados}\n")
        sb.append(
            "\nLa coloración es propia (vértices adyacentes tienen colores " +
                "distintos), pero el algoritmo voraz no siempre usa el mínimo " +
                "número de colores (el número cromático): depende del orden " +
                "de los vértices.\n"
        )
        resultado.text = sb.toString()
    }

    /**
     * Lee las aristas escritas y devuelve el número de vértices junto con la
     * lista de aristas (con índices desde 0). Devuelve null si hay un error.
     */
    private fun leerAristas(): Pair<Int, List<Pair<Int, Int>>>? {
        val lineas = entradaAristas.text.toString().lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (lineas.isEmpty()) {
            Toast.makeText(this, "Escribe al menos una arista.", Toast.LENGTH_LONG).show()
            return null
        }
        val aristas = mutableListOf<Pair<Int, Int>>()
        var n = 0
        for (linea in lineas) {
            val partes = linea.split(Regex("[\\s,]+")).filter { it.isNotEmpty() }
            val numeros = partes.map { it.toIntOrNull() }
            if (partes.size != 2 || numeros.any { it == null }) {
                Toast.makeText(
                    this,
                    "Cada línea debe tener el formato: u v. Revisa: \"$linea\"",
                    Toast.LENGTH_LONG
                ).show()
                return null
            }
            val u = numeros[0]!!
            val v = numeros[1]!!
            if (u < 1 || v < 1 || u == v) {
                Toast.makeText(
                    this,
                    "Los vértices deben ser números desde 1 y u debe ser distinto de v. Revisa: \"$linea\"",
                    Toast.LENGTH_LONG
                ).show()
                return null
            }
            aristas.add(Pair(u - 1, v - 1))
            n = maxOf(n, u, v)
        }
        return Pair(n, aristas)
    }

    // ---------- Ayudantes para construir la interfaz ----------

    private fun dp(valor: Int): Int =
        (valor * resources.displayMetrics.density).toInt()

    private fun titulo(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 22f
        tv.setPadding(0, 0, 0, dp(8))
        return tv
    }

    private fun texto(texto: String): TextView {
        val tv = TextView(this)
        tv.text = texto
        tv.textSize = 16f
        tv.setPadding(0, dp(8), 0, dp(4))
        return tv
    }

    private fun areaTexto(contenido: String): EditText {
        val et = EditText(this)
        et.setText(contenido)
        et.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        et.minLines = 8
        et.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        return et
    }
}
