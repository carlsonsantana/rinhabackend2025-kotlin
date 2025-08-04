package io.github.rinhabackend2025_kotlin.service

import java.time.OffsetDateTime

import org.springframework.stereotype.Service

import io.github.rinhabackend2025_kotlin.repository.PaymentRepository
import io.github.rinhabackend2025_kotlin.dto.RequestPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO
import io.github.rinhabackend2025_kotlin.enums.PaymentStatus

@Service
class PaymentService(val paymentRepository: PaymentRepository) {
	fun receivePayment(requestPayment: RequestPaymentDTO) {
		paymentRepository.save(requestPayment.correlationId, requestPayment.amount)
	}

	fun summary(from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		val summaryDefault = paymentRepository.getSummary(PaymentStatus.PROCESSED_DEFAULT, from, to)
		val summaryFallback = paymentRepository.getSummary(PaymentStatus.PROCESSED_FALLBACK, from, to)

		return ResponsePaymentsSummaryDTO(summaryDefault, summaryFallback)
	}
}
