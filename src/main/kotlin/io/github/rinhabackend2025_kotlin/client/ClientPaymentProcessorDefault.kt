package io.github.rinhabackend2025_kotlin.client

import org.springframework.stereotype.Component
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO
import io.github.rinhabackend2025_kotlin.repository.CacheRepository

@Component
class ClientPaymentProcessorDefault(cacheRepository: CacheRepository, @Value("\${application.clients.default}") baseUrl: String) : ClientPaymentProcessor(cacheRepository, baseUrl) {
	@Scheduled(fixedDelay = 5100)
	override fun scheduleUpdateHealthCheck() {
		super.updateHealthCheck()
	}
}
