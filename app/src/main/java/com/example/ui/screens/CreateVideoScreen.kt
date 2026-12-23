package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.ChamakViewModel
import com.example.ui.components.CoinPill
import com.example.ui.components.ReelCoverArt
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SaffronCoral
import com.example.ui.theme.WarmWhite
import java.io.File

@Composable
fun CreateVideoScreen(
    viewModel: ChamakViewModel,
    isPublishing: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("#chamak #creator #trending") }
    var selectedCategory by remember { mutableStateOf("Dance") }
    var selectedMusic by remember { mutableStateOf("Roshni Beats • Original") }
    var durationSec by remember { mutableFloatStateOf(18f) }
    var selectedCoverPreset by remember { mutableStateOf("dance") }
    var pickedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var pendingRecordUri by remember { mutableStateOf<Uri?>(null) }

    val categories = listOf("Dance", "Comedy", "Music", "Food", "Vlog", "Tips")
    val musicTracks = listOf(
        "Roshni Beats • Original",
        "Hawa Sunset • Acoustic",
        "Monsoon Lo-Fi • Chill",
        "Desi Bounce • Trap"
    )
    val coverPresets = listOf(
        "dance" to "Rooftop",
        "streetfood" to "Chai Dusk",
        "music" to "Sunset Jam"
    )

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success && pendingRecordUri != null) {
            pickedVideoUri = pendingRecordUri
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedVideoUri = uri
        }
    }

    val pickCoverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedCoverUri = uri
        }
    }

    fun launchCameraRecorder() {
        runCatching {
            val videoDir = File(context.cacheDir, "videos").apply { mkdirs() }
            val file = File(videoDir, "rec_${System.currentTimeMillis()}.mp4")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            pendingRecordUri = uri
            captureVideoLauncher.launch(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Creator Studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Record or upload a short reel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                CoinPill(label = "+50 coins")
            }

            // Capture / Pick action cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { launchCameraRecorder() }
                        .testTag("record_video_button"),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = "Record video",
                            tint = SaffronCoral,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Record Video",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmWhite
                        )
                        Text(
                            text = "Open camera",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            pickVideoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        }
                        .testTag("pick_video_button"),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoLibrary,
                            contentDescription = "Pick video from gallery",
                            tint = MarigoldGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Pick Video",
                            style = MaterialTheme.typography.titleSmall,
                            color = WarmWhite
                        )
                        Text(
                            text = "From gallery",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live Video or Cover Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                if (pickedVideoUri != null) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(pickedVideoUri)
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(50),
                        color = MintEmerald.copy(alpha = 0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = ObsidianBg,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Video Ready",
                                style = MaterialTheme.typography.labelSmall,
                                color = ObsidianBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else if (pickedCoverUri != null) {
                    AsyncImage(
                        model = pickedCoverUri,
                        contentDescription = "Selected cover image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    ReelCoverArt(
                        coverImageUri = null,
                        coverPresetName = selectedCoverPreset,
                        contentDescription = "Cover preview",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.5f to androidx.compose.ui.graphics.Color.Transparent,
                                1.0f to androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.7f)
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pickedVideoUri != null) "Real clip attached" else "Preview cover • Optional clip",
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmWhite
                    )
                    OutlinedButton(
                        onClick = {
                            pickCoverLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = WarmWhite
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cover", color = WarmWhite, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Cover preset selector
            if (pickedVideoUri == null && pickedCoverUri == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    coverPresets.forEach { (key, title) ->
                        val selected = selectedCoverPreset == key
                        val resId = when (key) {
                            "streetfood" -> R.drawable.img_reel_streetfood
                            "music" -> R.drawable.img_reel_music
                            else -> R.drawable.img_reel_dance
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) SaffronCoral else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedCoverPreset = key }
                        ) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.4f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Caption
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("Write a catchy caption") },
                placeholder = { Text("What's happening in your video?") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_caption_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronCoral,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            // Hashtags
            OutlinedTextField(
                value = hashtags,
                onValueChange = { hashtags = it },
                label = { Text("Hashtags") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("create_hashtags_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SaffronCoral,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            // Category chips
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronCoral,
                            selectedLabelColor = WarmWhite
                        )
                    )
                }
            }

            // Music selector
            Text(
                text = "Soundtrack",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(musicTracks) { track ->
                    FilterChip(
                        selected = selectedMusic == track,
                        onClick = { selectedMusic = track },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(track) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MarigoldGold
                        )
                    )
                }
            }

            // Duration slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Reel Length",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${durationSec.toInt()} sec",
                    style = MaterialTheme.typography.labelLarge,
                    color = SaffronCoral
                )
            }
            Slider(
                value = durationSec,
                onValueChange = { durationSec = it },
                valueRange = 10f..60f,
                colors = SliderDefaults.colors(
                    thumbColor = SaffronCoral,
                    activeTrackColor = SaffronCoral
                )
            )

            // Publish Button
            Button(
                onClick = {
                    viewModel.publishReel(
                        caption = caption,
                        hashtags = hashtags,
                        musicTrack = selectedMusic,
                        category = selectedCategory,
                        durationSec = durationSec.toInt(),
                        sourceVideoUri = pickedVideoUri,
                        sourceCoverUri = pickedCoverUri,
                        coverPresetName = selectedCoverPreset
                    ) {
                        caption = ""
                        pickedVideoUri = null
                        pickedCoverUri = null
                    }
                },
                enabled = !isPublishing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_video_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronCoral)
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(
                        color = WarmWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(Icons.Filled.Publish, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Publish Video",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = MarigoldGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = " +50",
                        style = MaterialTheme.typography.labelLarge,
                        color = MarigoldGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
