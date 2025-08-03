package io.github.rinhabackend2025_kotlin.client.dto

import java.util.UUID
import java.math.BigDecimal
import java.time.OffsetDateTime

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonFormat

data class RequestProcessPaymentDTO(
	val correlationId: UUID,
	val amount: BigDecimal,
	@JsonProperty("timestamp")
	@JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSSX")
	val requestedAt: OffsetDateTime,
)
