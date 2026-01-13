package com.example.petproject.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

data class CreatePromiseRequest(
    @field:NotBlank(message = "Description is required")
    val description: String,

    @field:Positive(message = "Duration must be positive")
    @field:Min(value = 5, message = "Duration must be at least 5 minutes")
    @field:Max(value = 15, message = "Duration must be at most 15 minutes")
    val durationMinutes: Int
)

data class PromiseResponse(
    val id: Long,
    val description: String,
    val durationMinutes: Int,
    val status: String,
    val createdAt: String,
    val startedAt: String?,
    val completedAt: String?,
    val expiresAt: String?
)

data class PromiseHistoryResponse(
    val promises: List<PromiseResponse>,
    val total: Int
)

