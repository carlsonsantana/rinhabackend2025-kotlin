package io.github.rinhabackend2025_kotlin.task

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorDefault
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorFallback
import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
class PaymentTask(val clientDefault: ClientPaymentProcessorDefault, val clientFallback: ClientPaymentProcessorFallback) {
	var lastResponseHealthCheckDefault = ResponseHealthCheckDTO(false, 0)
	var lastResponseHealthCheckFallback = ResponseHealthCheckDTO(false, 0)

	@Scheduled(fixedDelay = 5000)
	fun executeCheckHealth() {
		lastResponseHealthCheckDefault = clientDefault.getHealthCheck()
		lastResponseHealthCheckFallback = clientFallback.getHealthCheck()
	}
}
