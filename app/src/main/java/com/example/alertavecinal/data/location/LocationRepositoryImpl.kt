package com.example.alertavecinal.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.example.alertavecinal.domain.model.GeoPoint
import com.example.alertavecinal.domain.repository.LocationRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationRepository {

    private val defaultLocation = GeoPoint(17.0732, -96.7266)

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Result<GeoPoint> {
        return try {
            suspendCancellableCoroutine { continuation ->
                val cancellationTokenSource = CancellationTokenSource()
                fusedLocationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancellationTokenSource.token
                ).addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(Result.success(GeoPoint(location.latitude, location.longitude)))
                    } else {
                        fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                            if (lastLoc != null) {
                                continuation.resume(Result.success(GeoPoint(lastLoc.latitude, lastLoc.longitude)))
                            } else {
                                continuation.resume(Result.success(defaultLocation))
                            }
                        }.addOnFailureListener {
                            continuation.resume(Result.success(defaultLocation))
                        }
                    }
                }.addOnFailureListener {
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            continuation.resume(Result.success(GeoPoint(lastLoc.latitude, lastLoc.longitude)))
                        } else {
                            continuation.resume(Result.success(defaultLocation))
                        }
                    }.addOnFailureListener {
                        continuation.resume(Result.success(defaultLocation))
                    }
                }
            }
        } catch (e: SecurityException) {
            Result.success(defaultLocation)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeLocationUpdates(): Flow<GeoPoint> = callbackFlow {
        val loc = runCatching { getCurrentLocation().getOrNull() }.getOrNull() ?: defaultLocation
        trySend(loc)
        awaitClose { }
    }
}
