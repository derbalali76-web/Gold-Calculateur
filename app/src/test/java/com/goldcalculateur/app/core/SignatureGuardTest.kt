package com.goldcalculateur.app.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignatureGuardTest {
    private val a = "a".repeat(64)
    private val b = "b".repeat(64)

    @Test fun disabledWhenNoTrustedCertificates() = assertTrue(SignatureGuard.isTrusted(emptySet(), setOf(a)))
    @Test fun trustedWhenAnyCertificateMatches() = assertTrue(SignatureGuard.isTrusted(setOf(a, b), setOf(b)))
    @Test fun untrustedWhenNothingMatches() = assertFalse(SignatureGuard.isTrusted(setOf(a), setOf(b)))
    @Test fun untrustedWhenCertificatesUnreadableAndGuardActive() = assertFalse(SignatureGuard.isTrusted(setOf(a), emptySet()))
    @Test fun parseNormalisesColonsAndCase() {
        val colon = (a.uppercase().chunked(2)).joinToString(":")
        assertEquals(setOf(a), SignatureGuard.parse("$colon, ,short"))
    }
}
