package io.github.rinhabackend2025_kotlin.client.dto

data class ResponseHealthCheckDTO(
	val failing: Boolean,
	val minResponseTime: Int,
)
