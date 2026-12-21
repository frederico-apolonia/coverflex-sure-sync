package com.fredericoapolonia.coverflexsuresync.service

import com.fredericoapolonia.coverflexsuresync.config.ActualProperties
import com.fredericoapolonia.coverflexsuresync.exception.ActualException
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Talks to Actual through the official `@actual-app/api` Node client (Actual has no HTTP API of its own).
 * Each call runs `actual/actual-cli.mjs` once: JSON on stdin, a single JSON document on stdout.
 */
@Component
@ConditionalOnExpression("'\${sync.targets:sure}'.contains('actual')")
class ActualClient(private val properties: ActualProperties) {

    private val logger = LoggerFactory.getLogger(ActualClient::class.java)
    private val mapper = JsonMapper.builder().addModule(KotlinModule.Builder().build()).build()

    fun <T> execute(operation: String, input: Any, resultType: Class<T>): T {
        val stderrFile = File.createTempFile("actual-cli", ".log")
        try {
            val builder = ProcessBuilder(properties.nodeCommand, properties.scriptPath, operation)
                .redirectError(ProcessBuilder.Redirect.to(stderrFile))
            builder.environment().apply {
                put("ACTUAL_URL", properties.url)
                put("ACTUAL_API_KEY", properties.apiKey)
                put("ACTUAL_BUDGET_SYNC_ID", properties.budgetSyncId)
                put("ACTUAL_DATA_DIR", properties.dataDir)
            }

            val process = try {
                builder.start()
            } catch (e: Exception) {
                throw ActualException("Could not start '${properties.nodeCommand}': ${e.message}", e)
            }
            process.outputStream.use { it.write(mapper.writeValueAsBytes(input)) }

            // Read stdout on this thread; the process is killed if it exceeds the timeout.
            val watchdog = Thread {
                if (!process.waitFor(properties.timeoutSeconds, TimeUnit.SECONDS)) process.destroyForcibly()
            }.apply { isDaemon = true; start() }
            val stdout = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()
            watchdog.interrupt()

            if (exitCode != 0) {
                val reason = stderrFile.readLines().lastOrNull { it.startsWith("actual-cli error") }
                    ?: "exit code $exitCode"
                throw ActualException("Actual client failed: $reason")
            }
            logger.debug("Actual client '{}' finished", operation)
            return mapper.readValue(stdout, resultType)
        } finally {
            stderrFile.delete()
        }
    }
}
