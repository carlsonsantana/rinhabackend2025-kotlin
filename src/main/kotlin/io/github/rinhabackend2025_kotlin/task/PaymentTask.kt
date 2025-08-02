package io.github.rinhabackend2025_kotlin.task

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
class PaymentTask() {
	companion object {
		val BASE_URL_DEFAULT = "http://127.0.0.1:8001/"
		val BASE_URL_FALLBACK = "http://127.0.0.1:8002/"
		val HEALTH_CHECK_ENDPOINT = "/payments/service-health"
	}

	val restClientDefault = RestClient.builder().baseUrl(BASE_URL_DEFAULT).build()
	val restClientFallback = RestClient.builder().baseUrl(BASE_URL_FALLBACK).build()
	var lastResponseHealthCheckDefault = ResponseHealthCheckDTO(false, 0)
	var lastResponseHealthCheckFallback = ResponseHealthCheckDTO(false, 0)

	@Scheduled(fixedDelay= 5000)
	fun executeCheckHealth() {
		lastResponseHealthCheckDefault = restClientDefault.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
		lastResponseHealthCheckFallback = restClientFallback.get().uri(HEALTH_CHECK_ENDPOINT).retrieve().body(ResponseHealthCheckDTO::class.java)!!
	}
}
