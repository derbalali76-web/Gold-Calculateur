package com.goldcalculateur.app.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.security.MessageDigest

/**
 * Light anti-tamper check: a repackaged / re-signed copy of the app (what "patcher" tools produce) is signed with a
 * different certificate, so the cached "ads removed" flag is ignored there.
 *
 * SAFE BY DEFAULT: the guard is only ACTIVE when the build was given trusted certificate fingerprints (release CI,
 * and only once the Play App Signing fingerprint was provided). Debug builds and unknown setups are never affected,
 * so a genuine paying user can't lose the feature because of a missing fingerprint.
 */
object SignatureGuard {

    /** Pure decision, unit-tested. [trusted] empty = guard disabled. */
    fun isTrusted(trusted: Set<String>, actual: Set<String>): Boolean =
        trusted.isEmpty() || actual.any { it in trusted }

    /** Accepts fingerprints with or without colons, separated by commas, spaces or new lines. */
    fun parse(csv: String): Set<String> =
        Regex("(?i)(?<![0-9a-f])[0-9a-f]{64}(?![0-9a-f])").findAll(csv.replace(":", ""))
            .map { it.value.lowercase() }.toSet()

    @Suppress("DEPRECATION")
    fun installedCertificates(context: Context): Set<String> = try {
        val pm = context.packageManager
        val signatures = if (Build.VERSION.SDK_INT >= 28) {
            val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            info.signingInfo?.apkContentsSigners
        } else {
            pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
        }
        signatures.orEmpty().map { sig ->
            MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    } catch (_: Exception) {
        emptySet() // unreadable: callers treat "no certificate info" as untrusted only when the guard is active
    }

    fun check(context: Context, trustedCsv: String): Boolean {
        val trusted = parse(trustedCsv)
        if (trusted.isEmpty()) return true
        return isTrusted(trusted, installedCertificates(context))
    }
}
