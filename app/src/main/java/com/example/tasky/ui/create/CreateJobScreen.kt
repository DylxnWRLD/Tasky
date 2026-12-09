package com.example.tasky.ui.create

import android.Manifest
import android.annotation.SuppressLint
import android.net.Uri
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.example.tasky.ui.theme.TaskyColors
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import coil.compose.AsyncImage
import com.example.tasky.ui.map.LOCATION_PERMISSIONS
import com.example.tasky.ui.map.TaskyOsmTileSource
import com.example.tasky.ui.map.hasLocationPermission
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@SuppressLint("ClickableViewAccessibility")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateJobScreen(
    viewModel: CreateJobViewModel,
    jobIdToEdit: String? = null, // <-- ID Opcional para Editar
    onNavigateBack: () -> Unit,
    onJobSaved: (String) -> Unit // <-- Recibe el mensaje para el Toast
) {
    val context = LocalContext.current

    // Estados de los campos
    var title by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }

    // Estados de error para las validaciones
    var titleError by remember { mutableStateOf(false) }
    var paymentError by remember { mutableStateOf(false) }
    var descError by remember { mutableStateOf(false) }
    var dateTimeError by remember { mutableStateOf(false) }

    // Estado para Categoría
    var expanded by remember { mutableStateOf(false) }
    val categorias = listOf("Jardinería", "Limpieza", "Carpintería", "Plomería", "Mecánica", "Electricidad", "Hogar")
    var selectedCategory by remember { mutableStateOf(categorias[0]) }

    // Estados de Imagen y Mapa
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrlVieja by remember { mutableStateOf<String?>(null) } // Guarda el link si ya tenía foto
    var selectedLocation by remember { mutableStateOf(GeoPoint(19.5438, -96.9102)) }

    // Referencias al mapa y a la capa que dibuja la ubicación del dispositivo
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var myLocationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }
    var locationPermissionGranted by remember { mutableStateOf(context.hasLocationPermission()) }

    // Estados para la fecha y hora
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    // --- EFECTOS PARA CARGAR LOS DATOS ---
    LaunchedEffect(jobIdToEdit) {
        if (jobIdToEdit != null) {
            viewModel.cargarChamba(jobIdToEdit)
        }
    }

    LaunchedEffect(viewModel.jobToEdit) {
        viewModel.jobToEdit?.let { job ->
            title = job.title
            payment = job.payment.toString()
            description = job.description
            date = job.date
            time = job.time
            selectedCategory = job.category
            imageUrlVieja = job.imageUrl

            // Reconstruir coordenadas del mapa
            val latLng = job.locationApprox.split(",")
            if (latLng.size == 2) {
                latLng[0].toDoubleOrNull()?.let { lat ->
                    latLng[1].toDoubleOrNull()?.let { lon ->
                        selectedLocation = GeoPoint(lat, lon)
                    }
                }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> imageUri = uri }

    // Centra el mapa en el dispositivo y activa el seguimiento de la ubicación.
    fun centerOnDeviceLocation() {
        val mapView = mapViewRef ?: return
        val overlay = myLocationOverlay ?: return
        overlay.enableMyLocation()
        overlay.enableFollowLocation()
        overlay.myLocation?.let { mapView.controller.animateTo(it) }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        locationPermissionGranted =
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (locationPermissionGranted) centerOnDeviceLocation()
    }

    // Al salir de la pantalla se dejan de escuchar las actualizaciones de ubicación.
    DisposableEffect(Unit) {
        onDispose { myLocationOverlay?.disableMyLocation() }
    }

    var showConfirmDialog by remember { mutableStateOf(false) }


    // Mantiene el mapa centrado cuando la ubicación del trabajo cambia (por ejemplo al editar).
    LaunchedEffect(selectedLocation) {
        mapViewRef?.controller?.animateTo(selectedLocation)
    }

    val brand = TaskyColors.Brand
    val errorColor = TaskyColors.Error
    Box(modifier = Modifier.fillMaxSize().background(brand)) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Encabezado dinámico
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 40.dp, start = 16.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = Color.White)
                }
                Text(
                    text = if (jobIdToEdit != null) "Editar trabajo" else "Publicar trabajo",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp),
                color = TaskyColors.Background
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxSize()) {

                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Detalles del trabajo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TaskyColors.TextPrimary)

                        // 1. Imagen (Prioridad a la nueva, si no la vieja)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(1.dp, TaskyColors.TextSecondary, RoundedCornerShape(16.dp))
                                .clickable { galleryLauncher.launch("image/*") }
                                .semantics { role = Role.Button; contentDescription = "Añadir foto del trabajo, opcional" },
                            contentAlignment = Alignment.Center
                        ) {
                            if (imageUri != null) {
                                AsyncImage(model = imageUri, contentDescription = "Foto seleccionada para el trabajo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            } else if (imageUrlVieja != null) {
                                AsyncImage(model = imageUrlVieja, contentDescription = "Foto actual del trabajo", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = TaskyColors.TextSecondary)
                                    Text("Añadir foto (opcional)", color = TaskyColors.TextSecondary)
                                }
                            }
                        }

                        // 2. Título
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it; titleError = false },
                            label = { Text("¿Qué hay que hacer?") },
                            isError = titleError,
                            supportingText = { if (titleError) Text("Ponle un título") },
                            trailingIcon = { if (titleError) Icon(Icons.Default.ErrorOutline, contentDescription = "Error: título requerido", tint = TaskyColors.Error) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TaskyColors.TextPrimary,
                                unfocusedTextColor = TaskyColors.TextPrimary
                            )
                        )

                        // 3. Categoría (Combo Box)
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Categoría") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TaskyColors.TextPrimary,
                                    unfocusedTextColor = TaskyColors.TextPrimary
                                )
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                categorias.forEach { item ->
                                    DropdownMenuItem(
                                        text = { Text(item) },
                                        onClick = { selectedCategory = item; expanded = false }
                                    )
                                }
                            }
                        }

                        // 4. Pago
                        OutlinedTextField(
                            value = payment,
                            onValueChange = { newValue ->
                                // Solo permitir números y un punto decimal
                                if (newValue.matches("^\\d*\\.?\\d*$".toRegex())) {
                                    payment = newValue
                                }
                            },
                            label = { Text("Pago estimado (MXN)") },
                            isError = paymentError,
                            supportingText = { if (paymentError) Text("Pon una cantidad válida (ej. 500)") else Text("Solo números, ej. 500") },
                            trailingIcon = { if (paymentError) Icon(Icons.Default.ErrorOutline, contentDescription = "Error: pago inválido", tint = TaskyColors.Error) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            prefix = { Text("$ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TaskyColors.TextPrimary,
                                unfocusedTextColor = TaskyColors.TextPrimary
                            )
                        )

                        // 5. Mapa (Ubicación exacta)
                        Text("Selecciona la ubicación", fontWeight = FontWeight.Bold)
                        Box(modifier = Modifier.fillMaxWidth().height(250.dp)) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, TaskyColors.Border)
                            ) {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        MapView(ctx).apply {
                                            setTileSource(TaskyOsmTileSource)
                                            overlays.add(CopyrightOverlay(ctx))
                                            setMultiTouchControls(true)
                                            setBuiltInZoomControls(false)
                                            controller.setZoom(16.0)
                                            controller.setCenter(selectedLocation)

                                            setOnTouchListener { view, event ->
                                                when (event.action) {
                                                    MotionEvent.ACTION_DOWN -> view.parent.requestDisallowInterceptTouchEvent(true)
                                                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> view.parent.requestDisallowInterceptTouchEvent(false)
                                                }
                                                false
                                            }

                                            // Punto con la ubicación actual del dispositivo.
                                            // Se añade antes del marcador para que el pin quede encima.
                                            val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                                            locationOverlay.setDrawAccuracyEnabled(true)
                                            overlays.add(locationOverlay)
                                            if (locationPermissionGranted) {
                                                locationOverlay.enableMyLocation()
                                            }
                                            myLocationOverlay = locationOverlay
                                            mapViewRef = this

                                            val marker = Marker(this).apply {
                                                position = selectedLocation
                                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                            }
                                            overlays.add(marker)
                                            overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                                                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                                    p?.let { selectedLocation = it; marker.position = it; invalidate() }
                                                    return true
                                                }
                                                override fun longPressHelper(p: GeoPoint?): Boolean = false
                                            }))
                                        }
                                    },
                                    update = { mapView ->
                                        // Mantiene el marcador sincronizado cuando cambian los datos
                                        // (por ejemplo al editar una chamba).
                                        val marker = mapView.overlays.filterIsInstance<Marker>().firstOrNull()
                                        marker?.position = selectedLocation
                                        mapView.invalidate()
                                    }
                                )
                            }

                            // Controles de zoom accesibles (alternativa a pellizco)
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SmallFloatingActionButton(
                                    onClick = { mapViewRef?.controller?.zoomIn() },
                                    modifier = Modifier.size(48.dp),
                                    containerColor = Color.White,
                                    contentColor = brand
                                ) { Text("+", fontWeight = FontWeight.Bold, color = brand) }
                                SmallFloatingActionButton(
                                    onClick = { mapViewRef?.controller?.zoomOut() },
                                    modifier = Modifier.size(48.dp),
                                    containerColor = Color.White,
                                    contentColor = brand
                                ) { Text("−", fontWeight = FontWeight.Bold, color = brand) }
                            }

                            // Botón para centrar el mapa en la ubicación actual.
                            SmallFloatingActionButton(
                                onClick = {
                                    locationPermissionGranted = context.hasLocationPermission()
                                    if (locationPermissionGranted) {
                                        centerOnDeviceLocation()
                                    } else {
                                        locationPermissionLauncher.launch(LOCATION_PERMISSIONS)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp)
                                    .size(48.dp),
                                containerColor = Color.White,
                                contentColor = brand
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MyLocation,
                                    contentDescription = "Usar mi ubicación actual"
                                )
                            }
                        }

                        Text(
                            text = "Ubicación seleccionada: ${String.format(java.util.Locale.US, "%.5f, %.5f", selectedLocation.latitude, selectedLocation.longitude)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TaskyColors.TextSecondary
                        )
                        Text(
                            text = "Puedes tocar el mapa, usar los botones +/− o el botón de mi ubicación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TaskyColors.TextSecondary
                        )

                        // 6. Descripción
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it; descError = false },
                            label = { Text("Descripción detallada") },
                            isError = descError,
                            supportingText = { if (descError) Text("Escribe de qué trata la chamba") },
                            trailingIcon = { if (descError) Icon(Icons.Default.ErrorOutline, contentDescription = "Error: descripción requerida", tint = TaskyColors.Error) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            minLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TaskyColors.TextPrimary,
                                unfocusedTextColor = TaskyColors.TextPrimary
                            )
                        )

                        // 7. Fecha y Hora
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = date,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Fecha") },
                                    placeholder = { Text("Seleccionar fecha") },
                                    isError = dateTimeError,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    trailingIcon = {
                                        if (dateTimeError) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = "Error: fecha requerida", tint = TaskyColors.Error)
                                        } else {
                                            Icon(Icons.Default.DateRange, contentDescription = "Selector de fecha")
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TaskyColors.TextPrimary,
                                        unfocusedTextColor = TaskyColors.TextPrimary
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showDatePicker = true }
                                        .semantics {
                                            role = Role.Button
                                            contentDescription = if (date.isBlank()) "Seleccionar fecha. Sin fecha seleccionada" else "Fecha seleccionada: $date. Toca para cambiar"
                                        }
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedTextField(
                                    value = time,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Hora") },
                                    placeholder = { Text("Seleccionar hora") },
                                    isError = dateTimeError,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    trailingIcon = {
                                        if (dateTimeError) {
                                            Icon(Icons.Default.ErrorOutline, contentDescription = "Error: hora requerida", tint = TaskyColors.Error)
                                        } else {
                                            Icon(Icons.Default.Schedule, contentDescription = "Selector de hora")
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TaskyColors.TextPrimary,
                                        unfocusedTextColor = TaskyColors.TextPrimary
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { showTimePicker = true }
                                        .semantics {
                                            role = Role.Button
                                            contentDescription = if (time.isBlank()) "Seleccionar hora. Sin hora seleccionada" else "Hora seleccionada: $time. Toca para cambiar"
                                        }
                                )
                            }
                        }
                        if (dateTimeError) {
                            Text("Falta seleccionar la fecha o la hora", color = errorColor, style = MaterialTheme.typography.bodySmall)
                        }

                        // Diálogos emergentes
                        if (showDatePicker) {
                            val datePickerState = rememberDatePickerState()
                            DatePickerDialog(
                                onDismissRequest = { showDatePicker = false },
                                confirmButton = {
                                    TextButton(onClick = {
                                        datePickerState.selectedDateMillis?.let { millis ->
                                            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                                            sdf.timeZone = java.util.TimeZone.getTimeZone("UTC")
                                            date = sdf.format(java.util.Date(millis))
                                            dateTimeError = false
                                        }
                                        showDatePicker = false
                                    }) { Text("Aceptar") }
                                },
                                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
                            ) { DatePicker(state = datePickerState) }
                        }

                        if (showTimePicker) {
                            val timePickerState = rememberTimePickerState()
                            AlertDialog(
                                onDismissRequest = { showTimePicker = false },
                                confirmButton = {
                                    TextButton(onClick = {
                                        val h = timePickerState.hour.toString().padStart(2, '0')
                                        val m = timePickerState.minute.toString().padStart(2, '0')
                                        time = "$h:$m"
                                        dateTimeError = false
                                        showTimePicker = false
                                    }) { Text("Aceptar") }
                                },
                                dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") } },
                                text = { TimePicker(state = timePickerState) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // BOTÓN GUARDAR
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val pagoValidado = payment.toDoubleOrNull()
                            titleError = title.trim().isEmpty()
                            paymentError = pagoValidado == null || pagoValidado <= 0.0
                            descError = description.trim().isEmpty()

                            val dateRegex = "^\\d{4}-\\d{2}-\\d{2}$".toRegex()
                            val timeRegex = "^\\d{2}:\\d{2}(:\\d{2})?$".toRegex()

                            dateTimeError = !date.trim().matches(dateRegex) || !time.trim().matches(timeRegex)

                            if (!titleError && !paymentError && !descError && !dateTimeError) {
                                showConfirmDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = brand)
                    ) {
                        Text(
                            text = if (jobIdToEdit != null) "Actualizar trabajo" else "Publicar ahora",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (showConfirmDialog) {
                        val pagoValidado = payment.toDoubleOrNull() ?: 0.0
                        AlertDialog(
                            onDismissRequest = { showConfirmDialog = false },
                            title = { Text(if (jobIdToEdit != null) "Confirmar actualización" else "Confirmar publicación") },
                            text = { Text("¿Deseas ${if (jobIdToEdit != null) "guardar los cambios de" else "publicar"} este trabajo? Podrás editarlo después desde tus trabajos.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    showConfirmDialog = false
                                    viewModel.guardarChamba(
                                        jobId = jobIdToEdit,
                                        imageUri = imageUri,
                                        location = selectedLocation,
                                        title = title,
                                        category = selectedCategory,
                                        payment = pagoValidado,
                                        description = description,
                                        date = date,
                                        time = time,
                                        onSuccess = onJobSaved
                                    )
                                }) { Text("Confirmar") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showConfirmDialog = false }) { Text("Revisar") }
                            }
                        )
                    }
                }
            }
        }

        if (viewModel.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        viewModel.errorMessage?.let { errorMsg ->
            Snackbar(
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                action = { TextButton(onClick = { viewModel.resetState() }) { Text("OK", color = Color.White) } }
            ) { Text(errorMsg) }
        }
    }
}