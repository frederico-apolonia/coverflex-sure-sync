package com.fredericoapolonia.coverflexsuresync.api

import com.fredericoapolonia.coverflexsuresync.model.request.Headers
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualAccountListResponse
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionListResponse
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionImportRequest
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionImportResponse
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange
import org.springframework.web.service.annotation.HttpExchange
import org.springframework.web.service.annotation.PostExchange

@HttpExchange
interface ActualAPI {
    @GetExchange("v1/budgets/{budgetSyncId}/accounts")
    fun listAccounts(@PathVariable budgetSyncId: String): ActualAccountListResponse

    @GetExchange("v1/budgets/{budgetSyncId}/accounts/{accountId}/transactions")
    fun listTransactions(
        @PathVariable budgetSyncId: String,
        @PathVariable accountId: String,
        @RequestParam("since_date") sinceDate: String,
        @RequestParam("until_date") untilDate: String,
    ): ActualTransactionListResponse

    @PostExchange("v1/budgets/{budgetSyncId}/accounts/{accountId}/transactions/import")
    fun importTransactions(
        @PathVariable budgetSyncId: String,
        @PathVariable accountId: String,
        @RequestBody request: ActualTransactionImportRequest,
    ): ActualTransactionImportResponse
}
