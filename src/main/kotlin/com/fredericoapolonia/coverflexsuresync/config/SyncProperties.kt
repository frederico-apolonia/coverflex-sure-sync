package com.fredericoapolonia.coverflexsuresync.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "sync")
data class SyncProperties(
    val targets: String = "sure"
) {
    fun hasTarget(target: String) = targets
        .split(',')
        .map { it.trim().lowercase() }
        .contains(target)
}
