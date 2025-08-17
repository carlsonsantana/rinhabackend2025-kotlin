package io.github.rinhabackend2025_kotlin.client.dto

import java.math.BigDecimal
import java.time.OffsetDateTime

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonFormat
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding

@RegisterReflectionForBinding
data class RequestProcessPaymentDTO(
	val correlationId: String,
	val amount: BigDecimal,
	@JsonFormat(pattern="yyyy-MM-dd'T'HH:mm:ss.SSSX")
	val requestedAt: OffsetDateTime,
)
