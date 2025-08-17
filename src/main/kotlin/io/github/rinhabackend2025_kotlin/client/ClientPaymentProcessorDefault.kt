package io.github.rinhabackend2025_kotlin.client

import org.springframework.stereotype.Component
import org.springframework.beans.factory.annotation.Value

@Component
class ClientPaymentProcessorDefault(@Value("\${application.clients.default}") baseUrl: String) : ClientPaymentProcessor(baseUrl)
