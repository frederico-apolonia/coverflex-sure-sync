package com.fredericoapolonia.coverflexsuresync.model.request.actual

data class ActualAccount(
    val id: String,
    val name: String,
    val closed: Boolean = false,
)
