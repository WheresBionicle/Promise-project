package com.example.petproject.controller

import com.example.petproject.dto.StatisticsResponse
import com.example.petproject.service.StatisticsService
import com.example.petproject.service.UserService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/statistics")
class StatisticsController(
    private val statisticsService: StatisticsService,
    private val userService: UserService
) {

    @GetMapping
    fun getStatistics(): ResponseEntity<StatisticsResponse> {
        val userId = userService.getCurrentUserId()
        val statistics = statisticsService.getStatistics(userId)
        return ResponseEntity.ok(statistics)
    }
}

