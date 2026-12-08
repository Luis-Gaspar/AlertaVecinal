package com.example.alertavecinal.data.remote.dto

data class IncidentDto(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val status: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val imageData: String = "",
    val authorId: String = "",
    val authorEmail: String = "",
    val createdAt: Long = 0L,
    val confirmedByUserIds: List<String> = emptyList()
)
