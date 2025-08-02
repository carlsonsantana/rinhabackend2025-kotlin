package io.github.rinhabackend2025_kotlin.repository

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import java.math.BigDecimal

import org.springframework.stereotype.Component
import org.springframework.jdbc.core.JdbcTemplate

@Component
class PaymentRepository(val jdbcTemplate: JdbcTemplate) {
	companion object {
		val QUERY_INSERT_PAYMENT = "INSERT INTO payment (correlation_id, amount, requested_at) VALUES (?, ?, ?)"
	}

	fun save(correlationId: UUID, amount: BigDecimal) {
		val requestedAt = Instant.now().atOffset(ZoneOffset.UTC)

		jdbcTemplate.update(QUERY_INSERT_PAYMENT, correlationId.toString(), amount, requestedAt)
	}
}
