package com.example.petproject.model

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @NotBlank
    @Size(min = 3, max = 50)
    @Column(unique = true, nullable = false)
    val username: String,

    @NotBlank
    @Email
    @Column(unique = true, nullable = false)
    val email: String,

    @NotBlank
    @Size(min = 6)
    @Column(nullable = false)
    var password: String?,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @OneToMany(mappedBy = "user", cascade = [CascadeType.ALL], orphanRemoval = true)
    val promises: MutableList<Promise> = mutableListOf()
)

