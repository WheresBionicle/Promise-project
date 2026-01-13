package com.example.petproject.controller

import com.example.petproject.dto.CreatePromiseRequest
import com.example.petproject.dto.PromiseHistoryResponse
import com.example.petproject.dto.PromiseResponse
import com.example.petproject.service.PromiseService
import com.example.petproject.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/promises")
class PromiseController(
    private val promiseService: PromiseService,
    private val userService: UserService
) {

    @PostMapping
    fun createPromise(@Valid @RequestBody request: CreatePromiseRequest): ResponseEntity<PromiseResponse> {
        return try {
            val userId = userService.getCurrentUserId()
            val response = promiseService.createPromise(request, userId)
            ResponseEntity.status(HttpStatus.CREATED).body(response)
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }

    @GetMapping
    fun getPromiseHistory(): ResponseEntity<PromiseHistoryResponse> {
        val userId = userService.getCurrentUserId()
        val promises = promiseService.getPromiseHistory(userId)
        return ResponseEntity.ok(PromiseHistoryResponse(promises = promises, total = promises.size))
    }

    @GetMapping("/{id}")
    fun getPromise(@PathVariable id: Long): ResponseEntity<PromiseResponse> {
        return try {
            val userId = userService.getCurrentUserId()
            val response = promiseService.getPromise(id, userId)
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        }
    }

    @PostMapping("/{id}/start")
    fun startPromise(@PathVariable id: Long): ResponseEntity<PromiseResponse> {
        return try {
            val userId = userService.getCurrentUserId()
            val response = promiseService.startPromise(id, userId)
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        } catch (e: IllegalStateException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }

    @PostMapping("/{id}/complete")
    fun completePromise(@PathVariable id: Long): ResponseEntity<PromiseResponse> {
        return try {
            val userId = userService.getCurrentUserId()
            val response = promiseService.completePromise(id, userId)
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        } catch (e: IllegalStateException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }

    @PostMapping("/{id}/fail")
    fun failPromise(@PathVariable id: Long): ResponseEntity<PromiseResponse> {
        return try {
            val userId = userService.getCurrentUserId()
            val response = promiseService.failPromise(id, userId)
            ResponseEntity.ok(response)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build()
        } catch (e: IllegalStateException) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).build()
        }
    }
}

