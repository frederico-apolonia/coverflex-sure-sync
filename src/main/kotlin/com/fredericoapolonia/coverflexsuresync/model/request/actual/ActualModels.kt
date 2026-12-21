package com.fredericoapolonia.coverflexsuresync.model.request.actual

import com.fasterxml.jackson.annotation.JsonProperty

data class ActualAccountQuery(val accountName: String)

data class ActualLatestResult(
    val accountId: String,
    val latestDate: String? = null,
)

data class ActualTransactionImport(
    val date: String,
    val amount: Long,
    @JsonProperty("payee_name") val payeeName: String,
    val notes: String? = null,
    @JsonProperty("imported_id") val importedId: String,
    val cleared: Boolean = true,
)

data class ActualImportRequest(
    val accountName: String,
    val transactions: List<ActualTransactionImport>,
)

data class ActualImportResult(
    val added: Int = 0,
    val updated: Int = 0,
    val errors: List<Any> = emptyList(),
)
