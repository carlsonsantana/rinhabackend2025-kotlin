package io.github.rinhabackend2025_kotlin.service

import java.util.ArrayList
import java.time.OffsetDateTime
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.CompletableFuture
import java.time.Instant
import java.time.ZoneOffset

import org.springframework.stereotype.Service
import org.springframework.scheduling.annotation.Scheduled

import io.github.rinhabackend2025_kotlin.repository.PaymentRepository
import io.github.rinhabackend2025_kotlin.dto.RequestPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorDefault
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorFallback
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

@Service
class PaymentService(val clientDefault: ClientPaymentProcessorDefault, val clientFallback: ClientPaymentProcessorFallback, val paymentRepository: PaymentRepository) {
	private val requestQueue = LinkedBlockingQueue<RequestPaymentDTO>()
	private val tasks: Array<CompletableFuture<Int>> = Array<CompletableFuture<Int>>(50) { CompletableFuture.completedFuture(1) }

	fun receivePayment(requestPayment: RequestPaymentDTO) {
		requestQueue.add(requestPayment)
	}

	fun summary(from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		return paymentRepository.getSummary(from, to)
	}

	@Scheduled(fixedDelay = 20)
	fun processar() {
		val requestedAt = Instant.now().atOffset(ZoneOffset.UTC)

		for (i in 1..50) {
			val request = requestQueue.poll()
			if (request == null) {
				break
			}

			val task = CompletableFuture.supplyAsync{
				clientDefault.processPayment(request.correlationId, request.amount, requestedAt)
				paymentRepository.saveDefault(request.amount, requestedAt)
				1
			}.exceptionally{_ ->
				clientFallback.processPayment(request.correlationId, request.amount, requestedAt)
				paymentRepository.saveFallback(request.amount, requestedAt)
				1
			}.exceptionally{_ ->
				requestQueue.add(request)
				-1
			}

			tasks[i - 1] = task
		}

		tasks.forEach{ task -> task.get() }
	}
}
