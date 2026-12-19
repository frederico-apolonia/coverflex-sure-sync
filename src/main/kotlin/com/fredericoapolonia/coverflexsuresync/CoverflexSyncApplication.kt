package com.fredericoapolonia.coverflexsuresync

import com.fredericoapolonia.coverflexsuresync.config.CoverflexProperties
import com.fredericoapolonia.coverflexsuresync.config.SureProperties
import com.fredericoapolonia.coverflexsuresync.config.ActualProperties
import com.fredericoapolonia.coverflexsuresync.config.SyncProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(
    SureProperties::class,
    CoverflexProperties::class,
    ActualProperties::class,
    SyncProperties::class,
)
class CoverflexSyncApplication

fun main(args: Array<String>) {
    runApplication<CoverflexSyncApplication>(*args)
}
