package io.github.rinhabackend2025_kotlin.task

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

import io.github.rinhabackend2025_kotlin.enums.PaymentStatus
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorDefault
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorFallback
import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.repository.PaymentRepository

@Component
class PaymentTask(val clientDefault: ClientPaymentProcessorDefault, val clientFallback: ClientPaymentProcessorFallback, val paymentRepository: PaymentRepository) {
	var lastResponseHealthCheckDefault = ResponseHealthCheckDTO(false, 0)
	var lastResponseHealthCheckFallback = ResponseHealthCheckDTO(false, 0)

	@Scheduled(fixedDelay = 5000)
	fun executeCheckHealth() {
		lastResponseHealthCheckDefault = clientDefault.getHealthCheck()
		lastResponseHealthCheckFallback = clientFallback.getHealthCheck()
	}

	@Scheduled(fixedDelay = 1000)
	fun executeProcessPayment() {
		paymentRepository.retrieveUnprocessedPayments().forEach {
			clientDefault.processPayment(it.correlationId, it.amount, it.requestedAt)

			paymentRepository.setPaymentAsProcessed(it.correlationId, PaymentStatus.PROCESSED_DEFAULT)
		}
	}
}
