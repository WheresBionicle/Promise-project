package com.example.petproject.service

import com.example.petproject.dto.AuthResponse
import com.example.petproject.dto.LoginRequest
import com.example.petproject.dto.RegisterRequest
import com.example.petproject.model.User
import com.example.petproject.repository.UserRepository
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        if (userRepository.existsByUsername(request.username)) {
            throw IllegalArgumentException("Username already exists")
        }
        if (userRepository.existsByEmail(request.email)) {
            throw IllegalArgumentException("Email already exists")
        }

        val user = User(
            username = request.username,
            email = request.email,
            password = passwordEncoder.encode(request.password)
        )

        val savedUser = userRepository.save(user)
        val token = jwtService.generateToken(savedUser.username)

        return AuthResponse(
            token = token,
            username = savedUser.username,
            email = savedUser.email
        )
    }

    fun login(request: LoginRequest): AuthResponse {
        authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(request.username, request.password)
        )

        val user = userRepository.findByUsername(request.username)
            .orElseThrow { IllegalArgumentException("Invalid username or password") }

        val token = jwtService.generateToken(user.username)

        return AuthResponse(
            token = token,
            username = user.username,
            email = user.email
        )
    }

    fun getCurrentUserId(): Long {
        val authentication = org.springframework.security.core.context.SecurityContextHolder
            .getContext().authentication
        val username = authentication?.name ?: throw IllegalStateException("User not authenticated")
        val user = userRepository.findByUsername(username)
            .orElseThrow { IllegalStateException("User not found") }
        return user.id
    }
}

