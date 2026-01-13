package com.example.petproject.model

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import java.time.LocalDateTime

@Entity
@Table(name = "promises")
data class Promise(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @NotBlank
    @Column(nullable = false, length = 500)
    val description: String,

    @Positive
    @Column(nullable = false)
    val durationMinutes: Int, // Длительность в минутах (5-15)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: PromiseStatus = PromiseStatus.PENDING,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "started_at")
    var startedAt: LocalDateTime? = null,

    @Column(name = "completed_at")
    var completedAt: LocalDateTime? = null,

    @Column(name = "expires_at")
    val expiresAt: LocalDateTime? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User
) {
    fun isExpired(): Boolean {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt) && status != PromiseStatus.COMPLETED
    }
}

