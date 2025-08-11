package io.github.rinhabackend2025_kotlin.repository

import java.time.Instant
import java.time.ZoneOffset
import java.time.OffsetDateTime
import java.util.UUID
import java.math.BigDecimal
import java.sql.ResultSet
import java.sql.SQLException

import org.springframework.stereotype.Component
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper

import io.github.rinhabackend2025_kotlin.enums.PaymentStatus
import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO

@Component
class PaymentRepository(val jdbcTemplate: JdbcTemplate) {
	companion object {
		val QUERY_INSERT_PAYMENT = "INSERT INTO payment (correlation_id, amount, requested_at, status) VALUES (?, ?, ?, ?)"
		val QUERY_SELECT_UNPROCESSED_PAYMENTS = "SELECT correlation_id, amount, requested_at FROM payment WHERE status = 0"
		var QUERY_UPDATE_PROCESSED_PAYMENT = "UPDATE payment SET status = ? WHERE correlation_id = ?"
		var QUERY_SELECT_SUMMARY = "SELECT COUNT(1), COALESCE(SUM(amount), 0.00) FROM payment WHERE status = ? AND requested_at BETWEEN ? AND ?"
	}

	fun save(correlationId: UUID, amount: BigDecimal, requestedAt: OffsetDateTime, status: PaymentStatus) {
		jdbcTemplate.update(QUERY_INSERT_PAYMENT, correlationId.toString(), amount, requestedAt, status.status)
	}

	fun retrieveUnprocessedPayments(): List<RequestProcessPaymentDTO> {
		return jdbcTemplate.query(QUERY_SELECT_UNPROCESSED_PAYMENTS, object : RowMapper<RequestProcessPaymentDTO> {
			@Throws(SQLException::class)
			override fun mapRow(rs: ResultSet, rowNum: Int): RequestProcessPaymentDTO {
				return RequestProcessPaymentDTO(rs.getObject(1, UUID::class.java), rs.getObject(2, BigDecimal::class.java), rs.getObject(3, OffsetDateTime::class.java))
			}
		})
	}

	fun setPaymentAsProcessed(correlationId: UUID, status: PaymentStatus) {
		jdbcTemplate.update(QUERY_UPDATE_PROCESSED_PAYMENT, status.status, correlationId)
	}

	fun getSummary(status: PaymentStatus, from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO.Summary {
		return jdbcTemplate.query(QUERY_SELECT_SUMMARY, arrayOf(status.status, from, to), object : RowMapper<ResponsePaymentsSummaryDTO.Summary> {
			@Throws(SQLException::class)
			override fun mapRow(rs: ResultSet, rowNum: Int): ResponsePaymentsSummaryDTO.Summary {
				return ResponsePaymentsSummaryDTO.Summary(rs.getInt(1), rs.getObject(2, BigDecimal::class.java))
			}
		})[0]
	}
}
