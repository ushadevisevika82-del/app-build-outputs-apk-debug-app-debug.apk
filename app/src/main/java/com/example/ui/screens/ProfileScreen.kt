package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChamakRepository
import com.example.data.UserProfile
import com.example.data.VideoReel
import com.example.ui.ChamakViewModel
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.ReelCoverArt
import com.example.ui.components.avatarGradients
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SaffronCoral
import com.example.ui.theme.WarmWhite

@Composable
fun ProfileScreen(
    viewModel: ChamakViewModel,
    profile: UserProfile?,
    myReels: List<VideoReel>,
    allReels: List<VideoReel>,
    onOpenCreate: () -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val savedReels = remember(allReels) { allReels.filter { it.isSaved } }
    val totalLikes = remember(myReels) { myReels.sumOf { it.likesCount } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            // Hero Banner + Avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_profile_banner),
                    contentDescription = "Profile banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.25f),
                                1.0f to ObsidianBg
                            )
                        )
                )

                // Top local mode badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(14.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "Local Profile",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmWhite.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Avatar overlapping bottom
                CreatorAvatar(
                    name = profile?.displayName ?: "Creator",
                    avatarUri = profile?.avatarUri,
                    presetIndex = profile?.avatarPresetIndex ?: 0,
                    size = 92.dp,
                    showRing = true,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp)
                )
            }

            // Profile Identity Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "New Creator" } ?: "New Creator",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmWhite
                        )
                        Text(
                            text = profile?.handle?.ifBlank { "@new_creator" } ?: "@new_creator",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SaffronCoral
                        )
                    }
                    OutlinedButton(
                        onClick = { showEditSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = profile?.category ?: "Creator",
                            style = MaterialTheme.typography.labelSmall,
                            color = MarigoldGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = profile?.city ?: "India",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!profile?.bio.isNullOrBlank()) {
                    Text(
                        text = profile!!.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmWhite.copy(alpha = 0.88f)
                    )
                }

                // Stats row
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCell(label = "Videos", value = myReels.size.toString())
                        StatCell(label = "Followers", value = formatCompactCount(profile?.followersCount ?: 0))
                        StatCell(label = "Likes", value = formatCompactCount(totalLikes))
                        StatCell(
                            label = "Earned",
                            value = "₹${ChamakRepository.formatRupees(profile?.lifetimeCoinsEarned ?: 0)}",
                            valueColor = MarigoldGold,
                            onClick = onOpenWallet
                        )
                    }
                }
            }

            // Tabs: My Videos / Saved
            SecondaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = ObsidianBg,
                contentColor = SaffronCoral
            ) {
                Tab(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    text = { Text("My Videos (${myReels.size})") },
                    icon = { Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                Tab(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    text = { Text("Saved (${savedReels.size})") },
                    icon = { Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            val displayList = if (selectedTabIndex == 0) myReels else savedReels
            if (displayList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTabIndex == 0) Icons.Filled.PlayArrow else Icons.Filled.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = if (selectedTabIndex == 0) "You haven't posted any videos yet"
                        else "No saved videos yet",
                        style = MaterialTheme.typography.titleSmall,
                        color = WarmWhite
                    )
                    if (selectedTabIndex == 0) {
                        Button(
                            onClick = onOpenCreate,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronCoral)
                        ) {
                            Text("Create Your First Video")
                        }
                    }
                }
            } else {
                // Responsive 2-column thumbnail grid (safe inside verticalScroll!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    displayList.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { reel ->
                                ProfileReelTile(
                                    reel = reel,
                                    canDelete = selectedTabIndex == 0,
                                    onDelete = { viewModel.deleteReel(reel.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showEditSheet && profile != null) {
        EditProfileSheet(
            initialProfile = profile,
            isOnboarding = false,
            onDismiss = { showEditSheet = false },
            onSave = { name, handle, bio, city, category, pickedUri, presetIdx ->
                viewModel.saveProfile(
                    displayName = name,
                    handle = handle,
                    bio = bio,
                    city = city,
                    category = category,
                    pickedAvatarUri = pickedUri,
                    avatarPresetIndex = presetIdx
                )
                showEditSheet = false
            }
        )
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    valueColor: Color = WarmWhite,
    onClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileReelTile(
    reel: VideoReel,
    canDelete: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
    ) {
        ReelCoverArt(
            coverImageUri = reel.coverImageUri,
            coverPresetName = reel.coverPresetName,
            contentDescription = reel.caption,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.4f to Color.Transparent,
                        1.0f to Color.Black.copy(alpha = 0.85f)
                    )
                )
        )
        if (canDelete) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.5f)) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Delete video",
                        tint = WarmWhite,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = reel.caption,
                style = MaterialTheme.typography.labelMedium,
                color = WarmWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = SaffronCoral,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${reel.likesCount} • ${reel.coinsEarned}c",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmWhite.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    initialProfile: UserProfile,
    isOnboarding: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Uri?, Int) -> Unit
) {
    var name by remember { mutableStateOf(if (isOnboarding) "" else initialProfile.displayName) }
    var handle by remember { mutableStateOf(if (isOnboarding) "" else initialProfile.handle.removePrefix("@")) }
    var bio by remember { mutableStateOf(initialProfile.bio) }
    var city by remember { mutableStateOf(initialProfile.city) }
    var category by remember { mutableStateOf(initialProfile.category) }
    var avatarPreset by remember { mutableIntStateOf(initialProfile.avatarPresetIndex) }
    var pickedAvatarUri by remember { mutableStateOf<Uri?>(null) }

    val categories = listOf("Creator", "Dance", "Music", "Comedy", "Food", "Vlog")

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedAvatarUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isOnboarding) "Create Your Profile" else "Edit Profile",
                style = MaterialTheme.typography.headlineSmall,
                color = WarmWhite
            )
            if (isOnboarding) {
                Text(
                    text = "Set up your creator identity to chat with friends, publish reels & earn +50 bonus coins!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Avatar picker row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clickable {
                            pickPhotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    CreatorAvatar(
                        name = name.ifBlank { "C" },
                        avatarUri = pickedAvatarUri?.toString() ?: initialProfile.avatarUri,
                        presetIndex = avatarPreset,
                        size = 72.dp,
                        showRing = true
                    )
                    Surface(
                        shape = CircleShape,
                        color = SaffronCoral,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = "Pick avatar",
                                tint = WarmWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pick a photo or color ring",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        avatarGradients.indices.forEach { idx ->
                            val colors = avatarGradients[idx]
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(colors))
                                    .border(
                                        width = if (avatarPreset == idx) 2.dp else 0.dp,
                                        color = if (avatarPreset == idx) WarmWhite else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { avatarPreset = idx }
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name") },
                placeholder = { Text("e.g. Rohan Sharma") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaffronCoral)
            )
            OutlinedTextField(
                value = handle,
                onValueChange = { handle = it },
                label = { Text("Username") },
                prefix = { Text("@") },
                placeholder = { Text("your_handle") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_handle_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaffronCoral)
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaffronCoral)
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SaffronCoral)
            )

            Text(
                text = "Creator Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronCoral,
                            selectedLabelColor = WarmWhite
                        )
                    )
                }
            }

            Button(
                onClick = {
                    val finalName = name.ifBlank { "Chamak Creator" }
                    val finalHandle = handle.ifBlank { finalName.lowercase().replace(" ", "_") }
                    onSave(finalName, finalHandle, bio, city, category, pickedAvatarUri, avatarPreset)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_save_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaffronCoral)
            ) {
                Text(
                    text = if (isOnboarding) "Start Creating" else "Save Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
