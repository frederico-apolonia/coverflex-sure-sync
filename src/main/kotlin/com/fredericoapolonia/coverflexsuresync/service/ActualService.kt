package com.fredericoapolonia.coverflexsuresync.service

import com.fredericoapolonia.coverflexsuresync.api.ActualAPI
import com.fredericoapolonia.coverflexsuresync.config.ActualProperties
import com.fredericoapolonia.coverflexsuresync.exception.ActualException
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionImport
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionImportRequest
import com.fredericoapolonia.coverflexsuresync.model.SyncTransaction
import org.springframework.stereotype.Service
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import java.time.LocalDate

@Service
@ConditionalOnExpression("'\${sync.targets:sure}'.contains('actual')")
class ActualService(
    private val actualApi: ActualAPI,
    private val actualProperties: ActualProperties,
) {
    private val account by lazy {
        actualApi.listAccounts(actualProperties.budgetSyncId).data
            .firstOrNull { it.name.contains(actualProperties.targetAccountName, ignoreCase = true) && !it.closed }
            ?: throw ActualException("No Actual account found for '${actualProperties.targetAccountName}'")
    }

    fun getLatestTransaction(): LocalDate? = try {
        actualApi
            .listTransactions(
                actualProperties.budgetSyncId,
                account.id,
                LocalDate.of(1970, 1, 1).toString(),
                LocalDate.now().toString()
            )
            .data
            .maxOfOrNull { LocalDate.parse(it.date) }
    } catch (e: ActualException) {
        throw e
    } catch (e: Exception) {
        throw ActualException("Could not fetch latest transaction: ${e.message}", e)
    }

    fun uploadAll(transactions: List<SyncTransaction>) {
        if (transactions.isEmpty()) return
        actualApi.importTransactions(
            actualProperties.budgetSyncId,
            account.id,
            ActualTransactionImportRequest(transactions.map { it.toActualTransaction() })
        )
    }

    private fun SyncTransaction.toActualTransaction() = ActualTransactionImport(
        account = account.id,
        date = date.toString(),
        amount = if (isDebit) -amountMinor.toLong() else amountMinor.toLong(),
        payeeName = name,
        notes = description,
        importedId = id,
    )
}
