package com.example.data

import android.net.Uri

sealed class AegisDeepLinkDestination {
    object TacticalOverview : AegisDeepLinkDestination()
    object SecureVault : AegisDeepLinkDestination()
    object BiometricClearance : AegisDeepLinkDestination()
    data class SsfTerminal(val initialTab: Int = 0) : AegisDeepLinkDestination()
    object DexOptimizer : AegisDeepLinkDestination()
    object RetraceMapping : AegisDeepLinkDestination()
    object NativeSymbols : AegisDeepLinkDestination()
    object SecurityIncidentWorkflow : AegisDeepLinkDestination()
    data class ChatSession(val sessionId: String) : AegisDeepLinkDestination()
    data class DomainDirective(val domain: AegisDomain) : AegisDeepLinkDestination()
    data class Unknown(val rawUri: String) : AegisDeepLinkDestination()
}

data class SupportedDeepLink(
    val title: String,
    val uri: String,
    val httpsUrl: String,
    val description: String
)

object AegisDeepLinkParser {
    fun parse(uri: Uri?): AegisDeepLinkDestination? {
        if (uri == null) return null
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase().orEmpty()
        val path = uri.path?.lowercase().orEmpty().trim('/')

        // Supports aegis://tactical or https://aegis.system/tactical
        val target = if (scheme == "aegis") {
            if (host.isNotBlank()) host else path
        } else if (scheme == "https" || scheme == "http") {
            path
        } else {
            return null
        }

        return when {
            target.startsWith("tactical") -> AegisDeepLinkDestination.TacticalOverview
            target.startsWith("vault") -> AegisDeepLinkDestination.SecureVault
            target.startsWith("biometric") -> AegisDeepLinkDestination.BiometricClearance
            target.startsWith("dexopt") || target.startsWith("dex") -> AegisDeepLinkDestination.DexOptimizer
            target.startsWith("retrace") || target.startsWith("mapping") -> AegisDeepLinkDestination.RetraceMapping
            target.startsWith("symbol") || target.startsWith("native") -> AegisDeepLinkDestination.NativeSymbols
            target.startsWith("incident") || target.startsWith("response") || target.startsWith("workflow") -> AegisDeepLinkDestination.SecurityIncidentWorkflow
            target.startsWith("ssf") -> AegisDeepLinkDestination.SsfTerminal(initialTab = 1)
            target.startsWith("session") -> {
                val sessionId = uri.lastPathSegment?.takeIf { it != "session" }
                    ?: uri.getQueryParameter("id")
                    ?: "default_session"
                AegisDeepLinkDestination.ChatSession(sessionId)
            }
            target.startsWith("directive") -> {
                val domainParam = uri.getQueryParameter("domain")?.uppercase()
                val domain = try {
                    if (domainParam != null) AegisDomain.valueOf(domainParam) else AegisDomain.SECURITY
                } catch (e: Exception) {
                    AegisDomain.SECURITY
                }
                AegisDeepLinkDestination.DomainDirective(domain)
            }
            else -> AegisDeepLinkDestination.Unknown(uri.toString())
        }
    }

    val supportedDeepLinks = listOf(
        SupportedDeepLink(
            title = "Tactical Overview",
            uri = "aegis://tactical",
            httpsUrl = "https://aegis.system/tactical",
            description = "Opens the high-contrast holographic AEGIS Tactical HUD & radar scanner."
        ),
        SupportedDeepLink(
            title = "Secure Hardware Vault",
            uri = "aegis://vault",
            httpsUrl = "https://aegis.system/vault",
            description = "Opens EncryptedSharedPreferences & AndroidKeyStore AES-256 executive vault."
        ),
        SupportedDeepLink(
            title = "Executive Biometric Shield",
            uri = "aegis://biometric",
            httpsUrl = "https://aegis.system/biometric",
            description = "Triggers BiometricPrompt authentication to elevate clearance to Level-V."
        ),
        SupportedDeepLink(
            title = "DEX Code Optimization",
            uri = "aegis://dexopt",
            httpsUrl = "https://aegis.system/dexopt",
            description = "Opens D8 & R8 Full Mode bytecode compaction generator and method pool analysis."
        ),
        SupportedDeepLink(
            title = "ReTrace Mapping File",
            uri = "aegis://retrace",
            httpsUrl = "https://aegis.system/retrace",
            description = "Inspects and de-obfuscates stack traces using the ProGuard/R8 mapping.txt."
        ),
        SupportedDeepLink(
            title = "Native Debug Symbols",
            uri = "aegis://symbols",
            httpsUrl = "https://aegis.system/symbols",
            description = "Inspects native-debug-symbols.zip and NDK debugSymbolLevel FULL artifacts."
        ),
        SupportedDeepLink(
            title = "SSF Security Dossier",
            uri = "aegis://ssf",
            httpsUrl = "https://aegis.system/ssf",
            description = "Launches the full SSF Level-V Compliance Dossier and ProGuard rules viewer."
        ),
        SupportedDeepLink(
            title = "Security Response Workflow",
            uri = "aegis://incident",
            httpsUrl = "https://aegis.system/incident",
            description = "Launches the 4-phase AI Security Response Workflow: Detect, Investigate, Respond, and Recover."
        )
    )
}
