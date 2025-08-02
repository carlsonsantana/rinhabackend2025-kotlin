package io.github.rinhabackend2025_kotlin.client

import org.springframework.web.client.RestClient

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

abstract class ClientPaymentProcessor(baseUrl: String) {
	companion object {
		val HEALTH_CHECK_ENDPOINT = "/payments/service-health"
	}

	val restClient = RestClient.builder().baseUrl(baseUrl).build()

	fun getHealthCheck(): ResponseHealthCheckDTO {
		return restClient.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
	}
}
