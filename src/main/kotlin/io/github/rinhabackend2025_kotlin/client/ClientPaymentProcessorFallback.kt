package io.github.rinhabackend2025_kotlin.client

import org.springframework.web.client.RestClient
import org.springframework.stereotype.Component

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
class ClientPaymentProcessorFallback : ClientPaymentProcessor(BASE_URL_FALLBACK) {
	companion object {
		val BASE_URL_FALLBACK = "http://127.0.0.1:8002/"
	}
}
