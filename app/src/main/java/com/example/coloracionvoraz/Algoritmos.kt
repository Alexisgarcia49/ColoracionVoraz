package com.example.coloracionvoraz

/**
 * Resultado de la coloración voraz.
 *
 * @param colorDe colorDe[v] es el color asignado al vértice v (desde 0).
 * @param coloresUsados número total de colores usados.
 * @param pasos descripción paso a paso de la asignación de colores.
 */
data class ResultadoColoracion(
    val colorDe: IntArray,
    val coloresUsados: Int,
    val pasos: List<String>
)

/**
 * Coloración voraz (greedy) de una gráfica.
 *
 * Se recorren los vértices en el orden dado y a cada uno se le asigna el
 * color más pequeño que no estén usando sus vecinos ya coloreados. La
 * coloración resultante siempre es propia (vértices adyacentes con colores
 * distintos), pero no siempre usa el mínimo número de colores posible
 * (el número cromático): depende del orden en que se recorran los vértices.
 *
 * @param n número de vértices (índices 0..n-1).
 * @param aristas lista de aristas (u, v).
 * @param orden orden en que se colorean los vértices.
 */
fun coloracionVoraz(
    n: Int,
    aristas: List<Pair<Int, Int>>,
    orden: List<Int>
): ResultadoColoracion {
    // Lista de adyacencia.
    val adyacentes = Array(n) { mutableListOf<Int>() }
    for ((u, v) in aristas) {
        adyacentes[u].add(v)
        adyacentes[v].add(u)
    }

    val colorDe = IntArray(n) { -1 } // -1 = todavía sin color
    val pasos = mutableListOf<String>()

    for (v in orden) {
        // Colores que ya usan los vecinos coloreados de v.
        val coloresVecinos = adyacentes[v]
            .map { colorDe[it] }
            .filter { it >= 0 }
            .toSet()

        // El color más pequeño que no esté usado por los vecinos.
        var c = 0
        while (c in coloresVecinos) c++
        colorDe[v] = c

        val detalle = if (coloresVecinos.isEmpty()) {
            "ningún vecino coloreado todavía"
        } else {
            "sus vecinos ya usan los colores " +
                coloresVecinos.sorted().joinToString(", ") { (it + 1).toString() }
        }
        pasos.add("Vértice ${v + 1}: $detalle; se le asigna el color ${c + 1}.")
    }

    val usados = (colorDe.maxOrNull() ?: -1) + 1
    return ResultadoColoracion(colorDe, usados, pasos)
}
