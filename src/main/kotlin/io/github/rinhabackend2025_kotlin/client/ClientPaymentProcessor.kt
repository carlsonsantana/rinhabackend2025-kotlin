package io.github.rinhabackend2025_kotlin.client

import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.concurrent.atomic.AtomicReference

import org.springframework.http.MediaType
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient
import org.apache.hc.client5.http.impl.classic.HttpClients
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory
import org.springframework.web.client.RestClient

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO
import io.github.rinhabackend2025_kotlin.repository.CacheRepository

abstract class ClientPaymentProcessor(val cacheRepository: CacheRepository, val baseUrl: String) {
	companion object {
		val HEALTH_CHECK_ENDPOINT = "/payments/service-health"
		val PAYMENT_ENDPOINT = "/payments"
	}

	private val cacheLastHealthCheck = AtomicReference<ResponseHealthCheckDTO>(ResponseHealthCheckDTO(false, 0))
	private val restClient: RestClient

	init {
		val poolingConnManager = PoolingHttpClientConnectionManager()
		poolingConnManager.setMaxTotal(55)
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

	abstract fun scheduleUpdateHealthCheck()

	fun updateHealthCheck() {
		cacheLastHealthCheck.set(cacheRepository.getOrExecute(baseUrl, { callHealthCheck() }))
	}

	fun callHealthCheck(): ResponseHealthCheckDTO {
		return restClient.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
	}

	fun getHealthCheck(): ResponseHealthCheckDTO {
		return cacheLastHealthCheck.get()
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
