package com.example.ready.ui.screens.taskdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.ready.R
import com.example.ready.data.model.Task
import com.example.ready.ui.components.PriorityBadge
import com.example.ready.ui.theme.*
import java.time.format.DateTimeFormatter
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    taskId: Long,
    navController: NavController,
    viewModel: TaskDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(taskId) {
        viewModel.loadTask(taskId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de la tarea") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    if (isEditing) {
                        IconButton(
                            onClick = { 
                                viewModel.updateTask()
                                isEditing = false 
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Guardar"
                            )
                        }
                    } else {
                        IconButton(
                            onClick = { isEditing = true },
                            enabled = !(uiState.task?.isCompleted ?: false)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar"
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        when (val state = uiState) {
            is TaskDetailUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is TaskDetailUiState.Success -> {
                state.task?.let { task ->
                    TaskDetailContent(
                        task = task,
                        isEditing = isEditing,
                        onTaskUpdate = { updatedTask ->
                            viewModel.updateTask(updatedTask)
                        },
                        onCompleteTask = {
                            viewModel.completeTask(task)
                        },
                        modifier = Modifier.padding(padding)
                    )
                } ?: run {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tarea no encontrada")
                    }
                }
            }
            is TaskDetailUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Error: ${state.message}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDetailContent(
    task: Task,
    isEditing: Boolean,
    onTaskUpdate: (Task) -> Unit,
    onCompleteTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var title by remember { mutableStateOf(task.title) }
    var description by remember { mutableStateOf(task.description ?: "") }
    var area by remember { mutableStateOf(task.area ?: "") }
    var assignedTo by remember { mutableStateOf(task.assignedTo ?: "") }
    var scheduledDate by remember { mutableStateOf(task.dueDate) }
    var priority by remember { mutableStateOf(task.priority) }

    LaunchedEffect(task) {
        title = task.title
        description = task.description ?: ""
        area = task.area ?: ""
        assignedTo = task.assignedTo ?: ""
        scheduledDate = task.dueDate
        priority = task.priority
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Priority Badge
        PriorityBadge(priority = priority)

        // Title
        Text(
            text = "Título",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (isEditing) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        }

        // Description
        Text(
            text = "Descripción",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (isEditing) {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 5
            )
        } else {
            Text(
                text = if (description.isNotBlank()) description else "Sin descripción",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // Details Section
        Text(
            text = "Detalles",
            style = MaterialTheme.typography.titleMedium
        )

        // Area
        DetailRow(
            label = "Área",
            value = area,
            isEditing = isEditing,
            onValueChange = { area = it }
        )

        // Assigned To
        DetailRow(
            label = "Asignado a",
            value = assignedTo,
            isEditing = isEditing,
            onValueChange = { assignedTo = it }
        )

        // Scheduled Date
        Text(
            text = "Fecha Programada",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (isEditing) {
            // TODO: Add date picker
            OutlinedTextField(
                value = scheduledDate?.format(DateTimeFormatter.ofPattern("d MMMM yyyy, hh:mm a", Locale("es"))) ?: "",
                onValueChange = { /* Handle date change */ },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { /* Show date picker */ }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Seleccionar fecha"
                        )
                    }
                }
            )
        } else {
            Text(
                text = scheduledDate?.format(
                    DateTimeFormatter.ofPattern("d MMMM yyyy, hh:mm a", Locale("es"))
                ) ?: "Sin fecha programada",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // Complete Button
        if (!task.isCompleted) {
            Button(
                onClick = onCompleteTask,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Text("Marcar como completada")
            }
        }
    }

    // Save changes when exiting edit mode
    LaunchedEffect(isEditing) {
        if (!isEditing) {
            onTaskUpdate(
                task.copy(
                    title = title,
                    description = description.ifEmpty { null },
                    area = area.ifEmpty { null },
                    assignedTo = assignedTo.ifEmpty { null },
                    dueDate = scheduledDate,
                    priority = priority,
                    updatedAt = java.time.LocalDateTime.now()
                )
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    isEditing: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        if (isEditing) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        } else {
            Text(
                text = if (value.isNotBlank()) value else "No especificado",
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskDetailScreenPreview() {
    READYTheme {
        val sampleTask = Task(
            id = 1,
            title = "Revisar y actualizar hoja de vida",
            description = "Actualizar la información de experiencia laboral y educación. Añadir los últimos proyectos realizados.",
            area = "Barton",
            assignedTo = "Jose Mejia",
            dueDate = java.time.LocalDateTime.now().plusDays(7),
            priority = TaskPriority.HIGH,
            isCompleted = false
        )
        
        TaskDetailContent(
            task = sampleTask,
            isEditing = false,
            onTaskUpdate = {},
            onCompleteTask = {}
        )
    }
}
