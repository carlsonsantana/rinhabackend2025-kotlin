package io.github.rinhabackend2025_kotlin.dto

import java.util.UUID
import java.math.BigDecimal

data class RequestPaymentDTO(
	val correlationId: UUID,
	val amount: BigDecimal,
)
