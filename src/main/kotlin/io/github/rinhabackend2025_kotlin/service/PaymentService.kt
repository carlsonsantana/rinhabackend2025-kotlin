package io.github.rinhabackend2025_kotlin.service

import java.time.OffsetDateTime
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicBoolean
import java.time.Instant
import java.time.ZoneOffset

import jakarta.annotation.PostConstruct

import org.springframework.stereotype.Service
import org.springframework.scheduling.annotation.Scheduled

import io.github.rinhabackend2025_kotlin.repository.PaymentRepository
import io.github.rinhabackend2025_kotlin.dto.RequestPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO
import io.github.rinhabackend2025_kotlin.enums.PaymentStatus
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorDefault
import io.github.rinhabackend2025_kotlin.client.ClientPaymentProcessorFallback
import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

@Service
class PaymentService(val clientDefault: ClientPaymentProcessorDefault, val clientFallback: ClientPaymentProcessorFallback, val paymentRepository: PaymentRepository) {
	private val requestQueue = LinkedBlockingQueue<RequestProcessPaymentDTO>()
	private val executors = Executors.newVirtualThreadPerTaskExecutor()
	private val currentDefault = AtomicInteger()
	private val currentFallback = AtomicInteger()
	private val generatingSummary = AtomicBoolean()
	@Volatile
	private var lastResponseHealthCheckDefault = ResponseHealthCheckDTO(false, 0)
	@Volatile
	private var lastResponseHealthCheckFallback = ResponseHealthCheckDTO(false, 0)

	@Scheduled(fixedDelay = 5000)
	fun executeCheckHealth() {
		lastResponseHealthCheckDefault = clientDefault.getHealthCheck()
		lastResponseHealthCheckFallback = clientFallback.getHealthCheck()
	}

	fun receivePayment(requestPayment: RequestPaymentDTO) {
		val requestedAt = Instant.now().atOffset(ZoneOffset.UTC)
		val requestProcessPayment = RequestProcessPaymentDTO(requestPayment.correlationId, requestPayment.amount, requestedAt)

		requestQueue.add(requestProcessPayment)
	}

	fun summary(from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		generatingSummary.set(true)

		try {
			val summaryDefault = paymentRepository.getSummary(PaymentStatus.PROCESSED_DEFAULT, from, to)
			val summaryFallback = paymentRepository.getSummary(PaymentStatus.PROCESSED_FALLBACK, from, to)

			return ResponsePaymentsSummaryDTO(summaryDefault, summaryFallback)
		} finally {
			generatingSummary.lazySet(false)
		}
	}

	@PostConstruct
	fun executeProcessPayment() {
		generatingSummary.set(false)
		executors.submit {
			while (true) {
				processar()
			}
		}
	}

	private fun processar() {
		val choose = chooseProcessor()
		if (choose == 1) {
			processarDefault()
		} else if (choose == 2) {
			processarFallback()
		} else if (choose == 3) {
			Thread.sleep(500)
		}
	}

	private fun chooseProcessor(): Int {
		val defaultFailing = lastResponseHealthCheckDefault.failing
		val fallbackFailing = lastResponseHealthCheckFallback.failing
		val defaultValue = currentDefault.get()
		val fallbackValue = currentFallback.get()

		if (generatingSummary.get()) {
			return 3
		}

		if (defaultValue <= fallbackValue + 10) {
			if (!defaultFailing) {
				return 1
			} else if (!fallbackFailing) {
				return 2
			}
		} else {
			if (!fallbackFailing) {
				return 2
			} else if (!defaultFailing) {
				return 1
			}
		}

		return 3
	}

	private fun processarDefault() {
		currentDefault.incrementAndGet()
		var request = requestQueue.take()
		clientDefault.processPayment(request.correlationId, request.amount, request.requestedAt).thenRun{
			currentDefault.decrementAndGet()
			paymentRepository.save(request.correlationId, request.amount, request.requestedAt, PaymentStatus.PROCESSED_DEFAULT)
		}
	}

	private fun processarFallback() {
		currentFallback.incrementAndGet()
		var request = requestQueue.take()
		clientFallback.processPayment(request.correlationId, request.amount, request.requestedAt).thenRun{
			currentFallback.decrementAndGet()
			paymentRepository.save(request.correlationId, request.amount, request.requestedAt, PaymentStatus.PROCESSED_FALLBACK)
		}
	}
}
