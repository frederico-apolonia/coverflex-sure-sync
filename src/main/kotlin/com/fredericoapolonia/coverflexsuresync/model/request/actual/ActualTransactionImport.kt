package com.fredericoapolonia.coverflexsuresync.model.request.actual

import com.fasterxml.jackson.annotation.JsonProperty

data class ActualTransactionImport(
    val account: String,
    val date: String,
    val amount: Long,
    @JsonProperty("payee_name") val payeeName: String,
    val notes: String? = null,
    @JsonProperty("imported_id") val importedId: String,
    val cleared: Boolean = true,
)
