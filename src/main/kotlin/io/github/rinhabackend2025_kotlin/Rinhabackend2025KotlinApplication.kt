package io.github.rinhabackend2025_kotlin

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.scheduling.annotation.EnableScheduling
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableScheduling
class Rinhabackend2025KotlinApplication

fun main(args: Array<String>) {
	runApplication<Rinhabackend2025KotlinApplication>(*args)
}
