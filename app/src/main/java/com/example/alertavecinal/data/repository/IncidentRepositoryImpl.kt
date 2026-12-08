package com.example.alertavecinal.data.repository

import com.example.alertavecinal.data.local.dao.IncidentDao
import com.example.alertavecinal.data.mapper.toDomain
import com.example.alertavecinal.data.mapper.toDto
import com.example.alertavecinal.data.mapper.toEntity
import com.example.alertavecinal.data.remote.source.FirestoreIncidentSource
import com.example.alertavecinal.data.util.ImageCompressor
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.model.IncidentCategory
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.domain.model.IncidentStatus
import com.example.alertavecinal.domain.repository.IncidentRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Singleton
class IncidentRepositoryImpl @Inject constructor(
    private val incidentDao: IncidentDao,
    private val firestoreSource: FirestoreIncidentSource,
    private val imageCompressor: ImageCompressor,
    private val auth: FirebaseAuth
) : IncidentRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        firestoreSource.observeRemoteIncidents()
            .onEach { remoteDtos ->
                val entities = remoteDtos.map { it.toEntity(isSynced = true) }
                incidentDao.replaceSyncedIncidents(entities)
            }
            .catch { }
            .launchIn(scope)
    }

    override fun observeIncidents(
        userLocation: GeoPoint?,
        radiusKm: Float,
        enabledCategories: Set<IncidentCategory>
    ): Flow<List<IncidentReport>> {
        return incidentDao.observeAllIncidents().map { entities ->
            entities.map { it.toDomain() }.filter { report ->
                val matchesCategory = report.category in enabledCategories

                val matchesDistance = if (userLocation != null) {
                    val distance = calculateDistanceKm(
                        userLocation.latitude,
                        userLocation.longitude,
                        report.latitude,
                        report.longitude
                    )
                    distance <= radiusKm
                } else {
                    true
                }

                matchesCategory && matchesDistance
            }
        }
    }

    override fun observeIncidentById(id: String): Flow<IncidentReport?> {
        return incidentDao.observeIncidentById(id).map { it?.toDomain() }
    }

    override suspend fun createIncident(
        title: String,
        description: String,
        category: IncidentCategory,
        latitude: Double,
        longitude: Double,
        localImageUri: String
    ): Result<IncidentReport> = withContext(Dispatchers.IO) {
        runCatching {
            val currentUser = auth.currentUser
            val authorId = currentUser?.uid ?: "anonymous_user"
            val authorEmail = currentUser?.email ?: "anonymous@alertavecinal.com"
            val id = UUID.randomUUID().toString()
            val createdAt = System.currentTimeMillis()

            val compressedImageData = imageCompressor.compressUriToBase64(localImageUri)

            val report = IncidentReport(
                id = id,
                title = title,
                description = description,
                category = category,
                status = IncidentStatus.PENDING,
                latitude = latitude,
                longitude = longitude,
                imageData = compressedImageData,
                authorId = authorId,
                authorEmail = authorEmail,
                createdAt = createdAt,
                confirmedByUserIds = listOf(authorId),
                isSynced = false
            )

            try {
                withTimeout(6000L) {
                    firestoreSource.saveIncident(report.toEntity(isSynced = true).toDto())
                }
                val syncedReport = report.copy(isSynced = true)
                incidentDao.upsertIncident(syncedReport.toEntity(isSynced = true))
                syncedReport
            } catch (e: Exception) {
                incidentDao.upsertIncident(report.toEntity(isSynced = false))
                report
            }
        }
    }

    override suspend fun toggleConfirmationVote(incidentId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val userId = auth.currentUser?.uid ?: return@runCatching
            firestoreSource.toggleVote(incidentId, userId)
        }
    }

    override suspend fun updateIncidentStatus(
        incidentId: String,
        newStatus: IncidentStatus
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            firestoreSource.updateStatus(incidentId, newStatus.name)
        }
    }

    override suspend fun syncPendingIncidents(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val pendingEntities = incidentDao.getUnsyncedIncidents()
            var syncedCount = 0

            for (entity in pendingEntities) {
                try {
                    val compressedImageData = imageCompressor.compressUriToBase64(entity.imageData)
                    val updatedEntity = entity.copy(imageData = compressedImageData, isSynced = true)

                    firestoreSource.saveIncident(updatedEntity.toDto())
                    incidentDao.upsertIncident(updatedEntity)
                    syncedCount++
                } catch (e: Exception) {
                }
            }
            syncedCount
        }
    }

    private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
