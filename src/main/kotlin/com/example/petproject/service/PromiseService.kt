package com.example.petproject.service

import com.example.petproject.dto.CreatePromiseRequest
import com.example.petproject.dto.PromiseResponse
import com.example.petproject.model.Promise
import com.example.petproject.model.PromiseStatus
import com.example.petproject.repository.PromiseRepository
import com.example.petproject.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class PromiseService(
    private val promiseRepository: PromiseRepository,
    private val userRepository: UserRepository,
    private val userService: UserService
) {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @Transactional
    fun createPromise(request: CreatePromiseRequest, userId: Long): PromiseResponse {
        val user = userRepository.findById(userId)
            .orElseThrow { IllegalArgumentException("User not found") }

        val expiresAt = LocalDateTime.now().plusMinutes(request.durationMinutes.toLong() + 5) // +5 минут на выполнение

        val promise = Promise(
            description = request.description,
            durationMinutes = request.durationMinutes,
            status = PromiseStatus.PENDING,
            expiresAt = expiresAt,
            user = user
        )

        val savedPromise = promiseRepository.save(promise)
        return toResponse(savedPromise)
    }

    @Transactional
    fun startPromise(promiseId: Long, userId: Long): PromiseResponse {
        val promise = promiseRepository.findById(promiseId)
            .orElseThrow { IllegalArgumentException("Promise not found") }

        if (promise.user.id != userId) {
            throw IllegalArgumentException("Promise does not belong to user")
        }

        if (promise.status != PromiseStatus.PENDING) {
            throw IllegalStateException("Promise is not in PENDING status")
        }

        promise.status = PromiseStatus.IN_PROGRESS
        promise.startedAt = LocalDateTime.now()

        val updatedPromise = promiseRepository.save(promise)
        return toResponse(updatedPromise)
    }

    @Transactional
    fun completePromise(promiseId: Long, userId: Long): PromiseResponse {
        val promise = promiseRepository.findById(promiseId)
            .orElseThrow { IllegalArgumentException("Promise not found") }

        if (promise.user.id != userId) {
            throw IllegalArgumentException("Promise does not belong to user")
        }

        if (promise.status == PromiseStatus.COMPLETED) {
            throw IllegalStateException("Promise already completed")
        }

        promise.status = PromiseStatus.COMPLETED
        promise.completedAt = LocalDateTime.now()

        val updatedPromise = promiseRepository.save(promise)
        return toResponse(updatedPromise)
    }

    @Transactional
    fun failPromise(promiseId: Long, userId: Long): PromiseResponse {
        val promise = promiseRepository.findById(promiseId)
            .orElseThrow { IllegalArgumentException("Promise not found") }

        if (promise.user.id != userId) {
            throw IllegalArgumentException("Promise does not belong to user")
        }

        if (promise.status == PromiseStatus.COMPLETED) {
            throw IllegalStateException("Cannot fail a completed promise")
        }

        promise.status = PromiseStatus.FAILED

        val updatedPromise = promiseRepository.save(promise)
        return toResponse(updatedPromise)
    }

    fun getPromiseHistory(userId: Long): List<PromiseResponse> {
        val promises = promiseRepository.findByUserIdOrderByCreatedAtDesc(userId)
        return promises.map { toResponse(it) }
    }

    fun getPromise(promiseId: Long, userId: Long): PromiseResponse {
        val promise = promiseRepository.findById(promiseId)
            .orElseThrow { IllegalArgumentException("Promise not found") }

        if (promise.user.id != userId) {
            throw IllegalArgumentException("Promise does not belong to user")
        }

        return toResponse(promise)
    }

    private fun toResponse(promise: Promise): PromiseResponse {
        return PromiseResponse(
            id = promise.id,
            description = promise.description,
            durationMinutes = promise.durationMinutes,
            status = promise.status.name,
            createdAt = promise.createdAt.format(dateFormatter),
            startedAt = promise.startedAt?.format(dateFormatter),
            completedAt = promise.completedAt?.format(dateFormatter),
            expiresAt = promise.expiresAt?.format(dateFormatter)
        )
    }
}

