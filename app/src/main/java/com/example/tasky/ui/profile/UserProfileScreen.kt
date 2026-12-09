package com.example.tasky.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkHistory
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.tasky.ui.theme.TaskyColors
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.tasky.domain.model.Job
import com.example.tasky.domain.model.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    state: UserProfileState,
    myJobs: List<Job>,
    isLoadingJobs: Boolean,
    isEditing: Boolean,
    isSaving: Boolean,
    isUploadingImage: Boolean,
    onNavigateBack: () -> Unit,
    onEditProfile: () -> Unit,
    onJobClick: (String) -> Unit,
    onViewAllJobsClick: () -> Unit, // <-- AGREGADO AQUÍ
    onUpdateField: (String, Any?) -> Unit,
    onSaveProfile: () -> Unit,
    onCancelEdit: () -> Unit,
    onUploadImage: (Uri) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar Perfil" else "Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = onEditProfile) {
                            Icon(Icons.Default.Edit, contentDescription = "Editar perfil")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TaskyColors.Brand,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TaskyColors.Brand)
            }
        } else if (state.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.error ?: "Error desconocido",
                        color = TaskyColors.Error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { /* Recargar */ }) {
                        Text("Reintentar")
                    }
                }
            }
        } else {
            ProfileContent(
                user = state.user,
                myJobs = myJobs,
                isLoadingJobs = isLoadingJobs,
                isEditing = isEditing,
                isSaving = isSaving,
                isUploadingImage = isUploadingImage,
                onJobClick = onJobClick,
                onViewAllJobsClick = onViewAllJobsClick, // <-- PASADO AQUÍ
                onUpdateField = onUpdateField,
                onSaveProfile = onSaveProfile,
                onCancelEdit = onCancelEdit,
                onUploadImage = onUploadImage,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
private fun ProfileContent(
    user: User?,
    myJobs: List<Job>,
    isLoadingJobs: Boolean,
    isEditing: Boolean,
    isSaving: Boolean,
    isUploadingImage: Boolean,
    onJobClick: (String) -> Unit,
    onViewAllJobsClick: () -> Unit, // <-- AGREGADO AQUÍ
    onUpdateField: (String, Any?) -> Unit,
    onSaveProfile: () -> Unit,
    onCancelEdit: () -> Unit,
    onUploadImage: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(TaskyColors.Background)
    ) {
        // Header con foto y nombre
        ProfileHeader(
            user = user,
            isEditing = isEditing,
            isUploadingImage = isUploadingImage,
            onUpdateField = onUpdateField,
            onUploadImage = onUploadImage
        )

        // Rating
        RatingSection(rating = user?.rating ?: 5.0)

        // Información del perfil
        if (isEditing) {
            // Formulario editable
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 2.dp,
                    color = Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        EditableProfileInfoRow(
                            icon = Icons.Default.Email,
                            label = "Correo electrónico",
                            value = user?.email,
                            isEditing = false,
                            onValueChange = {}
                        )

                        HorizontalDivider(color = TaskyColors.Border)

                        EditableProfileInfoRow(
                            icon = Icons.Default.Person,
                            label = "Nombre",
                            value = user?.name,
                            isEditing = isEditing,
                            onValueChange = { newName ->
                                onUpdateField("name", newName)
                            }
                        )

                        HorizontalDivider(color = TaskyColors.Border)

                        EditableProfileInfoRow(
                            icon = Icons.Default.LocationOn,
                            label = "Ubicación",
                            value = user?.location,
                            isEditing = isEditing,
                            onValueChange = { newLocation ->
                                onUpdateField("location", newLocation)
                            }
                        )

                        HorizontalDivider(color = TaskyColors.Border)

                        EditableProfileInfoRow(
                            icon = Icons.Default.WorkHistory,
                            label = "Experiencia",
                            value = user?.experience,
                            isEditing = isEditing,
                            onValueChange = { newExperience ->
                                onUpdateField("experience", newExperience)
                            }
                        )

                        HorizontalDivider(color = TaskyColors.Border)

                        EditableSkillsSection(
                            skills = user?.skills,
                            isEditing = isEditing,
                            onSkillsChange = { newSkills ->
                                onUpdateField("skills", newSkills)
                            }
                        )

                        HorizontalDivider(color = TaskyColors.Border)

                        EditableProfileInfoRow(
                            icon = Icons.Default.Info,
                            label = "Biografía",
                            value = user?.bio,
                            isEditing = isEditing,
                            onValueChange = { newBio ->
                                onUpdateField("bio", newBio)
                            },
                            multiLine = true
                        )
                    }
                }

                // Botones de acción
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelEdit,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = onSaveProfile,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TaskyColors.Brand),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Text("Guardar")
                        }
                    }
                }
            }
        } else {
            // Modo vista normal
            ProfileInfoSection(user = user)
        }

        // Trabajos publicados
        PublishedJobsSection(
            jobs = myJobs,
            isLoading = isLoadingJobs,
            onJobClick = onJobClick,
            onViewAllJobsClick = onViewAllJobsClick // <-- PASADO AQUÍ
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ProfileHeader(
    user: User?,
    isEditing: Boolean,
    isUploadingImage: Boolean,
    onUpdateField: (String, Any?) -> Unit,
    onUploadImage: (Uri) -> Unit
) {
    val context = LocalContext.current

    // Lanzador para seleccionar imagen de la galería
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            onUploadImage(it)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        TaskyColors.Brand,
                        TaskyColors.Brand
                    )
                )
            )
            .padding(top = 32.dp, bottom = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Foto de perfil (ahora con AsyncImage)
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clickable(enabled = isEditing) {
                        if (isEditing) {
                            imagePickerLauncher.launch("image/*")
                        }
                    }
                    .semantics {
                        if (isEditing) {
                            role = Role.Button
                            contentDescription = "Cambiar foto de perfil"
                        }
                    }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    if (isUploadingImage) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = TaskyColors.Brand)
                        }
                    } else if (user?.profileImage != null && user.profileImage.isNotBlank()) {
                        AsyncImage(
                            model = user.profileImage,
                            contentDescription = if (isEditing) null else "Foto de perfil",
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop,
                            error = painterResource(id = android.R.drawable.ic_menu_report_image)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = if (isEditing) null else "Foto de perfil",
                                modifier = Modifier.size(60.dp),
                                tint = TaskyColors.Brand
                            )
                        }
                    }
                }

                // Indicador de edición
                if (isEditing) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .clip(CircleShape),
                        color = TaskyColors.Brand,
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Cambiar foto",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nombre de usuario (editable)
            if (isEditing) {
                OutlinedTextField(
                    value = user?.name ?: "",
                    onValueChange = { newName ->
                        onUpdateField("name", newName)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    placeholder = { Text("Tu nombre") },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.5f),
                        cursorColor = Color.White
                    ),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    singleLine = true
                )
            } else {
                Text(
                    text = user?.name ?: "Usuario",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Rol
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f)
            ) {
                Text(
                    text = when (user?.role) {
                        "WORKER" -> "Trabajador"
                        "CLIENT" -> "Cliente"
                        else -> user?.role ?: "Sin rol"
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun RatingSection(rating: Double) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clearAndSetSemantics {
                    contentDescription = "Calificación: ${"%.1f".format(java.util.Locale.US, rating)} de 5 estrellas"
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 5 estrellas siempre completas por defecto
            repeat(5) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = TaskyColors.Warning,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = String.format(java.util.Locale.US, "%.1f", rating),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TaskyColors.TextPrimary
            )
        }
    }
}

@Composable
private fun ProfileInfoSection(user: User?) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Correo electrónico
            ProfileInfoRow(
                icon = Icons.Default.Email,
                label = "Correo electrónico",
                value = user?.email ?: "No especificado"
            )

            HorizontalDivider(color = TaskyColors.Border)

            // Ubicación
            ProfileInfoRow(
                icon = Icons.Default.LocationOn,
                label = "Ubicación",
                value = user?.location ?: "No especificado"
            )

            HorizontalDivider(color = TaskyColors.Border)

            // Experiencia
            ProfileInfoRow(
                icon = Icons.Default.WorkHistory,
                label = "Experiencia",
                value = user?.experience ?: "Sin especificar"
            )

            HorizontalDivider(color = TaskyColors.Border)

            // Habilidades
            SkillsSection(
                skills = user?.skills
            )

            HorizontalDivider(color = TaskyColors.Border)

            // Biografía
            BioSection(
                bio = user?.bio
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = TaskyColors.Brand,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = TaskyColors.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                color = TaskyColors.TextPrimary,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

@Composable
private fun EditableProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String?,
    isEditing: Boolean,
    onValueChange: (String) -> Unit,
    multiLine: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = TaskyColors.Brand,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = TaskyColors.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))

            if (isEditing) {
                OutlinedTextField(
                    value = value ?: "",
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = !multiLine,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TaskyColors.Brand,
                        unfocusedBorderColor = TaskyColors.Border
                    )
                )
            } else {
                Text(
                    text = value?.takeIf { it.isNotBlank() } ?: "No especificado",
                    fontSize = 16.sp,
                    color = if (value.isNullOrBlank()) TaskyColors.TextSecondary else TaskyColors.TextPrimary,
                    fontStyle = if (value.isNullOrBlank()) FontStyle.Italic else FontStyle.Normal
                )
            }
        }
    }
}

@Composable
private fun SkillsSection(skills: List<String>?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.Build,
            contentDescription = "Habilidades",
            tint = TaskyColors.Brand,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = "Habilidades",
                fontSize = 12.sp,
                color = TaskyColors.TextSecondary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (skills.isNullOrEmpty()) {
                Text(
                    text = "Sin habilidades especificadas",
                    fontSize = 14.sp,
                    color = TaskyColors.TextSecondary,
                    fontStyle = FontStyle.Italic
                )
            } else {
                // Mostrar habilidades como lista vertical
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    skills.forEach { skill ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = TaskyColors.SurfaceVariant,
                            modifier = Modifier.wrapContentSize()
                        ) {
                            Text(
                                text = skill,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),
                                fontSize = 13.sp,
                                color = TaskyColors.BrandDark
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableSkillsSection(
    skills: List<String>?,
    isEditing: Boolean,
    onSkillsChange: (List<String>) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.Build,
            contentDescription = "Habilidades",
            tint = TaskyColors.Brand,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Habilidades",
                fontSize = 12.sp,
                color = TaskyColors.TextSecondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (isEditing) {
                var skillsText by remember { mutableStateOf(skills?.joinToString(", ") ?: "") }

                OutlinedTextField(
                    value = skillsText,
                    onValueChange = {
                        skillsText = it
                        onSkillsChange(
                            it.split(",")
                                .map { skill -> skill.trim() }
                                .filter { it.isNotEmpty() }
                        )
                    },
                    placeholder = { Text("Ej: Plomería, Electricidad, Carpintería", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TaskyColors.Brand,
                        unfocusedBorderColor = TaskyColors.Border
                    )
                )
                Text(
                    text = "Separa las habilidades con comas",
                    fontSize = 10.sp,
                    color = TaskyColors.TextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Mostrar vista previa de las habilidades actuales
                if (skills?.isNotEmpty() == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Vista previa:",
                        fontSize = 12.sp,
                        color = TaskyColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skills.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = TaskyColors.SurfaceVariant,
                                modifier = Modifier.wrapContentSize()
                            ) {
                                Text(
                                    text = skill,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 13.sp,
                                    color = TaskyColors.BrandDark
                                )
                            }
                        }
                    }
                }
            } else {
                if (skills.isNullOrEmpty()) {
                    Text(
                        text = "Sin habilidades especificadas",
                        fontSize = 14.sp,
                        color = TaskyColors.TextSecondary,
                        fontStyle = FontStyle.Italic
                    )
                } else {
                    // Mostrar habilidades como lista vertical
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        skills.forEach { skill ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = TaskyColors.SurfaceVariant,
                                modifier = Modifier.wrapContentSize()
                            ) {
                                Text(
                                    text = skill,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 13.sp,
                                    color = TaskyColors.BrandDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BioSection(bio: String?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.Info,
            contentDescription = "Biografía",
            tint = TaskyColors.Brand,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = "Biografía",
                fontSize = 12.sp,
                color = TaskyColors.TextSecondary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = bio ?: "Sin biografía",
                fontSize = 14.sp,
                color = if (bio == null) TaskyColors.TextSecondary else TaskyColors.TextPrimary,
                fontStyle = if (bio == null) FontStyle.Italic else FontStyle.Normal,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun PublishedJobsSection(
    jobs: List<Job>,
    isLoading: Boolean,
    onJobClick: (String) -> Unit,
    onViewAllJobsClick: () -> Unit // <-- AGREGADO AQUÍ
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 2.dp,
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Work, contentDescription = "Trabajos", tint = TaskyColors.Brand, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Trabajos Publicados", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TaskyColors.TextPrimary)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = TaskyColors.SurfaceVariant) {
                    // Muestra el número real de trabajos
                    Text(text = "${jobs.size}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TaskyColors.Brand)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lógica perrona para iterar la base de datos
            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TaskyColors.Brand)
                }
            } else if (jobs.isEmpty()) {
                Text("Aún no has publicado ni un trabajo.", color = TaskyColors.TextSecondary, modifier = Modifier.padding(vertical = 16.dp))
            } else {
                jobs.forEachIndexed { index, job ->
                    JobItem(
                        title = job.title,
                        category = job.category,
                        date = "Reciente",
                        status = job.status ?: "Activo",
                        payment = "$${job.payment}",
                        onClick = { onJobClick(job.id ?: "") }
                    )

                    if (index < jobs.size - 1) {
                        HorizontalDivider(
                            color = TaskyColors.Border,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onViewAllJobsClick, // <-- REEMPLAZADO AQUÍ PARA QUE HAGA LA ACCIÓN
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TaskyColors.Brand)
            ) {
                Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver todos los trabajos")
            }
        }
    }
}

@Composable
private fun JobItem(
    title: String,
    category: String,
    date: String,
    status: String,
    payment: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .semantics { role = Role.Button }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icono del trabajo
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = TaskyColors.SurfaceVariant
        ) {
            Box(
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    tint = TaskyColors.Brand,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Información del trabajo
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TaskyColors.TextPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = category,
                    fontSize = 12.sp,
                    color = TaskyColors.Brand
                )
                Text(
                    text = " • ",
                    fontSize = 12.sp,
                    color = TaskyColors.TextSecondary
                )
                Text(
                    text = date,
                    fontSize = 12.sp,
                    color = TaskyColors.TextSecondary
                )
            }
        }

        // Badge de estado y pago
        Column(
            horizontalAlignment = Alignment.End
        ) {
            // Badge de estado
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (status) {
                    "Activo" -> TaskyColors.SuccessContainer
                    "Completado" -> TaskyColors.InfoContainer
                    "En progreso" -> TaskyColors.WarningContainer
                    else -> TaskyColors.Background
                }
            ) {
                Text(
                    text = status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = when (status) {
                        "Activo" -> TaskyColors.Success
                        "Completado" -> TaskyColors.Info
                        "En progreso" -> TaskyColors.Warning
                        else -> TaskyColors.TextSecondary
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Pago
            Text(
                text = payment,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TaskyColors.Success
            )
        }
    }
}

@Composable
fun UserProfileRoute(
    viewModel: UserProfileViewModel,
    onNavigateBack: () -> Unit,
    onEditProfile: () -> Unit,
    onJobClick: (String) -> Unit,
    onViewAllJobsClick: () -> Unit // <-- AGREGADO AQUÍ TMB
) {
    val state = viewModel.state

    UserProfileScreen(
        state = state,
        myJobs = viewModel.myJobs,
        isLoadingJobs = viewModel.isLoadingJobs,
        isEditing = state.isEditing,
        isSaving = state.isSaving,
        isUploadingImage = viewModel.isUploadingImage,
        onNavigateBack = onNavigateBack,
        onEditProfile = onEditProfile,
        onJobClick = onJobClick,
        onViewAllJobsClick = onViewAllJobsClick, // <-- PASADO DESDE LA RUTA
        onUpdateField = { field, value ->
            viewModel.updateProfileField(field, value)
        },
        onSaveProfile = {
            viewModel.saveProfile()
        },
        onCancelEdit = {
            viewModel.toggleEditing()
            viewModel.loadUserProfile()
        },
        onUploadImage = { uri ->
            viewModel.uploadProfileImage(uri)
        }
    )
}