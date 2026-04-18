package com.velocitytimer.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey
    val id: String,
    val username: String,
    val avatar: String,           // emoji or future URI
    val createdAt: Long = System.currentTimeMillis(),
    val syncStatus: String = "local"  // "local" | "synced" | "pending"
)
