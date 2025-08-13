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

import io.github.rinhabackend2025_kotlin.client.dto.RequestProcessPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO

@Component
class PaymentRepository(val jdbcTemplate: JdbcTemplate) {
	companion object {
		val QUERY_INSERT_PAYMENT_DEFAULT = "INSERT INTO payment_default (correlation_id, amount, requested_at) VALUES (?, ?, ?)"
		val QUERY_INSERT_PAYMENT_FALLBACK = "INSERT INTO payment_fallback (correlation_id, amount, requested_at) VALUES (?, ?, ?)"
		var QUERY_SELECT_SUMMARY = """
			SELECT MAX(totalRequestsDefault), MAX(totalAmountDefault), MAX(totalRequestsFallback), MAX(totalAmountFallback) FROM (
			SELECT COUNT(1) AS totalRequestsDefault, COALESCE(SUM(amount), 0.00) AS totalAmountDefault, 0 AS totalRequestsFallback, 0.00 AS totalAmountFallback FROM payment_default WHERE requested_at BETWEEN ? AND ?
			UNION SELECT 0 AS totalRequestsDefault, 0.00 AS totalAmountDefault, COUNT(1) AS totalRequestsFallback, COALESCE(SUM(amount), 0.00) AS totalAmountFallback FROM payment_fallback WHERE requested_at BETWEEN ? AND ?
			) AS payment
		"""
	}

	fun saveDefault(correlationId: UUID, amount: BigDecimal, requestedAt: OffsetDateTime) {
		jdbcTemplate.update(QUERY_INSERT_PAYMENT_DEFAULT, correlationId, amount, requestedAt)
	}

	fun saveFallback(correlationId: UUID, amount: BigDecimal, requestedAt: OffsetDateTime) {
		jdbcTemplate.update(QUERY_INSERT_PAYMENT_FALLBACK, correlationId, amount, requestedAt)
	}

	fun getSummary(from: OffsetDateTime, to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		return jdbcTemplate.queryForObject(QUERY_SELECT_SUMMARY, object : RowMapper<ResponsePaymentsSummaryDTO> {
			@Throws(SQLException::class)
			override fun mapRow(rs: ResultSet, rowNum: Int): ResponsePaymentsSummaryDTO {
				val summaryDefault = ResponsePaymentsSummaryDTO.Summary(rs.getInt(1), rs.getObject(2, BigDecimal::class.java))
				val summaryFallback = ResponsePaymentsSummaryDTO.Summary(rs.getInt(3), rs.getObject(4, BigDecimal::class.java))

				return ResponsePaymentsSummaryDTO(summaryDefault, summaryFallback)
			}
		}, from, to, from, to)!!
	}
}
