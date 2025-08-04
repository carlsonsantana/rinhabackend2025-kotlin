package io.github.rinhabackend2025_kotlin.controller

import java.time.OffsetDateTime
import java.math.BigDecimal

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestParam

import io.github.rinhabackend2025_kotlin.dto.RequestPaymentDTO
import io.github.rinhabackend2025_kotlin.dto.ResponsePaymentsSummaryDTO
import io.github.rinhabackend2025_kotlin.service.PaymentService

@RestController
class PaymentController(val paymentService: PaymentService) {
	@PostMapping("/payments")
	@ResponseStatus(HttpStatus.CREATED)
	fun receivePayment(@RequestBody requestPayment: RequestPaymentDTO): RequestPaymentDTO {
		paymentService.receivePayment(requestPayment)

		return requestPayment
	}

	@GetMapping("/payments-summary")
	fun summary(@RequestParam(required = false, defaultValue = "2020-01-01T00:00:00.000Z") from: OffsetDateTime, @RequestParam(required = false, defaultValue = "2030-01-01T00:00:00.000Z") to: OffsetDateTime): ResponsePaymentsSummaryDTO {
		val s1 = ResponsePaymentsSummaryDTO.Summary(0, BigDecimal.ZERO)
		val s2 = ResponsePaymentsSummaryDTO.Summary(0, BigDecimal.ONE)

		return ResponsePaymentsSummaryDTO(s1, s2)
	}
}
