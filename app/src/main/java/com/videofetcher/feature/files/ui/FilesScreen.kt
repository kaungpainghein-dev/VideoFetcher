package com.videofetcher.feature.files.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.provider.DocumentsContract
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.style.TextAlign
import com.videofetcher.R

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.videofetcher.manager.PausedDownload
import com.videofetcher.feature.files.viewmodel.FilesListState
import com.videofetcher.feature.files.viewmodel.DownloadedFileDetails
import com.videofetcher.feature.files.viewmodel.FilesViewModel
import com.videofetcher.components.VideoThumbnailBox

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun FilesScreen(
    pausedDownloads: List<PausedDownload>,
    filesListState: FilesListState,
    viewModel: FilesViewModel,
    context: android.content.Context,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit
) {
    var fileToConfirmDelete by remember { mutableStateOf<DownloadedFileDetails?>(null) }

    var fileAwaitingPermission by remember { mutableStateOf<DownloadedFileDetails?>(null) }
    var showFolderInstructionDialog by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf("VIDEO") }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                val treeDocumentId = DocumentsContract.getTreeDocumentId(uri)
                // Verify they selected our specific folder
                if (treeDocumentId.endsWith("VideoFetcher", ignoreCase = true)) {
                    (context.applicationContext as com.videofetcher.VideoFetcherApp).container.permissionManager.saveFolderPermission(uri)
                    
                    // Permission saved! Automatically retry the deletion silently
                    fileAwaitingPermission?.let { fileToDelete ->
                        val isAudio = fileToDelete.path.contains("(MP3", ignoreCase = true) || fileToDelete.path.contains("(M4A", ignoreCase = true) || fileToDelete.path.endsWith(".mp3", ignoreCase = true) || fileToDelete.path.endsWith(".m4a", ignoreCase = true)
                        val typeLabel = if (isAudio) "Audio" else "Video"
                        viewModel.deleteVideo(
                            context = context.applicationContext,
                            fileDetails = fileToDelete,
                            onSuccess = {
                                Toast.makeText(context, "$typeLabel deleted", Toast.LENGTH_SHORT).show()
                                viewModel.fetchDownloadedFiles()
                            },
                            onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() },
                            onPermissionRequired = { Toast.makeText(context, "Permission error", Toast.LENGTH_SHORT).show() }
                        )
                    }
                } else {
                    Toast.makeText(context, "Incorrect folder. Please choose 'VideoFetcher'.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error verifying folder", Toast.LENGTH_SHORT).show()
            }
        }
        fileAwaitingPermission = null
    }

    if (showFolderInstructionDialog) {
        AlertDialog(
            onDismissRequest = {
                showFolderInstructionDialog = false
                fileAwaitingPermission = null
            },
            title = { Text("Grant Folder Access", fontWeight = FontWeight.Bold) },
            text = { Text("To delete files downloaded from a previous installation, we need access to the VideoFetcher folder.\n\nPlease tap 'Continue', select the 'VideoFetcher' folder, and tap 'Use this folder'.") },
            confirmButton = {
                TextButton(onClick = {
                    showFolderInstructionDialog = false
                    folderPickerLauncher.launch(null)
                }) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showFolderInstructionDialog = false
                    fileAwaitingPermission = null
                }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    if (fileToConfirmDelete != null) {
        val isAudio = fileToConfirmDelete?.path?.let {
            it.contains("(MP3", ignoreCase = true) || it.contains("(M4A", ignoreCase = true) || it.endsWith(".mp3", ignoreCase = true) || it.endsWith(".m4a", ignoreCase = true)
        } == true
        val typeLabel = if (isAudio) "Audio" else "Video"

        AlertDialog(
            onDismissRequest = { fileToConfirmDelete = null },
            title = { Text("Delete $typeLabel", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${fileToConfirmDelete?.title}'?\nThis action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val fileToDelete = fileToConfirmDelete!!
                        fileToConfirmDelete = null
                        viewModel.deleteVideo(
                            context = context.applicationContext,
                            fileDetails = fileToDelete,
                            onSuccess = {
                                Toast.makeText(context, "$typeLabel deleted", Toast.LENGTH_SHORT).show()
                                viewModel.fetchDownloadedFiles()
                            },
                            onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() },
                            onPermissionRequired = {
                                fileAwaitingPermission = fileToDelete
                                showFolderInstructionDialog = true
                            }
                        )
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToConfirmDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        )
    }

    val videoFiles by viewModel.videoFiles.collectAsState()
    val audioFiles by viewModel.audioFiles.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Text("My Files", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
        Spacer(modifier = Modifier.height(20.dp))
        
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
            if (!hasStoragePermission) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(painterResource(id = R.drawable.hi_alert), contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Storage Permission Missing", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("We need access to your storage to display and manage your downloaded videos.", textAlign = TextAlign.Center, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onRequestPermission,
                                shape = CircleShape,
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError)
                            ) {
                                Text("Grant Permission", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (pausedDownloads.isNotEmpty()) {
                item {
                    Text("Paused Videos", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 8.dp))
                }
                items(items = pausedDownloads, key = { it.url }, contentType = { "paused_card" }) { paused ->
                    PausedVideoCard(
                        paused = paused,
                        onResume = { viewModel.resumeDownload(context.applicationContext, paused.url, paused.quality) },
                        onCancel = { viewModel.cancelPausedDownload(paused.url) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            when (val filesList = filesListState) {
                is FilesListState.Success -> {
                    if (filesList.files.isEmpty() && pausedDownloads.isEmpty()) {
                        item { Text("No downloads yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        // Video Downloads Header
                        stickyHeader {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .clickable { expandedSection = if (expandedSection == "VIDEO") "NONE" else "VIDEO" }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Video Downloads", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Icon(
                                    painter = painterResource(id = if (expandedSection == "VIDEO") R.drawable.hi_arrow_up else R.drawable.hi_arrow_down),
                                    contentDescription = "Expand/Collapse",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (expandedSection == "VIDEO") {
                            if (videoFiles.isEmpty()) {
                                item {
                                    Text("No video downloads yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 16.dp))
                                }
                            } else {
                                items(items = videoFiles, key = { it.path }, contentType = { "downloaded_video" }) { file ->
                                    DownloadedVideoCard(
                                        file = file,
                                        viewModel = viewModel,
                                        context = context,
                                        onDelete = { fileToDelete -> fileToConfirmDelete = fileToDelete }
                                    )
                                }
                            }
                        }

                        // Audio Downloads Header
                        stickyHeader {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.background)
                                    .clickable { expandedSection = if (expandedSection == "AUDIO") "NONE" else "AUDIO" }
                                    .padding(vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Audio Downloads", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Icon(
                                    painter = painterResource(id = if (expandedSection == "AUDIO") R.drawable.hi_arrow_up else R.drawable.hi_arrow_down),
                                    contentDescription = "Expand/Collapse",
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (expandedSection == "AUDIO") {
                            if (audioFiles.isEmpty()) {
                                item {
                                    Text("No audio downloads yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 16.dp))
                                }
                            } else {
                                items(items = audioFiles, key = { it.path }, contentType = { "downloaded_audio" }) { file ->
                                    DownloadedVideoCard(
                                        file = file,
                                        viewModel = viewModel,
                                        context = context,
                                        onDelete = { fileToDelete -> fileToConfirmDelete = fileToDelete }
                                    )
                                }
                            }
                        }
                    }
                }
                is FilesListState.Error -> { item { Spacer(modifier = Modifier.height(12.dp)); ErrorCard(filesList.message) } }
                is FilesListState.Fetching -> { item { CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 2.dp, modifier = Modifier.padding(vertical = 16.dp)) } }
                else -> {}
            }
        }
    }
}

@Composable
fun DownloadedVideoCard(
    file: DownloadedFileDetails,
    viewModel: FilesViewModel,
    context: android.content.Context,
    onDelete: (DownloadedFileDetails) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isAudio = file.isAudio
    val onCardClick = remember(file, context) { { viewModel.playVideo(context, file) } }

    Row(
        modifier = Modifier
            .clickable(onClick = onCardClick)
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VideoThumbnailBox(
            imageData = file.thumbnailUriStr.ifEmpty { null },
            isAudio = isAudio,
            size = 80.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = file.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = file.signature,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "${file.duration}  ·  ${file.size}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall
            )
        }

        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    painter = painterResource(id = R.drawable.hi_more_vertical),
                    contentDescription = "More options",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(id = R.drawable.hi_share), contentDescription = "Share", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Share", style = MaterialTheme.typography.bodyMedium)
                        }
                    },
                    onClick = { viewModel.shareVideo(context, file); menuExpanded = false }
                )
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(painterResource(id = R.drawable.hi_delete), contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Delete", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                        }
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete(file)
                    }
                )
            }
        }
    }
}

@Composable
fun PausedVideoCard(paused: PausedDownload, onResume: () -> Unit, onCancel: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VideoThumbnailBox(
            imageData = paused.thumbnailUrl.ifBlank { null },
            isAudio = paused.quality.contains("MP3", ignoreCase = true) || paused.quality.contains("M4A", ignoreCase = true),
            size = 80.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Paused (${paused.quality})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = paused.url, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (paused.progress / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${String.format("%.1f", paused.progress)}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onResume) {
                Icon(painterResource(id = R.drawable.hi_play), contentDescription = "Resume", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onCancel) {
                Icon(painterResource(id = R.drawable.hi_cancel), contentDescription = "Cancel", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ErrorCard(message: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.hi_alert),
                contentDescription = "Error",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}




