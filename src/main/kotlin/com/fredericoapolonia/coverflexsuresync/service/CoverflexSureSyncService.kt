package com.fredericoapolonia.coverflexsuresync.service

import com.fredericoapolonia.coverflexsuresync.config.SyncProperties
import com.fredericoapolonia.coverflexsuresync.model.SyncTransaction
import com.fredericoapolonia.coverflexsuresync.model.request.coverflex.Movement
import org.springframework.beans.factory.ObjectProvider
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.ZoneOffset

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

        val latestTransactionDates = listOfNotNull(
            if (syncProperties.hasTarget("sure")) sureService?.getLatestTransaction()?.date else null,
            if (syncProperties.hasTarget("actual")) actualService?.getLatestTransaction() else null,
        )

        val startingDate = latestTransactionDates.minOrNull()?.plusDays(1) ?: LocalDate.MIN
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
