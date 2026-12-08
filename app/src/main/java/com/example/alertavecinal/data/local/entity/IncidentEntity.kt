package com.example.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidents")
data class IncidentEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val imageData: String,
    val authorId: String,
    val authorEmail: String,
    val createdAt: Long,
    val confirmedByUserIdsJson: String,
    val isSynced: Boolean
)
