package com.velocitytimer.app.utils

/**
 * WCA-compliant 3×3 scramble generator.
 * Rules:
 *  - never repeat the same face back-to-back
 *  - avoid sandwiching the same axis (e.g. R L R)
 */
object ScrambleGenerator {

    private val FACES     = listOf("U", "D", "L", "R", "F", "B")
    private val MODS      = listOf("", "'", "2")
    private val OPPOSITE  = mapOf(
        "U" to "D", "D" to "U",
        "L" to "R", "R" to "L",
        "F" to "B", "B" to "F"
    )

    fun generate(length: Int = 20): String {
        val moves      = ArrayList<String>(length)
        var lastFace   = ""
        var secondLast = ""

        while (moves.size < length) {
            val face = FACES.random()
            if (face == lastFace) continue
            if (face == secondLast && OPPOSITE[face] == lastFace) continue

            val mod = MODS.random()
            moves.add(face + mod)
            secondLast = lastFace
            lastFace   = face
        }
        return moves.joinToString(" ")
    }
}
