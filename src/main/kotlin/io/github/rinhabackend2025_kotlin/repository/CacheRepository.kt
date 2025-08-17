package io.github.rinhabackend2025_kotlin.repository

import java.util.function.Supplier

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

interface CacheRepository {
	fun getOrExecute(key: String, supplier: Supplier<ResponseHealthCheckDTO>): ResponseHealthCheckDTO
}
