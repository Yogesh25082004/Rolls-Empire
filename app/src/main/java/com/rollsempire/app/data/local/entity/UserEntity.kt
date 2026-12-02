package com.rollsempire.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val phoneNumber: String,
    val name: String,
    val passwordHash: String
)
