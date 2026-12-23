package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FriendThread
import com.example.data.ReelComment
import com.example.data.UserProfile
import com.example.data.VideoReel
import com.example.ui.ChamakViewModel
import com.example.ui.components.CoinPill
import com.example.ui.components.CreatorAvatar
import com.example.ui.components.ReelCoverArt
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.MarigoldGold
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SaffronCoral
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: ChamakViewModel,
    profile: UserProfile?,
    reels: List<VideoReel>,
    threads: List<FriendThread>,
    onOpenWallet: () -> Unit,
    onOpenCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var commentSheetReel by remember { mutableStateOf<VideoReel?>(null) }
    var giftSheetReel by remember { mutableStateOf<VideoReel?>(null) }
    var shareSheetReel by remember { mutableStateOf<VideoReel?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        if (reels.isEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = SaffronCoral,
                    modifier = Modifier.size(56.dp)
                )
                Text(
                    text = "No reels yet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Be the first creator to post a video and earn +50 coins!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onOpenCreate,
                    modifier = Modifier.testTag("empty_create_video_button")
                ) {
                    Text("Create Video")
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { reels.size })

            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("reels_vertical_pager")
            ) { page ->
                val reel = reels[page]
                val isCurrentPage = pagerState.currentPage == page
                ReelPageItem(
                    reel = reel,
                    isActive = isCurrentPage,
                    onLike = { viewModel.toggleLike(reel) },
                    onComment = { commentSheetReel = reel },
                    onGift = { giftSheetReel = reel },
                    onSave = { viewModel.toggleSave(reel) },
                    onShare = { shareSheetReel = reel }
                )
            }
        }

        // Top floating brand bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SaffronCoral
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = WarmWhite,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(18.dp)
                    )
                }
                Text(
                    text = "Chamak",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WarmWhite,
                    fontWeight = FontWeight.Bold
                )
            }

            CoinPill(
                label = "${profile?.coinsBalance ?: 0}",
                modifier = Modifier
                    .clickable(onClick = onOpenWallet)
                    .testTag("reels_coin_pill")
            )
        }
    }

    // Comments Sheet
    commentSheetReel?.let { activeReel ->
        val comments by viewModel.observeComments(activeReel.id)
            .collectAsStateWithLifecycle(initialValue = emptyList())
        CommentsBottomSheet(
            reel = activeReel,
            comments = comments,
            onDismiss = { commentSheetReel = null },
            onSendComment = { text -> viewModel.addComment(activeReel, text) }
        )
    }

    // Gift / Support Sheet
    giftSheetReel?.let { activeReel ->
        GiftCreatorSheet(
            reel = activeReel,
            currentBalance = profile?.coinsBalance ?: 0,
            onDismiss = { giftSheetReel = null },
            onSendGift = { coins ->
                viewModel.sendGiftToReel(activeReel, coins)
                giftSheetReel = null
            }
        )
    }

    // Share Sheet (send to friend inside Chat OR Android system share)
    shareSheetReel?.let { activeReel ->
        ShareReelSheet(
            reel = activeReel,
            threads = threads,
            onDismiss = { shareSheetReel = null },
            onShareToFriend = { threadId ->
                viewModel.recordShare(activeReel)
                viewModel.shareReelToFriend(threadId, activeReel)
                shareSheetReel = null
            },
            onSystemShare = {
                viewModel.recordShare(activeReel)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "${activeReel.creatorName} (${activeReel.creatorHandle}) on Chamak: ${activeReel.caption} ${activeReel.hashtags}"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Reel"))
                shareSheetReel = null
            }
        )
    }
}

@Composable
private fun ReelPageItem(
    reel: VideoReel,
    isActive: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onGift: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit
) {
    var showHeartBurst by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(showHeartBurst) {
        if (showHeartBurst) {
            delay(750)
            showHeartBurst = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "ken_burns")
    val zoom by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zoom"
    )
    val eqPulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reel.id, reel.isLiked) {
                detectTapGestures(
                    onDoubleTap = {
                        if (!reel.isLiked) onLike()
                        showHeartBurst = true
                    },
                    onTap = {
                        if (!reel.videoUri.isNullOrBlank()) {
                            isPaused = !isPaused
                        }
                    }
                )
            }
    ) {
        // Real video player if videoUri exists, otherwise cinematic Ken Burns art
        if (!reel.videoUri.isNullOrBlank() && isActive) {
            var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.parse(reel.videoUri))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            val vol = if (isMuted) 0f else 1f
                            mp.setVolume(vol, vol)
                            if (!isPaused) start()
                        }
                        videoViewRef = this
                    }
                },
                update = { vv ->
                    if (isPaused && vv.isPlaying) vv.pause()
                    else if (!isPaused && !vv.isPlaying) vv.start()
                },
                modifier = Modifier.fillMaxSize()
            )
            DisposableEffect(Unit) {
                onDispose {
                    videoViewRef?.stopPlayback()
                }
            }
        } else {
            ReelCoverArt(
                coverImageUri = reel.coverImageUri,
                coverPresetName = reel.coverPresetName,
                contentDescription = reel.caption,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
        }

        // Top & bottom cinematic gradient scrims
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.55f),
                        0.25f to Color.Transparent,
                        0.55f to Color.Transparent,
                        0.82f to Color.Black.copy(alpha = 0.65f),
                        1.0f to Color.Black.copy(alpha = 0.9f)
                    )
                )
        )

        // Double tap heart burst
        AnimatedVisibility(
            visible = showHeartBurst,
            enter = scaleIn(spring(dampingRatio = 0.5f)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = SaffronCoral,
                modifier = Modifier.size(104.dp)
            )
        }

        // Paused indicator for real videos
        if (isPaused && !reel.videoUri.isNullOrBlank()) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Paused",
                    tint = WarmWhite,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(44.dp)
                )
            }
        }

        // Right-side action rail
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ReelActionButton(
                icon = if (reel.isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                label = formatCompactCount(reel.likesCount),
                tint = if (reel.isLiked) SaffronCoral else WarmWhite,
                contentDescription = "Like reel",
                testTag = "reel_like_button",
                onClick = onLike
            )
            ReelActionButton(
                icon = Icons.Filled.ChatBubbleOutline,
                label = formatCompactCount(reel.commentsCount),
                tint = WarmWhite,
                contentDescription = "Comments",
                testTag = "reel_comment_button",
                onClick = onComment
            )
            ReelActionButton(
                icon = Icons.Filled.CardGiftcard,
                label = "Gift",
                tint = MarigoldGold,
                contentDescription = "Send gift coins",
                testTag = "reel_gift_button",
                onClick = onGift
            )
            ReelActionButton(
                icon = if (reel.isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                label = if (reel.isSaved) "Saved" else "Save",
                tint = if (reel.isSaved) MintEmerald else WarmWhite,
                contentDescription = "Save reel",
                testTag = "reel_save_button",
                onClick = onSave
            )
            ReelActionButton(
                icon = Icons.Filled.Share,
                label = formatCompactCount(reel.sharesCount),
                tint = WarmWhite,
                contentDescription = "Share reel",
                testTag = "reel_share_button",
                onClick = onShare
            )
            if (!reel.videoUri.isNullOrBlank()) {
                IconButton(onClick = { isMuted = !isMuted }) {
                    Icon(
                        imageVector = if (isMuted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        tint = WarmWhite
                    )
                }
            }
        }

        // Bottom-left creator details & caption
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.78f)
                .padding(start = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Creator row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CreatorAvatar(
                    name = reel.creatorName,
                    avatarUri = reel.creatorAvatarUri,
                    presetIndex = reel.creatorAvatarPreset,
                    size = 42.dp,
                    showRing = true
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = reel.creatorName,
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (reel.isMine) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SaffronCoral.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = "YOU",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmWhite,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${reel.creatorHandle} • ${formatCompactCount(reel.viewsCount)} views",
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmWhite.copy(alpha = 0.82f)
                    )
                }
            }

            Text(
                text = reel.caption,
                style = MaterialTheme.typography.bodyLarge,
                color = WarmWhite,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = reel.hashtags,
                style = MaterialTheme.typography.labelMedium,
                color = MarigoldGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Music & Earnings chip row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = WarmWhite,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = reel.musicTrack,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 140.dp)
                        )
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = SaffronCoral,
                            modifier = Modifier
                                .size(14.dp)
                                .graphicsLayer { scaleY = eqPulse }
                        )
                    }
                }

                if (reel.coinsEarned > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MarigoldGold.copy(alpha = 0.22f),
                        modifier = Modifier.border(1.dp, MarigoldGold.copy(alpha = 0.5f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = MarigoldGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${reel.coinsEarned} earned",
                                style = MaterialTheme.typography.labelSmall,
                                color = MarigoldGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReelActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.36f),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WarmWhite,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    reel: VideoReel,
    comments: List<ReelComment>,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Comments (${comments.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments yet. Start the conversation!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(comments, key = { it.id }) { comment ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CreatorAvatar(
                                name = comment.authorName,
                                presetIndex = comment.authorName.hashCode().and(0xFF),
                                size = 36.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${comment.authorName} ${comment.authorHandle}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = comment.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Add a friendly comment...") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SaffronCoral,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendComment(draft)
                            draft = ""
                        }
                    },
                    modifier = Modifier.testTag("comment_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send comment",
                        tint = SaffronCoral
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GiftCreatorSheet(
    reel: VideoReel,
    currentBalance: Int,
    onDismiss: () -> Unit,
    onSendGift: (Int) -> Unit
) {
    val giftOptions = listOf(10 to "Chai", 25 to "Spark", 50 to "Star", 100 to "Crown")
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Support ${reel.creatorName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                CoinPill(label = "$currentBalance")
            }
            Text(
                text = "Send Chamak Coins as appreciation for this video.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                giftOptions.forEach { (coins, title) ->
                    val enabled = currentBalance >= coins
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = enabled) { onSendGift(coins) }
                            .border(
                                1.dp,
                                if (enabled) MarigoldGold.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(16.dp)
                            ),
                        color = if (enabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = if (enabled) MarigoldGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "$coins",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareReelSheet(
    reel: VideoReel,
    threads: List<FriendThread>,
    onDismiss: () -> Unit,
    onShareToFriend: (Long) -> Unit,
    onSystemShare: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Share Video",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (threads.isNotEmpty()) {
                Text(
                    text = "Send to a friend in Chat",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(threads, key = { it.id }) { friend ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onShareToFriend(friend.id) }
                                .padding(vertical = 6.dp)
                        ) {
                            CreatorAvatar(
                                name = friend.friendName,
                                presetIndex = friend.avatarPreset,
                                size = 48.dp,
                                isOnline = friend.isOnline
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = friend.friendName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onSystemShare,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Filled.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share to other apps")
            }
        }
    }
}
