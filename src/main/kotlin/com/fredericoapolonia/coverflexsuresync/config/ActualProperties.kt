package com.fredericoapolonia.coverflexsuresync.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "actual")
data class ActualProperties(
    val url: String = "",
    val apiKey: String = "",
    val budgetSyncId: String = "",
    val targetAccountName: String = "coverflex",
)
