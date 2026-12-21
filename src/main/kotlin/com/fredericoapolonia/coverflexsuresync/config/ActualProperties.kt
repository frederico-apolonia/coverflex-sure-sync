package com.fredericoapolonia.coverflexsuresync.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "actual")
data class ActualProperties(
    val url: String = "",
    val apiKey: String = "",
    val budgetSyncId: String = "",
    val targetAccountName: String = "coverflex",
    val nodeCommand: String = "node",
    val scriptPath: String = "actual/actual-cli.mjs",
    val dataDir: String = "actual-data",
    val timeoutSeconds: Long = 120,
)
