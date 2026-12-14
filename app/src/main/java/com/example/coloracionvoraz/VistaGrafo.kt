package com.example.coloracionvoraz

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Dibuja la gráfica con los vértices colocados en círculo, cada uno
 * relleno con el color que le asignó la coloración voraz. Antes de
 * colorear, los vértices se dibujan en blanco.
 */
class VistaGrafo(context: Context) : View(context) {

    private var n: Int = 0
    private var aristas: List<Pair<Int, Int>> = emptyList()
    private var colorDe: IntArray? = null

    // Los mismos colores que nombra la app: rojo, azul, verde, amarillo...
    private val coloresAndroid = intArrayOf(
        Color.rgb(229, 57, 53),   // 1 rojo
        Color.rgb(30, 136, 229),  // 2 azul
        Color.rgb(67, 160, 71),   // 3 verde
        Color.rgb(253, 216, 53),  // 4 amarillo
        Color.rgb(142, 36, 170),  // 5 morado
        Color.rgb(251, 140, 0),   // 6 naranja
        Color.rgb(236, 64, 122),  // 7 rosa
        Color.rgb(109, 76, 65),   // 8 café
        Color.rgb(117, 117, 117), // 9 gris
        Color.rgb(33, 33, 33)     // 10 negro
    )

    fun mostrar(n: Int, aristas: List<Pair<Int, Int>>, colorDe: IntArray?) {
        this.n = n
        this.aristas = aristas
        this.colorDe = colorDe
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (n == 0) return
        val densidad = resources.displayMetrics.density
        val radioNodo = 20f * densidad
        val centroX = width / 2f
        val centroY = height / 2f
        val radioCirculo = min(width, height) / 2f - radioNodo - 12f * densidad

        fun posicion(v: Int): Pair<Float, Float> {
            if (n == 1) return Pair(centroX, centroY)
            val angulo = 2.0 * Math.PI * v / n - Math.PI / 2.0
            return Pair(
                centroX + (radioCirculo * cos(angulo)).toFloat(),
                centroY + (radioCirculo * sin(angulo)).toFloat()
            )
        }

        val pinturaArista = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(158, 158, 158)
            strokeWidth = 2f * densidad
        }
        val pinturaBorde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(66, 66, 66)
            style = Paint.Style.STROKE
            strokeWidth = 2f * densidad
        }
        val pinturaNumero = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 16f * densidad
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val pinturaNodo = Paint(Paint.ANTI_ALIAS_FLAG)

        for ((u, v) in aristas) {
            val (x1, y1) = posicion(u)
            val (x2, y2) = posicion(v)
            canvas.drawLine(x1, y1, x2, y2, pinturaArista)
        }

        for (v in 0 until n) {
            val (x, y) = posicion(v)
            val c = colorDe?.getOrNull(v) ?: -1
            pinturaNodo.color = if (c in coloresAndroid.indices) {
                coloresAndroid[c]
            } else {
                Color.WHITE
            }
            canvas.drawCircle(x, y, radioNodo, pinturaNodo)
            canvas.drawCircle(x, y, radioNodo, pinturaBorde)
            // Número en blanco sobre colores oscuros, en negro sobre el
            // amarillo (índice 3) y sobre blanco (sin colorear).
            pinturaNumero.color = if (c == -1 || c == 3) Color.BLACK else Color.WHITE
            canvas.drawText("${v + 1}", x, y + 6f * densidad, pinturaNumero)
        }
    }
}
