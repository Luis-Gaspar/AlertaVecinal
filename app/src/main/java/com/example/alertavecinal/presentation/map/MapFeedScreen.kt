package com.example.alertavecinal.presentation.map

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.alertavecinal.domain.model.IncidentReport
import com.example.alertavecinal.presentation.components.Base64OrUriImage
import com.example.alertavecinal.presentation.components.CategoryBadge
import com.example.alertavecinal.presentation.components.StatusBadge
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint as OsmGeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapFeedScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: MapFeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AlertaVecinal") },
                actions = {
                    IconButton(onClick = viewModel::toggleViewMode) {
                        Icon(
                            imageVector = if (uiState.isMapMode) Icons.Filled.List else Icons.Filled.Map,
                            contentDescription = "Cambiar vista"
                        )
                    }
                    Box {
                        IconButton(onClick = viewModel::syncNow) {
                            Icon(imageVector = Icons.Filled.Sync, contentDescription = "Sincronizar")
                        }
                        if (uiState.pendingSyncCount > 0) {
                            Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                                Text(uiState.pendingSyncCount.toString())
                            }
                        }
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(imageVector = Icons.Filled.Settings, contentDescription = "Ajustes")
                    }
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(imageVector = Icons.Filled.Logout, contentDescription = "Cerrar Sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreate,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Reportar") }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (uiState.isMapMode) {
                AndroidView(
                    factory = { ctx ->
                        val osmConfig = Configuration.getInstance()
                        osmConfig.userAgentValue = "AlertaVecinal/1.0 (contact: admin@alertavecinal.edu.mx)"
                        MapView(ctx).apply {
                            tileProvider.clearTileCache()
                            val esriStreetSource = object : OnlineTileSourceBase(
                                "EsriWorldStreetMap",
                                0, 19, 256, ".jpg",
                                arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
                            ) {
                                override fun getTileURLString(pMapTileIndex: Long): String {
                                    val zoom = MapTileIndex.getZoom(pMapTileIndex)
                                    val x = MapTileIndex.getX(pMapTileIndex)
                                    val y = MapTileIndex.getY(pMapTileIndex)
                                    return "$baseUrl$zoom/$y/$x"
                                }
                            }
                            setTileSource(esriStreetSource)
                            setMultiTouchControls(true)
                            controller.setZoom(15.0)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { mapView ->
                        mapView.overlays.clear()
                        uiState.userLocation?.let { loc ->
                            val center = OsmGeoPoint(loc.latitude, loc.longitude)
                            mapView.controller.setCenter(center)
                        }
                        uiState.incidents.forEach { incident ->
                            val marker = Marker(mapView).apply {
                                position = OsmGeoPoint(incident.latitude, incident.longitude)
                                title = incident.title
                                snippet = incident.category.displayName
                                setOnMarkerClickListener { _, _ ->
                                    onNavigateToDetail(incident.id)
                                    true
                                }
                            }
                            mapView.overlays.add(marker)
                        }
                        mapView.invalidate()
                    }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.incidents) { incident ->
                        IncidentListItem(incident = incident, onClick = { onNavigateToDetail(incident.id) })
                    }
                }
            }

            if (uiState.statusMessage != null) {
                Snackbar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                    action = {
                        TextButton(onClick = {}) { Text("OK") }
                    }
                ) {
                    Text(uiState.statusMessage!!)
                }
            }
        }
    }
}

@Composable
fun IncidentListItem(incident: IncidentReport, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Base64OrUriImage(
                imageData = incident.imageData,
                contentDescription = null,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = incident.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryBadge(category = incident.category)
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = incident.status)
                }
                if (!incident.isSynced) {
                    Text(
                        text = "Pendiente de sincronizar",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
