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
import io.github.rinhabackend2025_kotlin.enums.PaymentStatus
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorDefault
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorFallback
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

@Service
class PaymentService(val clientDefault: ClientPaymentProcessorDefault, val clientFallback: ClientPaymentProcessorFallback, val paymentRepository: PaymentRepository) {
	private val requestQueue = LinkedBlockingQueue<RequestProcessPaymentDTO>()

	fun receivePayment(requestPayment: RequestPaymentDTO) {
		val requestedAt = Instant.now().atOffset(ZoneOffset.UTC)
		val requestProcessPayment = RequestProcessPaymentDTO(requestPayment.correlationId, requestPayment.amount, requestedAt)

		requestQueue.add(requestProcessPayment)
	}

	fun summary(from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		val summaryDefault = paymentRepository.getSummary(PaymentStatus.PROCESSED_DEFAULT, from, to)
		val summaryFallback = paymentRepository.getSummary(PaymentStatus.PROCESSED_FALLBACK, from, to)

		return ResponsePaymentsSummaryDTO(summaryDefault, summaryFallback)
	}

	@Scheduled(fixedDelay = 50)
	fun processar() {
		var length = Math.min(requestQueue.size, 20)
		var tasks = ArrayList<CompletableFuture<Int>>(length)

		for (i in 1..length) {
			val request = requestQueue.take()
			val task = CompletableFuture.supplyAsync{
				clientDefault.processPayment(request.correlationId, request.amount, request.requestedAt)
				paymentRepository.save(request.correlationId, request.amount, request.requestedAt, PaymentStatus.PROCESSED_DEFAULT)
				1
			}.exceptionally{_ ->
				clientFallback.processPayment(request.correlationId, request.amount, request.requestedAt)
				paymentRepository.save(request.correlationId, request.amount, request.requestedAt, PaymentStatus.PROCESSED_FALLBACK)
				1
			}.exceptionally{_ ->
				requestQueue.add(request)
				-1
			}
			tasks.add(task)
		}

		tasks.forEach{ task -> task.get() }
	}
}
