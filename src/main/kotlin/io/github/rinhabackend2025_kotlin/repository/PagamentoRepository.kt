package io.github.rinhabackend2025_kotlin.repository

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import java.math.BigDecimal

import org.springframework.stereotype.Component
import org.springframework.jdbc.core.JdbcTemplate

@Component
class PagamentoRepository(val jdbcTemplate: JdbcTemplate) {
	companion object {
		val QUERY_ADICIONAR_TRANSACAO = "INSERT INTO pagamento (id_pagamento, valor, realizado_em) VALUES (?, ?, ?)"
	}

	fun adicionarTransacao(correlationId: UUID, amount: BigDecimal) {
		val dataPagamento = Instant.now().atOffset(ZoneOffset.UTC)

		jdbcTemplate.update(QUERY_ADICIONAR_TRANSACAO, correlationId.toString(), amount, dataPagamento)
	}
}
