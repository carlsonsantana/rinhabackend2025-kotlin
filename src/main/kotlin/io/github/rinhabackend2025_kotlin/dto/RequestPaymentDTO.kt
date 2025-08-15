package io.github.rinhabackend2025_kotlin.dto

import java.math.BigDecimal

data class RequestPaymentDTO(
	val correlationId: String,
	val amount: BigDecimal,
)
