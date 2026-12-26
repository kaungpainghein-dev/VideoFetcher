package com.videofetcher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.videofetcher.manager.DownloadManager.DownloadState
import com.videofetcher.util.DownloadType
import com.videofetcher.manager.DownloadManager.EngineState
import com.videofetcher.R
import com.videofetcher.VideoFetcherApp
import com.videofetcher.feature.home.viewmodel.HomeViewModel.VideoInfoState
import com.videofetcher.components.VideoThumbnailBox
import com.videofetcher.feature.files.ui.ErrorCard
import com.videofetcher.feature.home.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeContent(
    url: String,
    onUrlChange: (String) -> Unit,
    isResolutionSelectionEnabled: Boolean,
    selectedFormat: String,
    onFormatChange: (String) -> Unit,
    selectedLightningFormat: String,
    onLightningFormatChange: (String) -> Unit,
    engineState: EngineState,
    videoInfoState: VideoInfoState,
    activeDownloads: Map<String, DownloadState>,
    isReady: Boolean,
    viewModel: HomeViewModel,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context,
    hasStoragePermission: Boolean,
    onRequestPermission: () -> Unit
) {
    LaunchedEffect(videoInfoState) {
        if (videoInfoState is VideoInfoState.Success && selectedFormat !in videoInfoState.formats) {
            onFormatChange(videoInfoState.formats.firstOrNull() ?: "Best Quality")
        }
    }

    val fetchingTexts = listOf("Analyzing link...", "Getting resolution options...", "Finalizing options...")
    var fetchingTextIndex by remember { mutableStateOf(0) }

    LaunchedEffect(videoInfoState) {
        if (videoInfoState is VideoInfoState.Fetching) {
            fetchingTextIndex = 0
            while (true) {
                delay(2500)
                if (fetchingTextIndex < fetchingTexts.size - 1) fetchingTextIndex++
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "VIDEO FETCHER",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        val inputContainerColor = if (isReady) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
        
        OutlinedTextField(
            value = url,
            onValueChange = onUrlChange,
            placeholder = { Text("Paste video link here...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            trailingIcon = {
                if (url.isEmpty()) {
                    IconButton(
                        onClick = {
                            val clipText = clipboardManager.getText()?.text
                            if (!clipText.isNullOrBlank()) onUrlChange(clipText)
                        },
                        enabled = isReady
                    ) {
                        Icon(
                            painterResource(id = R.drawable.hi_paste),
                            contentDescription = "Paste URL",
                            modifier = Modifier.size(20.dp),
                            tint = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                } else {
                    IconButton(
                        onClick = { onUrlChange("") },
                        enabled = isReady
                    ) {
                        Icon(
                            painterResource(id = R.drawable.hi_cancel),
                            contentDescription = "Clear URL",
                            modifier = Modifier.size(20.dp),
                            tint = if (isReady) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                    }
                }
            },
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = isReady,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = inputContainerColor, 
                unfocusedContainerColor = inputContainerColor, 
                disabledContainerColor = inputContainerColor,
                focusedBorderColor = MaterialTheme.colorScheme.primary, 
                unfocusedBorderColor = MaterialTheme.colorScheme.outline, 
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(visible = isResolutionSelectionEnabled && (videoInfoState is VideoInfoState.Success || videoInfoState is VideoInfoState.Error)) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                when (val state = videoInfoState) {
                    is VideoInfoState.Error -> {
                        Text(text = state.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                    is VideoInfoState.Success -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VideoThumbnailBox(
                                        imageData = state.thumbnailUrl,
                                        isAudio = false,
                                        size = 60.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = state.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = state.duration,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                                    var downloadType by remember(videoInfoState) {
                                        mutableStateOf(
                                            if (selectedFormat.contains("Audio", ignoreCase = true)) DownloadType.AUDIO else DownloadType.VIDEO
                                        )
                                    }

                                    val videoFormats = state.formats.filter { !it.contains("Audio", ignoreCase = true) }
                                    val audioFormats = state.formats.filter { it.contains("Audio", ignoreCase = true) }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            onClick = {
                                                downloadType = DownloadType.VIDEO
                                                val firstVideo = videoFormats.firstOrNull() ?: "Best Quality"
                                                onFormatChange(firstVideo)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (downloadType == DownloadType.VIDEO) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            border = if (downloadType == DownloadType.VIDEO) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.hi_video),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (downloadType == DownloadType.VIDEO) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Video",
                                                    color = if (downloadType == DownloadType.VIDEO) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }

                                        Surface(
                                            onClick = {
                                                downloadType = DownloadType.AUDIO
                                                val firstAudio = audioFormats.firstOrNull() ?: "Audio (MP3) - High Quality"
                                                onFormatChange(firstAudio)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (downloadType == DownloadType.AUDIO) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            border = if (downloadType == DownloadType.AUDIO) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.hi_music),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (downloadType == DownloadType.AUDIO) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Audio Only",
                                                    color = if (downloadType == DownloadType.AUDIO) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                    style = MaterialTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    val visibleFormats = if (downloadType == DownloadType.VIDEO) videoFormats else audioFormats

                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(visibleFormats) { format ->
                                            val isSelected = selectedFormat == format
                                            Surface(
                                                onClick = { onFormatChange(format) },
                                                shape = CircleShape,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                                modifier = Modifier.defaultMinSize(minWidth = 64.dp)
                                            ) {
                                                Text(
                                                    text = format,
                                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {}
                }
            }
        }

        AnimatedVisibility(visible = !isResolutionSelectionEnabled) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(
                    text = "Download Format",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isVideoSelected = selectedLightningFormat == "Best Quality"
                    
                    Surface(
                        onClick = { onLightningFormatChange("Best Quality") },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isVideoSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        border = if (isVideoSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.hi_video),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isVideoSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Video (Best)",
                                color = if (isVideoSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }

                    Surface(
                        onClick = { onLightningFormatChange("Audio (MP3) - High Quality") },
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isVideoSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        border = if (!isVideoSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.hi_music),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (!isVideoSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Audio (MP3)",
                                color = if (!isVideoSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        val isFetching = videoInfoState is VideoInfoState.Fetching
        val needsAnalysis = isResolutionSelectionEnabled && (videoInfoState is VideoInfoState.Idle || videoInfoState is VideoInfoState.Error)

        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val pulseAlpha by infiniteTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (isResolutionSelectionEnabled && needsAnalysis) {
                    viewModel.analyzeUrl(url, context.applicationContext)
                } else {
                    if (hasStoragePermission) {
                        val qualityToDownload = if (isResolutionSelectionEnabled) selectedFormat else selectedLightningFormat
                        viewModel.startDownload(url, qualityToDownload, context.applicationContext)
                        onUrlChange("") 
                    } else {
                        onRequestPermission()
                        android.widget.Toast.makeText(context, "Storage permission required to download", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary, 
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.outline,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            shape = CircleShape,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
            enabled = url.isNotBlank() && isReady && (!isResolutionSelectionEnabled || !isFetching)
        ) {
            if (isResolutionSelectionEnabled && isFetching) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(fetchingTexts[fetchingTextIndex], style = MaterialTheme.typography.titleSmall, modifier = Modifier.alpha(pulseAlpha))
            } else if (isResolutionSelectionEnabled && needsAnalysis) {
                Text("Next", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(painterResource(id = R.drawable.hi_arrow_right), contentDescription = null, modifier = Modifier.size(18.dp))
            } else {
                Icon(painterResource(id = R.drawable.hi_download), contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download", style = MaterialTheme.typography.titleSmall)
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Active Queue",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
            if (engineState is EngineState.Initializing) {
                item { Spacer(modifier = Modifier.height(16.dp)); InitializingCard(); Spacer(modifier = Modifier.height(16.dp)) }
            } else if (engineState is EngineState.Error) {
                item { Spacer(modifier = Modifier.height(16.dp)); ErrorCard(engineState.message); Spacer(modifier = Modifier.height(16.dp)) }
            }

            if (isReady && activeDownloads.isEmpty() && engineState !is EngineState.Initializing && engineState !is EngineState.Error) {
                item {
                    Text(
                        text = "No downloads yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    )
                }
            }

            items(activeDownloads.entries.toList()) { (downloadUrl, downloadState) ->
                ActiveDownloadCard(
                    downloadState = downloadState,
                    url = downloadUrl,
                    viewModel = viewModel,
                    context = context
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun ActiveDownloadCard(downloadState: DownloadState, url: String, viewModel: HomeViewModel, context: android.content.Context) {
    val downloadThumbnails by (androidx.compose.ui.platform.LocalContext.current.applicationContext as VideoFetcherApp).container.downloadManager.downloadThumbnails.collectAsState()
    val thumbnailUrl = downloadThumbnails[url]

    val isFinished = downloadState is DownloadState.Success || downloadState is DownloadState.Error || downloadState is DownloadState.Cancelled
    val isDownloading = downloadState is DownloadState.Downloading

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        VideoThumbnailBox(
            imageData = thumbnailUrl,
            isAudio = false,
            size = 80.dp
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            val (titleText, titleColor) = when (downloadState) {
                is DownloadState.Queued -> "Queued" to MaterialTheme.colorScheme.onSurface
                is DownloadState.Downloading -> "Downloading..." to MaterialTheme.colorScheme.primary
                is DownloadState.Success -> "Completed" to MaterialTheme.colorScheme.onSurface
                is DownloadState.Error -> "Failed" to MaterialTheme.colorScheme.error
                is DownloadState.Cancelled -> "Cancelled" to MaterialTheme.colorScheme.onSurfaceVariant
            }

            Text(
                text = titleText,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = url,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isDownloading) {
                val state = downloadState as DownloadState.Downloading
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.status,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (downloadState is DownloadState.Error) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = downloadState.message,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.hi_info),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tip: Try toggling VPN ON/OFF or Wi-Fi/Data if download fails.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (isFinished) {
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = { viewModel.resetState(url) }) {
                Icon(
                    painter = painterResource(id = R.drawable.hi_cancel),
                    contentDescription = "Dismiss",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Spacer(modifier = Modifier.width(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isDownloading) {
                    IconButton(onClick = { viewModel.pauseDownload(context.applicationContext, url) }) {
                        Icon(
                            painter = painterResource(id = R.drawable.hi_pause),
                            contentDescription = "Pause",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                IconButton(onClick = { viewModel.cancelDownload(context.applicationContext, url) }) {
                    Icon(
                        painter = painterResource(id = R.drawable.hi_cancel),
                        contentDescription = "Cancel",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun InitializingCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).alpha(alpha),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.hi_package),
                contentDescription = "Extracting",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Preparing engine...", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
