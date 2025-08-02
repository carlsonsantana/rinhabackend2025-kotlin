package io.github.rinhabackend2025_kotlin.client.dto

import java.util.UUID
import java.math.BigDecimal

data class ResponseHealthCheckDTO(
	val failing: Boolean,
	val minResponseTime: Int,
)
