package com.example.petproject.service

import com.example.petproject.dto.FailureReason
import com.example.petproject.dto.StatisticsResponse
import com.example.petproject.model.PromiseStatus
import com.example.petproject.repository.PromiseRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class StatisticsService(
    private val promiseRepository: PromiseRepository
) {

    @Transactional(readOnly = true)
    fun getStatistics(userId: Long): StatisticsResponse {
        val allPromises = promiseRepository.findByUserIdOrderByCreatedAtDesc(userId)
        
        val totalPromises = allPromises.size
        val completedPromises = allPromises.count { it.status == PromiseStatus.COMPLETED }
        val failedPromises = allPromises.count { it.status == PromiseStatus.FAILED }
        val expiredPromises = allPromises.count { it.status == PromiseStatus.EXPIRED }
        
        val completionRate = if (totalPromises > 0) {
            (completedPromises.toDouble() / totalPromises.toDouble()) * 100.0
        } else {
            0.0
        }

        val currentStreak = calculateCurrentStreak(userId)
        val longestStreak = calculateLongestStreak(userId)
        val mostCommonFailures = getMostCommonFailures(userId)

        return StatisticsResponse(
            completionRate = completionRate,
            totalPromises = totalPromises,
            completedPromises = completedPromises,
            failedPromises = failedPromises,
            expiredPromises = expiredPromises,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            mostCommonFailures = mostCommonFailures
        )
    }

    private fun calculateCurrentStreak(userId: Long): Int {
        val completedPromises = promiseRepository.findCompletedPromisesOrderedByDate(userId)
        
        if (completedPromises.isEmpty()) return 0

        var streak = 0
        var lastDate: LocalDateTime? = null

        for (promise in completedPromises) {
            val completedDate = promise.completedAt ?: continue
            val dateOnly = completedDate.toLocalDate()

            if (lastDate == null) {
                val today = LocalDateTime.now().toLocalDate()
                if (dateOnly == today || dateOnly == today.minusDays(1)) {
                    streak = 1
                    lastDate = completedDate
                } else {
                    break
                }
            } else {
                val lastDateOnly = lastDate.toLocalDate()
                if (dateOnly == lastDateOnly.minusDays(1)) {
                    streak++
                    lastDate = completedDate
                } else if (dateOnly != lastDateOnly) {
                    break
                }
            }
        }

        return streak
    }

    private fun calculateLongestStreak(userId: Long): Int {
        val completedPromises = promiseRepository.findCompletedPromisesOrderedByDate(userId)
        
        if (completedPromises.isEmpty()) return 0

        var longestStreak = 0
        var currentStreak = 0
        var lastDate: LocalDateTime? = null

        for (promise in completedPromises.reversed()) {
            val completedDate = promise.completedAt ?: continue
            val dateOnly = completedDate.toLocalDate()

            if (lastDate == null) {
                currentStreak = 1
                lastDate = completedDate
            } else {
                val lastDateOnly = lastDate.toLocalDate()
                if (dateOnly == lastDateOnly.plusDays(1)) {
                    currentStreak++
                    lastDate = completedDate
                } else if (dateOnly != lastDateOnly) {
                    longestStreak = maxOf(longestStreak, currentStreak)
                    currentStreak = 1
                    lastDate = completedDate
                }
            }
        }

        return maxOf(longestStreak, currentStreak)
    }

    private fun getMostCommonFailures(userId: Long): List<FailureReason> {
        val failedPromises = promiseRepository.findByUserIdAndStatus(userId, PromiseStatus.FAILED)
        
        val failureCounts = failedPromises
            .groupBy { it.description }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(5)

        return failureCounts.map { (description, count) ->
            FailureReason(description = description, count = count)
        }
    }
}

