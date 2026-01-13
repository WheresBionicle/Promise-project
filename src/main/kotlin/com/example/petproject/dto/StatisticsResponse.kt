package com.example.petproject.dto

data class StatisticsResponse(
    val completionRate: Double, // Процент выполненных обещаний
    val totalPromises: Int,
    val completedPromises: Int,
    val failedPromises: Int,
    val expiredPromises: Int,
    val currentStreak: Int, // Текущая серия выполненных подряд
    val longestStreak: Int, // Самая длинная серия
    val mostCommonFailures: List<FailureReason> // Самые частые провалы
)

data class FailureReason(
    val description: String,
    val count: Int
)

