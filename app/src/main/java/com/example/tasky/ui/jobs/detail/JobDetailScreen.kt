package com.example.tasky.ui.jobs.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.tasky.ui.theme.TaskyColors
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.tasky.data.remote.SupabaseClient
import com.example.tasky.ui.map.TaskyOsmTileSource
import com.example.tasky.ui.map.hasLocationPermission
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.delay
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun JobDetailScreen(
    jobId: String,
    viewModel: JobDetailViewModel,
    onNavigateBack: () -> Unit,
    goToApplicants: (String) -> Unit,
    onEditClick: () -> Unit,
    onDeleteSuccess: () -> Unit
) {
    val state = viewModel.state

    // Estado para diálogo de confirmación de borrado
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Capa que dibuja la ubicación actual del dispositivo (si hay permiso).
    var myLocationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    DisposableEffect(Unit) {
        onDispose { myLocationOverlay?.disableMyLocation() }
    }

    LaunchedEffect(key1 = jobId) {
        viewModel.loadJobById(jobId)
        viewModel.checkRejectionStatus(jobId)
    }

    Box(modifier = Modifier.fillMaxSize().background(TaskyColors.Brand)) {
        if (state.isLoading && state.job == null) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color.White)
        }

        state.job?.let { job ->
            Column(modifier = Modifier.fillMaxSize()) {

                // --- HEADER ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 60.dp, start = 16.dp, end = 24.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                    }
                    Text(
                        modifier = Modifier.padding(start = 50.dp),
                        text = if (state.isOwner) "Detalles de mi trabajo" else "Detalles del trabajo",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // --- CONTENIDO ---
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                    color = TaskyColors.Background
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Header del trabajo (Imagen, Título y Pago)
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(80.dp),
                                color = TaskyColors.SurfaceVariant,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                AsyncImage(
                                    model = job.imageUrl,
                                    contentDescription = "Foto del trabajo",
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(job.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.Black)
                                Spacer(Modifier.height(4.dp))
                                Text("Categoría: ${job.category}", color = TaskyColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
                                Text("Pago: $${job.payment} MXN", color = TaskyColors.Success, fontWeight = FontWeight.Bold)

                                // --- CORRECCIÓN INTEGRACIÓN POSTGRES: MAPEO DEL ESTADO ACTUAL CONTRA EL CONSTRAINT ---
                                val estadoLegible = when (job.status) {
                                    "abierto" -> "Pendiente"
                                    "en_progreso" -> "En proceso"
                                    "completado" -> "Terminado"
                                    "cancelado" -> "Cancelado"
                                    else -> job.status ?: "Pendiente"
                                }

                                Surface(
                                    color = TaskyColors.SurfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    Text(
                                        text = "Estado: $estadoLegible",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TaskyColors.BrandDark
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))

                        // DESCRIPCIÓN
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Descripción", fontWeight = FontWeight.Bold, color = Color.Black)
                                Spacer(Modifier.height(8.dp))
                                Text(job.description ?: "Sin descripción.", color = Color.DarkGray, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // UBICACIÓN
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = TaskyColors.Brand, modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text("Ubicación", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                                }

                                Spacer(Modifier.height(12.dp))

                                val locationPoint = remember(job.locationApprox) {
                                    try {
                                        val coords = job.locationApprox.split(",")
                                        GeoPoint(coords[0].toDouble(), coords[1].toDouble())
                                    } catch (e: Exception) {
                                        GeoPoint(19.5438, -96.9102)
                                    }
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth().height(180.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, TaskyColors.Border)
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        var detailMap by remember { mutableStateOf<org.osmdroid.views.MapView?>(null) }
                                        AndroidView(
                                            modifier = Modifier.fillMaxSize(),
                                            factory = { ctx ->
                                                MapView(ctx).apply {
                                                    setTileSource(TaskyOsmTileSource)
                                                    overlays.add(CopyrightOverlay(ctx))
                                                    setMultiTouchControls(true)
                                                    setBuiltInZoomControls(false)
                                                    controller.setZoom(17.5)
                                                    controller.setCenter(locationPoint)

                                                    val locationOverlay =
                                                        MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                                                    locationOverlay.setDrawAccuracyEnabled(true)
                                                    if (ctx.hasLocationPermission()) {
                                                        locationOverlay.enableMyLocation()
                                                    }
                                                    overlays.add(locationOverlay)
                                                    myLocationOverlay = locationOverlay

                                                    val marker = Marker(this).apply {
                                                        position = locationPoint
                                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                                        title = job.title
                                                    }
                                                    overlays.add(marker)
                                                    detailMap = this
                                                }
                                            },
                                            update = { mapView ->
                                                mapView.controller.animateTo(locationPoint)
                                            }
                                        )

                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SmallFloatingActionButton(
                                                onClick = { detailMap?.controller?.zoomIn() },
                                                modifier = Modifier.size(48.dp),
                                                containerColor = Color.White,
                                                contentColor = TaskyColors.Brand
                                            ) { Text("+", fontWeight = FontWeight.Bold, color = TaskyColors.Brand) }
                                            SmallFloatingActionButton(
                                                onClick = { detailMap?.controller?.zoomOut() },
                                                modifier = Modifier.size(48.dp),
                                                containerColor = Color.White,
                                                contentColor = TaskyColors.Brand
                                            ) { Text("−", fontWeight = FontWeight.Bold, color = TaskyColors.Brand) }
                                        }

                                        Text(
                                            text = "Mapa de ubicación aproximada del trabajo. Usa los botones + y − para acercar o alejar.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TaskyColors.TextSecondary,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(8.dp)
                                                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                                .padding(4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // FECHA Y HORA
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Fecha", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TaskyColors.TextSecondary)
                                    Text(job.date, color = Color.Black)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Hora", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TaskyColors.TextSecondary)
                                    Text(job.time, color = Color.Black)
                                }
                            }
                        }

                        Spacer(Modifier.height(32.dp))

                        // BOTONES DE ACCIÓN
                        val currentUserId = SupabaseClient.client.auth.currentUserOrNull()?.id

                        if (state.isOwner) {
                            // VISTA DEL DUEÑO (OFERTANTE)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (job.isClosed) {
                                    Surface(
                                        color = TaskyColors.SuccessContainer,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("¡Trabajo Asignado!", fontWeight = FontWeight.Bold, color = TaskyColors.Success)
                                                Text("Ya has elegido a un trabajador para esta chamba.", fontSize = 13.sp, color = TaskyColors.TextSecondary)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                job.acceptedWorkerId?.let { workerId ->
                                                    TextButton(onClick = { goToApplicants(jobId) }) {
                                                        Text("Ver quién", fontWeight = FontWeight.Bold, color = TaskyColors.Success)
                                                    }
                                                }

                                                Spacer(Modifier.width(4.dp))

                                                if (state.isActionLoading) {
                                                    CircularProgressIndicator(color = TaskyColors.Success, modifier = Modifier.size(20.dp))
                                                } else {
                                                    TextButton(onClick = { viewModel.liberarTrabajo() }) {
                                                        Text("Reabrir", fontWeight = FontWeight.Bold, color = TaskyColors.Error)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { goToApplicants(jobId) },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TaskyColors.Brand),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Ver postulantes", fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Button(
                                        onClick = onEditClick,
                                        modifier = Modifier.weight(1f).height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, TaskyColors.TextSecondary),
                                        enabled = !job.isClosed
                                    ) {
                                        Text("Editar", fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    Button(
                                        onClick = { showDeleteConfirmDialog = true },
                                        modifier = Modifier.weight(1f).height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TaskyColors.Error),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text("Borrar", fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        } else {
                            // === VISTA DE LOS POSTULANTES / EXTERNOS ===
                            val isClosed = job.isClosed
                            val amIAccepted = isClosed && job.acceptedWorkerId == currentUserId

                            when {
                                state.isCurrentWorkerRejected -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        colors = CardDefaults.cardColors(containerColor = TaskyColors.ErrorContainer),
                                        border = BorderStroke(1.dp, TaskyColors.Error),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = "Lo lamentamos", fontWeight = FontWeight.Bold, color = TaskyColors.Error, fontSize = 16.sp)
                                            Text(text = "No fuiste seleccionado para realizar este trabajo.", fontSize = 13.sp, color = Color.DarkGray)
                                        }
                                    }
                                }

                                amIAccepted -> {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            color = TaskyColors.SuccessContainer,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "¡Fuiste aceptado para el trabajo!",
                                                modifier = Modifier.padding(16.dp),
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TaskyColors.Success,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }

                                        Button(
                                            onClick = { viewModel.onStatusButtonClick() },
                                            modifier = Modifier.fillMaxWidth().height(56.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = TaskyColors.Brand),
                                            shape = RoundedCornerShape(16.dp),
                                            enabled = !state.isActionLoading
                                        ) {
                                            if (state.isActionLoading) {
                                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                            } else {
                                                Text("Cambiar estado", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            }
                                        }
                                    }
                                }

                                isClosed -> {
                                    Button(
                                        onClick = { },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = TaskyColors.TextSecondary),
                                        shape = RoundedCornerShape(16.dp),
                                        enabled = false
                                    ) {
                                        Text("Trabajo ya asignado", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                else -> {
                                    Button(
                                        onClick = { viewModel.onMainActionClick() },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (state.isApplied) TaskyColors.Error else TaskyColors.Brand
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        enabled = !state.isActionLoading && !state.isLoading
                                    ) {
                                        if (state.isActionLoading) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = if (state.isApplied) "Cancelar postulación" else "Postularse al trabajo",
                                                fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }

        // --- CORRECCIÓN INTEGRACIÓN POSTGRES: DIÁLOGO SELECCIÓN DE STATUS HOMOLOGADO ---
        if (state.showStatusDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.onDismissStatusDialog() },
                title = { Text("Selecciona el nuevo estado", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Emparejamos el valor real de Postgres con el string amigable
                        val estadosCompatibles = listOf(
                            "abierto" to "Pendiente",
                            "en_progreso" to "En proceso",
                            "completado" to "Terminado"
                        )

                        estadosCompatibles.forEach { (valorPostgres, textoVisual) ->
                            OutlinedButton(
                                onClick = { viewModel.onStatusSelected(valorPostgres) }, // Enviamos el valor correcto en snake_case
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(textoVisual, fontWeight = FontWeight.Medium, color = Color.Black)
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { viewModel.onDismissStatusDialog() }) {
                        Text("Cancelar", color = TaskyColors.Error)
                    }
                }
            )
        }

        // --- CORRECCIÓN INTEGRACIÓN POSTGRES: DIÁLOGO CONFIRMACIÓN TRADUCIDO ---
        if (state.showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.onDismissDialog() },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmAction() }) {
                        Text("Confirmar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.onDismissDialog() }) { Text("Cancelar") }
                },
                title = { Text("Confirmación") },
                text = {
                    val textoDialogo = if (state.selectedStatus != null) {
                        val nombreBonito = when(state.selectedStatus) {
                            "abierto" -> "Pendiente"
                            "en_progreso" -> "En proceso"
                            "completado" -> "Terminado"
                            else -> state.selectedStatus
                        }
                        "¿Estás seguro de que quieres cambiar el estado a \"$nombreBonito\"?"
                    } else {
                        if (state.isApplied) "¿Estás seguro de que quieres cancelar tu postulación?" else "¿Quieres postularte para este trabajo?"
                    }
                    Text(textoDialogo)
                }
            )
        }

        // --- FEEDBACK (SNACKBAR) ---
        state.userMessage?.let { message ->
            Snackbar(
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.clearUserMessage() }) { Text("OK", color = Color.White) }
                }
            ) { Text(message) }
            LaunchedEffect(message) {
                delay(3000)
                viewModel.clearUserMessage()
            }
        }

        // --- DELETE CONFIRMATION DIALOG ---
        if (showDeleteConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirmDialog = false },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Estás seguro de que quieres borrar este trabajo? Esta acción no se puede deshacer.") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.eliminarChamba { onDeleteSuccess() }
                    }) { Text("Confirmar", fontWeight = FontWeight.Bold, color = TaskyColors.Error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun DetailSection(title: String, content: String) {
    Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
    Text(text = content, fontSize = 16.sp)
    Spacer(modifier = Modifier.height(16.dp))
}