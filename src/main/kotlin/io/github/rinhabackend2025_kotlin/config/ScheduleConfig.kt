package io.github.rinhabackend2025_kotlin.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler

@Configuration
@EnableScheduling
class SchedulingConfig() {
	@Bean
	fun taskScheduler(): ThreadPoolTaskScheduler {
		val scheduler = ThreadPoolTaskScheduler()
		scheduler.setPoolSize(5)
		scheduler.initialize()

		return scheduler
	}
}
