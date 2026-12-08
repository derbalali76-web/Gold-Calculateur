package com.goldcalculateur.app.core

import java.math.BigDecimal

/** Completing an ingot on the LAST row (karat and weight, typed in either order) opens the next empty row automatically. */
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

    /** Same for the weight typed AFTER the karat: the row opens only when the weight goes from empty to positive. */
    fun shouldAddAfterWeightEdit(rows: List<IngotRow>, editedId: Long, previousWeight: String): Boolean {
        val last = rows.lastOrNull() ?: return false
        if (last.id != editedId) return false
        val now = InputParser.parse(last.weight)?.signum() ?: return false
        val before = InputParser.parse(previousWeight)?.signum() ?: 0
        return now > 0 && before <= 0 && complete(last.karat)
    }
}
