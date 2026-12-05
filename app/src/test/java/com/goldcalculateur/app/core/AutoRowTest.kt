package com.goldcalculateur.app.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoRowTest {
    private fun rows(vararg r: Triple<Long, String, String>) = r.map { IngotRow(it.first, it.second, it.third) }

    @Test fun opensNextRowWhenKaratCompletedOnLastRow() =
        assertTrue(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "100", "730")), 1, "73"))

    @Test fun notOnFirstDigits() =
        assertFalse(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "100", "73")), 1, "7"))

    @Test fun notWithoutWeight() =
        assertFalse(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "", "730")), 1, "73"))

    @Test fun notWhenNotLastRow() =
        assertFalse(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "100", "730"), Triple(2, "", "")), 1, "73"))

    @Test fun notAgainWhileKeepsTyping() =
        assertFalse(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "100", "7300")), 1, "730"))

    @Test fun notAboveOneThousand() =
        assertFalse(AutoRow.shouldAddAfterKaratEdit(rows(Triple(1, "100", "1200")), 1, "120"))
}
