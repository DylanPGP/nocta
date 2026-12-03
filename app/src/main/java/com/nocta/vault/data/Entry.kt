package com.nocta.vault.data

import java.util.UUID

data class Entry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val username: String = "",
    val password: String = "",
    val url: String = "",
    val notes: String = "",
    val favorite: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)
