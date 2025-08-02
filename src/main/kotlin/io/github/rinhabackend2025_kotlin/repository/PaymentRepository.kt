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
		val QUERY_INSERT_PAYMENT = "INSERT INTO payment (correlation_id, amount) VALUES (?, ?)"
	}

	fun save(correlationId: UUID, amount: BigDecimal) {
		jdbcTemplate.update(QUERY_INSERT_PAYMENT, correlationId.toString(), amount)
	}
}
