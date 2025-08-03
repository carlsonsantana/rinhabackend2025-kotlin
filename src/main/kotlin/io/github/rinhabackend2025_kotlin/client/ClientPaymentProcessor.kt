package io.github.rinhabackend2025_kotlin.client

import java.util.UUID
import java.math.BigDecimal
import java.time.OffsetDateTime

import org.springframework.web.client.RestClient
import org.springframework.http.MediaType;

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

abstract class ClientPaymentProcessor(baseUrl: String) {
	companion object {
		val HEALTH_CHECK_ENDPOINT = "/payments/service-health"
		val PAYMENT_ENDPOINT = "/payments"
	}

	val restClient = RestClient.builder().baseUrl(baseUrl).build()

	fun getHealthCheck(): ResponseHealthCheckDTO {
		return restClient.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
	}

	fun processPayment(correlationId: UUID, amount: BigDecimal, requestedAt: OffsetDateTime) {
		val request = RequestProcessPaymentDTO(correlationId, amount, requestedAt)

		restClient
				.post()
				.uri(PAYMENT_ENDPOINT)
				.contentType(MediaType.APPLICATION_JSON)
				.body(request)
				.retrieve()
				.onStatus({ status -> status.value() == 422 }, { _, _ -> })
				.toBodilessEntity();
	}
}
