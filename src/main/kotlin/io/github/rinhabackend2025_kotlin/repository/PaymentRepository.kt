package io.github.rinhabackend2025_kotlin.repository

import java.time.Instant
import java.time.ZoneOffset
import java.time.OffsetDateTime
import java.util.UUID
import java.math.BigDecimal
import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.stereotype.Component
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper

import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO

@Component
class PaymentRepository(val jdbcTemplate: JdbcTemplate) {
	companion object {
		val QUERY_INSERT_PAYMENT = "INSERT INTO payment (correlation_id, amount, requested_at) VALUES (?, ?, ?)"
		val QUERY_SELECT_UNPROCESSED_PAYMENTS = "SELECT correlation_id, amount, requested_at FROM payment WHERE processed_at IS NULL"
		var QUERY_UPDATE_PROCESSED_PAYMENT = "UPDATE payment SET processed_at = ? WHERE correlation_id = ?"
	}

	fun save(correlationId: UUID, amount: BigDecimal) {
		val requestedAt = Instant.now().atOffset(ZoneOffset.UTC)

		jdbcTemplate.update(QUERY_INSERT_PAYMENT, correlationId.toString(), amount, requestedAt)
	}

	fun retrieveUnprocessedPayments(): List<RequestProcessPaymentDTO> {
		return jdbcTemplate.query(QUERY_SELECT_UNPROCESSED_PAYMENTS, object : RowMapper<RequestProcessPaymentDTO> {
			@Throws(SQLException::class)
			override fun mapRow(rs: ResultSet, rowNum: Int): RequestProcessPaymentDTO {
				return RequestProcessPaymentDTO(rs.getObject(1, UUID::class.java), rs.getObject(2, BigDecimal::class.java), rs.getObject(3, OffsetDateTime::class.java))
			}
		})
	}

	fun setPaymentAsProcessed(correlationId: UUID) {
		val processedAt = Instant.now().atOffset(ZoneOffset.UTC)

		jdbcTemplate.update(QUERY_UPDATE_PROCESSED_PAYMENT, processedAt, correlationId.toString())
	}
}
