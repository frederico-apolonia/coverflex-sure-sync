package com.fredericoapolonia.coverflexsuresync.service

import com.fredericoapolonia.coverflexsuresync.config.SyncProperties
import com.fredericoapolonia.coverflexsuresync.model.SyncTransaction
import com.fredericoapolonia.coverflexsuresync.model.request.coverflex.Movement
import org.springframework.beans.factory.ObjectProvider
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.ZoneOffset

// Coverflex rejects absurd dates such as LocalDate.MIN with a 500.
private val FIRST_SYNC_DATE = LocalDate.of(2000, 1, 1)

@Service
class CoverflexSureSyncService(
    private val sureServiceProvider: ObjectProvider<SureService>,
    private val actualServiceProvider: ObjectProvider<ActualService>,
    private val coverflexService: CoverflexService,
    private val syncProperties: SyncProperties
) {

    private val logger = LoggerFactory.getLogger(CoverflexSureSyncService::class.java)

    suspend fun syncCoverflex() {
        val sureService = sureServiceProvider.ifAvailable
        val actualService = actualServiceProvider.ifAvailable
        require(sureService != null || actualService != null) { "At least one sync target must be configured" }

        // A failed lookup throws (aborting this sync) instead of looking like an empty account.
        // An empty target account genuinely means "sync everything", starting at FIRST_SYNC_DATE.
        val latestTransactionDates = listOfNotNull(
            if (syncProperties.hasTarget("sure") && sureService != null)
                sureService.getLatestTransaction()?.date ?: FIRST_SYNC_DATE.minusDays(1) else null,
            if (syncProperties.hasTarget("actual") && actualService != null)
                actualService.getLatestTransaction() ?: FIRST_SYNC_DATE.minusDays(1) else null,
        )

        val startingDate = latestTransactionDates.minOrNull()?.plusDays(1) ?: FIRST_SYNC_DATE
        val endDate = LocalDate.now()

        val movements = coverflexService.retrieveMovements(startingDate, endDate)
        val transactions = movements.map { it.toSyncTransaction() }

        logger.info("There are ${movements.count()} pending transactions to be uploaded")
        sureService?.let {
            val uploadResult = it.uploadAll(transactions)
            logger.info("Uploaded ${uploadResult.success} transactions to Sure, ${uploadResult.failed} failed")
        }
        actualService?.uploadAll(transactions)
        logger.info("Uploaded ${movements.count()} transactions to configured targets")
    }

    private fun Movement.toSyncTransaction() = SyncTransaction(
        id = id,
        date = executedAt.atZone(ZoneOffset.UTC).toLocalDate(),
        amountMinor = amount.amount,
        name = merchantName ?: name ?: "NO_NAME",
        description = description,
        currency = amount.currency,
        isDebit = isDebit,
    )

}
