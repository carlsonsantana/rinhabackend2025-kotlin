package io.github.rinhabackend2025_kotlin.client.dto

import org.springframework.aot.hint.annotation.RegisterReflectionForBinding

@RegisterReflectionForBinding
data class ResponseHealthCheckDTO(
	val failing: Boolean,
	val minResponseTime: Int,
)
