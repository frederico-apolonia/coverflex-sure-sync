package com.fredericoapolonia.coverflexsuresync.service

import com.fredericoapolonia.coverflexsuresync.config.ActualProperties
import com.fredericoapolonia.coverflexsuresync.exception.ActualException
import com.fredericoapolonia.coverflexsuresync.model.SyncTransaction
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualAccountQuery
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualImportRequest
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualImportResult
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualLatestResult
import com.fredericoapolonia.coverflexsuresync.model.request.actual.ActualTransactionImport
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
@ConditionalOnExpression("'\${sync.targets:sure}'.contains('actual')")
class ActualService(
    private val actualClient: ActualClient,
    private val actualProperties: ActualProperties,
) {
    private val logger = LoggerFactory.getLogger(ActualService::class.java)

    /** Latest transaction date in the target account, or null if the account is empty. Throws on failure. */
    fun getLatestTransaction(): LocalDate? = actualClient
        .execute("latest", ActualAccountQuery(actualProperties.targetAccountName), ActualLatestResult::class.java)
        .latestDate
        ?.let(LocalDate::parse)

    fun uploadAll(transactions: List<SyncTransaction>) {
        if (transactions.isEmpty()) return
        val result = actualClient.execute(
            "import",
            ActualImportRequest(actualProperties.targetAccountName, transactions.map { it.toActualTransaction() }),
            ActualImportResult::class.java,
        )
        if (result.errors.isNotEmpty()) {
            throw ActualException("Actual rejected ${result.errors.size} transactions")
        }
        logger.info("Uploaded to Actual: ${result.added} added, ${result.updated} updated")
    }

    private fun SyncTransaction.toActualTransaction() = ActualTransactionImport(
        date = date.toString(),
        amount = if (isDebit) -amountMinor.toLong() else amountMinor.toLong(),
        payeeName = name,
        notes = description,
        importedId = id,
    )
}
