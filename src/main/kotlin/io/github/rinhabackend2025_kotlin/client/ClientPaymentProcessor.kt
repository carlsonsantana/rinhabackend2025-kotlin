package io.github.rinhabackend2025_kotlin.client

import java.math.BigDecimal
import java.time.OffsetDateTime

import org.springframework.http.MediaType
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient
import org.apache.hc.client5.http.impl.classic.HttpClients
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory
import org.springframework.web.client.RestClient

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

abstract class ClientPaymentProcessor(baseUrl: String) {
	companion object {
		val HEALTH_CHECK_ENDPOINT = "/payments/service-health"
		val PAYMENT_ENDPOINT = "/payments"
	}

	val restClient: RestClient

	init {
		val poolingConnManager = PoolingHttpClientConnectionManager()
		poolingConnManager.setMaxTotal(50)
		val httpClient = HttpClients.custom()
				.setConnectionManager(poolingConnManager)
				.build();
		val requestFactory = HttpComponentsClientHttpRequestFactory(httpClient)
		restClient = RestClient
			.builder()
			.requestFactory(requestFactory)
			.baseUrl(baseUrl)
			.build()
	}

	fun getHealthCheck(): ResponseHealthCheckDTO {
		return restClient.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
	}

	fun processPayment(correlationId: String, amount: BigDecimal, requestedAt: OffsetDateTime) {
		val request = RequestProcessPaymentDTO(correlationId, amount, requestedAt)

		restClient
				.post()
				.uri(PAYMENT_ENDPOINT)
				.contentType(MediaType.APPLICATION_JSON)
				.body(request)
				.retrieve()
				.onStatus({ status -> status.value() == 422 }, { _, _ -> })
				.toBodilessEntity()
	}
}
