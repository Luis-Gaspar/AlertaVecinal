package com.example.alertavecinal.domain.model

data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val status: IncidentStatus,
    val latitude: Double,
    val longitude: Double,
    val imageData: String,
    val authorId: String,
    val authorEmail: String,
    val createdAt: Long,
    val confirmedByUserIds: List<String> = emptyList(),
    val isSynced: Boolean = false
) {
    val voteCount: Int
        get() = confirmedByUserIds.size
}
