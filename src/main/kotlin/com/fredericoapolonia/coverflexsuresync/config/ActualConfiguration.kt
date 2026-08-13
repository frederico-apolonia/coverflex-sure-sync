package com.fredericoapolonia.coverflexsuresync.config

import com.fredericoapolonia.coverflexsuresync.api.ActualAPI
import com.fredericoapolonia.coverflexsuresync.model.request.Headers
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.support.WebClientAdapter
import org.springframework.web.service.invoker.HttpServiceProxyFactory
import org.springframework.web.service.invoker.createClient

@Configuration
@ConditionalOnExpression("'\${sync.targets:sure}'.contains('actual')")
class ActualConfiguration(private val actualProperties: ActualProperties) {

    @Bean
    fun actualApi(): ActualAPI {
        val webClient = WebClient.builder()
            .baseUrl(actualProperties.url)
            .defaultHeader(Headers.ACTUAL_API_KEY, actualProperties.apiKey)
            .build()
        val adapter = WebClientAdapter.create(webClient)
        val factory = HttpServiceProxyFactory.builderFor(adapter).build()
        return factory.createClient<ActualAPI>()
    }
}
