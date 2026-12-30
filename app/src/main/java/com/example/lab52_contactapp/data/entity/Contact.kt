package com.example.lab52_contactapp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val avatarPath: String? = null,
    val isFavorite: Boolean = false
)
