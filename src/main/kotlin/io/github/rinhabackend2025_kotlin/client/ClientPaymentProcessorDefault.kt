package io.github.rinhabackend2025_kotlin.client

import org.springframework.web.client.RestClient
import org.springframework.stereotype.Component

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
class ClientPaymentProcessorDefault : ClientPaymentProcessor(BASE_URL_DEFAULT) {
	companion object {
		val BASE_URL_DEFAULT = "http://127.0.0.1:8001/"
	}
}
