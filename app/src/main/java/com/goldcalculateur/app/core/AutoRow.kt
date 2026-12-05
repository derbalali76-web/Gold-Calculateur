package com.goldcalculateur.app.core

import java.math.BigDecimal

/** Typing an ingot's karat on the LAST row (with its weight filled) opens the next empty row automatically. */
object AutoRow {
    private val max = BigDecimal(1000)

    private fun complete(karat: String): Boolean {
        val k = InputParser.sanitize(karat)
        val v = InputParser.parse(k) ?: return false
        return k.length >= 3 && v.signum() > 0 && v <= max
    }

    /** [previousKarat] is the edited row's karat BEFORE this keystroke: the row opens only on the transition. */
    fun shouldAddAfterKaratEdit(rows: List<IngotRow>, editedId: Long, previousKarat: String): Boolean {
        val last = rows.lastOrNull() ?: return false
        if (last.id != editedId) return false
        val weight = InputParser.parse(last.weight) ?: return false
        return weight.signum() > 0 && complete(last.karat) && !complete(previousKarat)
    }
}
