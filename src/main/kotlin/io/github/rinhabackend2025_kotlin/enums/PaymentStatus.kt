package io.github.rinhabackend2025_kotlin.enums

enum class PaymentStatus(val status: Int) {
	NOT_PROCESSED(0),
	PROCESSED_DEFAULT(1),
	PROCESSED_FALLBACK(2),
}
