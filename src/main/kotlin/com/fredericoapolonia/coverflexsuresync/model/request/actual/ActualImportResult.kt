package com.fredericoapolonia.coverflexsuresync.model.request.actual

data class ActualImportResult(
    val added: List<String> = emptyList(),
    val updated: List<String> = emptyList(),
)
