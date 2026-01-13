package com.example.petproject.repository

import com.example.petproject.model.Promise
import com.example.petproject.model.PromiseStatus
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface PromiseRepository : JpaRepository<Promise, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: Long): List<Promise>
    fun findByUserIdAndStatus(userId: Long, status: PromiseStatus): List<Promise>
    
    @Query("SELECT p FROM Promise p WHERE p.user.id = :userId AND p.status = :status AND p.createdAt >= :fromDate")
    fun findByUserIdAndStatusAndCreatedAtAfter(
        @Param("userId") userId: Long,
        @Param("status") status: PromiseStatus,
        @Param("fromDate") fromDate: LocalDateTime
    ): List<Promise>
    
    @Query("SELECT p FROM Promise p WHERE p.status IN :statuses AND p.expiresAt < :now AND p.status != 'COMPLETED'")
    fun findExpiredPromises(@Param("statuses") statuses: List<PromiseStatus>, @Param("now") now: LocalDateTime): List<Promise>
    
    @Query("""
        SELECT p FROM Promise p 
        WHERE p.user.id = :userId 
        AND p.status = 'COMPLETED' 
        AND p.completedAt IS NOT NULL
        ORDER BY p.completedAt DESC
    """)
    fun findCompletedPromisesOrderedByDate(@Param("userId") userId: Long): List<Promise>
}

