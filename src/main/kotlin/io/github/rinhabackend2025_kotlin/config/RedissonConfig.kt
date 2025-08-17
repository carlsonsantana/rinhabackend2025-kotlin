package io.github.rinhabackend2025_kotlin.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.redisson.Redisson
import org.redisson.api.RedissonClient
import org.redisson.config.Config

@Configuration
@Profile("redis")
class RedissonConfig() {
	@Bean
	fun redissonClient(): RedissonClient {
		val config = Config()
		val singleServer = config.useSingleServer()
		singleServer.address = "redis://cacheredis:6379"

		return Redisson.create(config)
	}
}
