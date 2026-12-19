package com.fredericoapolonia.coverflexsuresync.model

import java.time.LocalDate

/** Transaction representation shared by all configured budgeting destinations. */
data class SyncTransaction(
    val id: String,
    val date: LocalDate,
    val amountMinor: Int,
    val name: String,
    val description: String?,
    val currency: String?,
    val isDebit: Boolean,
)
