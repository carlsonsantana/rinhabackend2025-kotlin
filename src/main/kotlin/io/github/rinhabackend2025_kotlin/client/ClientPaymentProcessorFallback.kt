package io.github.rinhabackend2025_kotlin.client

import org.springframework.web.client.RestClient
import org.springframework.stereotype.Component
import org.springframework.beans.factory.annotation.Value

import io.github.rinhabackend2025_kotlin.client.dto.ResponseHealthCheckDTO

@Component
class ClientPaymentProcessorFallback(@Value("\${application.clients.fallback}") baseUrl: String) : ClientPaymentProcessor(baseUrl)
