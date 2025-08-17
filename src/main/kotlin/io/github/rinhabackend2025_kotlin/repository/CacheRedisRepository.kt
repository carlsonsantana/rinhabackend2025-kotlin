package io.github.rinhabackend2025_kotlin.repository

import java.time.OffsetDateTime
import java.util.concurrent.TimeUnit
import java.util.function.Supplier

import org.springframework.stereotype.Component
import org.springframework.context.annotation.Profile
import org.redisson.api.RLock
import org.redisson.api.RedissonClient
import org.redisson.api.RMapCache

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
@Profile("redis")
class CacheRedisRepository(val redissonClient: RedissonClient): CacheRepository {
	override fun getOrExecute(key: String, supplier: Supplier<ResponseHealthCheckDTO>): ResponseHealthCheckDTO {
		val mapCache: RMapCache<String, String> = redissonClient.getMapCache(key)
		var failingString = mapCache.get("failing")
		var minResponseTimeString = mapCache.get("minResponseTime")

		if ((failingString != null) && (minResponseTimeString != null)) {
			val failing = java.lang.Boolean.valueOf(failingString)
			val minResponseTime = Integer.parseInt(minResponseTimeString)

			return ResponseHealthCheckDTO(failing, minResponseTime)
		}

		var lock: RLock? = null
		try {
			lock = redissonClient.getLock("lock")
			lock!!.lock(5, TimeUnit.SECONDS)

			failingString = mapCache.get("failing")
			minResponseTimeString = mapCache.get("minResponseTime")

			if ((failingString != null) && (minResponseTimeString != null)) {
				val failing = java.lang.Boolean.valueOf(failingString)
				val minResponseTime = Integer.parseInt(minResponseTimeString)

				return ResponseHealthCheckDTO(failing, minResponseTime)
			}

			val response = supplier.get()
			mapCache.put("failing", java.lang.Boolean.toString(response.failing), 5, TimeUnit.SECONDS)
			mapCache.put("minResponseTime", Integer.toString(response.minResponseTime), 5, TimeUnit.SECONDS)

			return response
		} finally {
			if (lock != null) {
				lock.unlock()
			}
		}
	}
}
