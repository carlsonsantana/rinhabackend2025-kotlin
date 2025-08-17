package io.github.rinhabackend2025_kotlin.repository

import java.util.function.Supplier

import org.springframework.stereotype.Component
import org.springframework.context.annotation.Profile

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
@Profile("!redis")
class CacheDefaultRepository(): CacheRepository {
	override fun getOrExecute(key: String, supplier: Supplier<ResponseHealthCheckDTO>): ResponseHealthCheckDTO {
		return supplier.get()
	}
}
