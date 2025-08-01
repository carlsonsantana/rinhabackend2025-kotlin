package io.github.rinhabackend2025_kotlin.service

import org.springframework.stereotype.Service

import io.github.rinhabackend2025_kotlin.repository.PagamentoRepository
import io.github.rinhabackend2025_kotlin.dto.RequestPaymentDTO

@Service
class PaymentService(val paymentRepository: PagamentoRepository) {
	fun receivePayment(requestPayment: RequestPaymentDTO) {
		paymentRepository.adicionarTransacao(requestPayment.correlationId, requestPayment.amount)
	}
}
