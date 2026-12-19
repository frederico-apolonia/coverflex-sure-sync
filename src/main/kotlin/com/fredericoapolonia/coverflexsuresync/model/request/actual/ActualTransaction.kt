package com.fredericoapolonia.coverflexsuresync.model.request.actual

data class ActualTransaction(
    val id: String,
    val date: String,
    val amount: Long,
)
