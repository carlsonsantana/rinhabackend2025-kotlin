package io.github.rinhabackend2025_kotlin.dto

import java.math.BigDecimal

data class ResponsePaymentsSummaryDTO(
	val default: Summary,
	val fallback: Summary,
) {
	data class Summary(
		val totalRequests: Int,
		val totalAmount: BigDecimal
	)
}
