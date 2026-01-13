package com.example.petproject.model

enum class PromiseStatus {
    PENDING,    // Ожидает выполнения
    IN_PROGRESS, // В процессе выполнения
    COMPLETED,  // Выполнено
    FAILED,     // Не выполнено
    EXPIRED     // Просрочено
}

