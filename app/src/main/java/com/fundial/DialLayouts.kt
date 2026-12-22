package com.fundial

import androidx.annotation.StringRes
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Uitkomsten uit het Bell Labs-onderzoek (1960), zoals in de legenda van de tekening. */
enum class Mark(val symbol: String, @StringRes val label: Int) {
    FASTER("*", R.string.mark_faster),
    FEWER_ERRORS("†", R.string.mark_fewer_errors),
    PREFERRED("‡", R.string.mark_preferred),
}

/** Middelpunt van een toets, in de eigen eenheden van de layout. */
data class KeyPos(val digit: Char, val x: Float, val y: Float)

class DialLayout(
    val id: String,
    val group: Int,
    val marks: List<Mark>,
    val keys: List<KeyPos>,
) {
    /** Toetsgrootte: iets kleiner dan de kleinste afstand tussen twee toetsen. */
    val keySize: Float = run {
        var min = Float.MAX_VALUE
        for (i in keys.indices) for (j in i + 1 until keys.size) {
            val d = hypot(keys[i].x - keys[j].x, keys[i].y - keys[j].y)
            if (d < min) min = d
        }
        // Bij ringen (straal 1) niet groter dan nodig, anders raken ze het midden.
        val isRing = keys.all { hypot(it.x, it.y) in 0.99f..1.01f || (it.x == 0f && it.y == 0f) }
        val size = min * 0.8f
        if (isRing) size.coerceAtMost(0.45f) else size
    }

    val title: String get() = id + marks.joinToString("") { it.symbol }
}

/** Een rij: horizontale verschuiving (in toetsbreedtes) plus de cijfers van links naar rechts. */
private fun grid(id: String, group: Int, marks: List<Mark>, vararg rows: Pair<Float, String>) =
    DialLayout(id, group, marks, rows.flatMapIndexed { y, (offset, digits) ->
        digits.mapIndexed { x, d -> KeyPos(d, offset + x, y.toFloat()) }
    })

/** Toetsen op een cirkel. Hoeken in graden, met de klok mee, 0 = boven. */
private fun ring(
    id: String, group: Int, marks: List<Mark>,
    digits: String, angles: List<Float>, center: Char? = null,
): DialLayout {
    val keys = digits.mapIndexed { i, d ->
        val a = Math.toRadians(angles[i].toDouble())
        KeyPos(d, sin(a).toFloat(), -cos(a).toFloat())
    }.toMutableList()
    if (center != null) keys += KeyPos(center, 0f, 0f)
    return DialLayout(id, group, marks, keys)
}

private fun steps(start: Float, step: Float, count: Int) = List(count) { start + it * step }

object DialLayouts {
    private val S = Mark.FASTER
    private val E = Mark.FEWER_ERRORS
    private val P = Mark.PREFERRED

    val all: List<DialLayout> = listOf(
        // Groep I
        grid("I-A", 1, emptyList(), 0f to "789", 0f to "456", 0f to "123", 1f to "0"),
        grid("I-B", 1, emptyList(), 2f to "1", 2f to "2", 0f to "34567", 2f to "8", 2f to "9", 2f to "0"),
        ring("I-C", 1, listOf(S, E), "1234567890", steps(210f, 300f / 9, 10)),
        // Groep II
        grid("II-A", 2, listOf(S), 0f to "12345", 0f to "67890"),
        DialLayout("II-B", 2, emptyList(),
            "12345".mapIndexed { i, d -> KeyPos(d, i.toFloat(), 4f - i) } +
                "67890".mapIndexed { i, d -> KeyPos(d, i + 0.45f, 5.45f - i) }),
        ring("II-C", 2, emptyList(), "1234567890", steps(270f, 20f, 10)),
        // Groep III
        grid("III-A", 3, emptyList(), 0.5f to "123", 0f to "4567", 0.5f to "890"),
        grid("III-B", 3, emptyList(), 0f to "1234", 0.5f to "567", 1f to "89", 1.5f to "0"),
        ring("III-C", 3, emptyList(), "1234567890", steps(310f, 31f, 10)),
        // Groep IV
        grid("IV-A", 4, listOf(S), 0f to "123", 0f to "456", 0f to "789", 1f to "0"),
        grid("IV-B", 4, listOf(S), 0f to "12", 0f to "34", 0f to "56", 0f to "78", 0f to "90"),
        ring("IV-C", 4, emptyList(), "0123456789", steps(0f, 36f, 10)),
        // Groep V
        grid("V-A", 5, emptyList(), 0f to "1234", 0f to "5678", 1f to "90"),
        ring("V-B", 5, emptyList(), "123456789", steps(20f, 40f, 9), center = '0'),
        ring("V-C", 5, emptyList(), "0123456789", steps(0f, 30f, 10)),
        // Groep VI
        grid("VI-A", 6, emptyList(), 0f to "123", 0f to "456", 0f to "789", 1f to "0"),
        grid("VI-B", 6, listOf(P), 0f to "12345", 0f to "67890"),
        ring("VI-C", 6, emptyList(), "1234567890", steps(48f, -31f, 10)),
    )

    const val DEFAULT_ID = "IV-A"

    fun byId(id: String): DialLayout = all.firstOrNull { it.id == id } ?: all.first { it.id == DEFAULT_ID }

    fun inGroup(group: Int) = all.filter { it.group == group }

    fun next(id: String, delta: Int): DialLayout {
        val i = all.indexOfFirst { it.id == id }.coerceAtLeast(0)
        return all[(i + delta).mod(all.size)]
    }

    val groupNames = listOf("I", "II", "III", "IV", "V", "VI")
}
