package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChamakRepository(private val dao: ChamakDao) {

    val profileFlow: Flow<UserProfile?> = dao.observeProfile()
    val reelsFlow: Flow<List<VideoReel>> = dao.observeAllReels()
    val myReelsFlow: Flow<List<VideoReel>> = dao.observeMyReels()
    val threadsFlow: Flow<List<FriendThread>> = dao.observeThreads()
    val transactionsFlow: Flow<List<WalletTransaction>> = dao.observeTransactions()
    val claimedMilestonesFlow: Flow<List<String>> = dao.observeClaimedMilestoneKeys()
    val myMessageCountFlow: Flow<Int> = dao.observeMyMessageCount()

    fun observeComments(reelId: Long): Flow<List<ReelComment>> = dao.observeCommentsForReel(reelId)
    fun observeMessages(threadId: Long): Flow<List<ChatMessage>> = dao.observeMessages(threadId)

    suspend fun seedIfNeeded() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (dao.getProfile() == null) {
            dao.upsertProfile(
                UserProfile(
                    id = 1,
                    displayName = "Creator",
                    handle = "@new_creator",
                    bio = "Making short videos & connecting with friends on Chamak.",
                    city = "Mumbai",
                    category = "Creator",
                    coinsBalance = 150,
                    lifetimeCoinsEarned = 150,
                    isOnboarded = false,
                    createdAt = now
                )
            )
        }

        if (dao.countReels() == 0) {
            val id1 = dao.insertReel(
                VideoReel(
                    creatorName = "Priya Verma",
                    creatorHandle = "@priya_moves",
                    creatorAvatarPreset = 1,
                    caption = "Mumbai twilight rooftop vibes & festive choreography!",
                    hashtags = "#dance #mumbai #rooftop #chamak",
                    musicTrack = "Roshni Beats • Original Mix",
                    category = "Dance",
                    durationSec = 18,
                    coverPresetName = "dance",
                    likesCount = 1248,
                    commentsCount = 2,
                    sharesCount = 142,
                    viewsCount = 18420,
                    coinsEarned = 340,
                    isMine = false,
                    createdAt = now - 3_600_000L
                )
            )
            val id2 = dao.insertReel(
                VideoReel(
                    creatorName = "Rohan Das",
                    creatorHandle = "@chai_stories",
                    creatorAvatarPreset = 2,
                    caption = "Evening kulhad masala chai pour in the golden dusk lane.",
                    hashtags = "#streetfood #masalachai #vlogs",
                    musicTrack = "Monsoon Lo-Fi • Street Sounds",
                    category = "Food",
                    durationSec = 22,
                    coverPresetName = "streetfood",
                    likesCount = 892,
                    commentsCount = 1,
                    sharesCount = 96,
                    viewsCount = 11250,
                    coinsEarned = 215,
                    isMine = false,
                    createdAt = now - 7_200_000L
                )
            )
            dao.insertReel(
                VideoReel(
                    creatorName = "Aarav Sharma",
                    creatorHandle = "@aarav_acoustic",
                    creatorAvatarPreset = 3,
                    caption = "Sunset acoustic jam overlooking the pink rooftops of Jaipur.",
                    hashtags = "#music #jaipur #acoustic #sunset",
                    musicTrack = "Hawa Sunset • Live Session",
                    category = "Music",
                    durationSec = 29,
                    coverPresetName = "music",
                    likesCount = 2104,
                    commentsCount = 1,
                    sharesCount = 310,
                    viewsCount = 27800,
                    coinsEarned = 520,
                    isMine = false,
                    createdAt = now - 10_800_000L
                )
            )
            dao.insertComments(
                listOf(
                    ReelComment(
                        reelId = id1,
                        authorName = "Aarav Sharma",
                        authorHandle = "@aarav_acoustic",
                        text = "Lighting aur steps dono kamaal hain!",
                        createdAt = now - 2_400_000L
                    ),
                    ReelComment(
                        reelId = id1,
                        authorName = "Rohan Das",
                        authorHandle = "@chai_stories",
                        text = "Next collab rooftop par pakka!",
                        createdAt = now - 1_200_000L
                    ),
                    ReelComment(
                        reelId = id2,
                        authorName = "Priya Verma",
                        authorHandle = "@priya_moves",
                        text = "Kulhad chai ki khushboo yahan tak aa rahi hai.",
                        createdAt = now - 3_100_000L
                    )
                )
            )
        }

        if (dao.countThreads() == 0) {
            val t1 = dao.insertThread(
                FriendThread(
                    friendName = "Priya Verma",
                    friendHandle = "@priya_moves",
                    avatarPreset = 1,
                    city = "Mumbai",
                    statusText = "Filming rooftop dance reel",
                    isOnline = true,
                    lastMessage = "Welcome to Chamak! Ready for a collab reel?",
                    lastMessageTime = now - 900_000L,
                    unreadCount = 1
                )
            )
            val t2 = dao.insertThread(
                FriendThread(
                    friendName = "Aarav Sharma",
                    friendHandle = "@aarav_acoustic",
                    avatarPreset = 3,
                    city = "Jaipur",
                    statusText = "Recording new sunset track",
                    isOnline = true,
                    lastMessage = "Send me your next video link when it's live!",
                    lastMessageTime = now - 4_500_000L,
                    unreadCount = 0
                )
            )
            val t3 = dao.insertThread(
                FriendThread(
                    friendName = "Rohan Das",
                    friendHandle = "@chai_stories",
                    avatarPreset = 2,
                    city = "Kolkata",
                    statusText = "Editing street food vlog",
                    isOnline = false,
                    lastMessage = "Daily check-in coins claim kiye aaj?",
                    lastMessageTime = now - 14_400_000L,
                    unreadCount = 0
                )
            )

            dao.insertMessages(
                listOf(
                    ChatMessage(
                        threadId = t1,
                        isFromMe = false,
                        text = "Welcome to Chamak! Ready for a collab reel?",
                        createdAt = now - 900_000L
                    ),
                    ChatMessage(
                        threadId = t2,
                        isFromMe = false,
                        text = "Hey! Loved your creative energy.",
                        createdAt = now - 5_000_000L
                    ),
                    ChatMessage(
                        threadId = t2,
                        isFromMe = false,
                        text = "Send me your next video link when it's live!",
                        createdAt = now - 4_500_000L
                    ),
                    ChatMessage(
                        threadId = t3,
                        isFromMe = false,
                        text = "Daily check-in coins claim kiye aaj?",
                        createdAt = now - 14_400_000L
                    )
                )
            )
        }

        if (dao.countTransactions() == 0) {
            dao.insertTransaction(
                WalletTransaction(
                    title = "Welcome Creator Bonus",
                    subtitle = "Starter reward on Chamak",
                    coinsDelta = 150,
                    rupeesDisplay = "+₹15.00",
                    txType = "bonus",
                    status = "Completed",
                    createdAt = now - 60_000L
                )
            )
        }
    }

    suspend fun saveProfile(
        displayName: String,
        handle: String,
        bio: String,
        city: String,
        category: String,
        avatarUri: String?,
        avatarPresetIndex: Int,
        markOnboarded: Boolean = true
    ) = withContext(Dispatchers.IO) {
        val current = dao.getProfile() ?: UserProfile()
        val cleanHandle = handle.trim().removePrefix("@").lowercase()
            .replace(Regex("[^a-z0-9_.]"), "_")
            .ifBlank { "creator" }
        dao.upsertProfile(
            current.copy(
                displayName = displayName.trim().ifBlank { "Creator" },
                handle = "@$cleanHandle",
                bio = bio.trim(),
                city = city.trim().ifBlank { "Mumbai" },
                category = category.trim().ifBlank { "Creator" },
                avatarUri = avatarUri ?: current.avatarUri,
                avatarPresetIndex = avatarPresetIndex,
                isOnboarded = if (markOnboarded) true else current.isOnboarded
            )
        )
    }

    suspend fun toggleLike(reel: VideoReel) = withContext(Dispatchers.IO) {
        val nowLiked = !reel.isLiked
        val delta = if (nowLiked) 1 else -1
        val coinBonus = if (nowLiked && reel.isMine) 5 else 0
        dao.updateReel(
            reel.copy(
                isLiked = nowLiked,
                likesCount = (reel.likesCount + delta).coerceAtLeast(0),
                coinsEarned = reel.coinsEarned + coinBonus
            )
        )
        if (coinBonus > 0) {
            creditCoins(
                coins = coinBonus,
                title = "Reel Like Reward",
                subtitle = reel.caption.take(36),
                txType = "reel"
            )
        }
    }

    suspend fun toggleSave(reel: VideoReel) = withContext(Dispatchers.IO) {
        dao.updateReel(reel.copy(isSaved = !reel.isSaved))
    }

    suspend fun incrementShare(reel: VideoReel) = withContext(Dispatchers.IO) {
        dao.updateReel(reel.copy(sharesCount = reel.sharesCount + 1))
    }

    suspend fun addComment(reel: VideoReel, text: String) = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return@withContext
        val profile = dao.getProfile() ?: UserProfile()
        dao.insertComment(
            ReelComment(
                reelId = reel.id,
                authorName = profile.displayName.ifBlank { "Creator" },
                authorHandle = profile.handle.ifBlank { "@creator" },
                text = trimmed
            )
        )
        dao.updateReel(reel.copy(commentsCount = reel.commentsCount + 1))
    }

    suspend fun publishReel(
        caption: String,
        hashtags: String,
        musicTrack: String,
        category: String,
        durationSec: Int,
        videoUri: String?,
        coverImageUri: String?,
        coverPresetName: String
    ): Long = withContext(Dispatchers.IO) {
        val profile = dao.getProfile() ?: UserProfile()
        val id = dao.insertReel(
            VideoReel(
                creatorName = profile.displayName.ifBlank { "Creator" },
                creatorHandle = profile.handle.ifBlank { "@creator" },
                creatorAvatarPreset = profile.avatarPresetIndex,
                creatorAvatarUri = profile.avatarUri,
                caption = caption.trim().ifBlank { "My new reel on Chamak!" },
                hashtags = hashtags.trim().ifBlank { "#chamak #creator" },
                musicTrack = musicTrack.trim().ifBlank { "Original Audio" },
                category = category.ifBlank { "Trending" },
                durationSec = durationSec.coerceIn(5, 180),
                videoUri = videoUri,
                coverImageUri = coverImageUri,
                coverPresetName = coverPresetName,
                likesCount = 1,
                commentsCount = 0,
                sharesCount = 0,
                viewsCount = 12,
                coinsEarned = 50,
                isLiked = false,
                isSaved = false,
                isMine = true
            )
        )
        creditCoins(
            coins = 50,
            title = "Video Published Bonus",
            subtitle = caption.trim().take(36).ifBlank { "New reel live" },
            txType = "reel"
        )
        id
    }

    suspend fun deleteReel(reelId: Long) = withContext(Dispatchers.IO) {
        dao.deleteReelById(reelId)
    }

    suspend fun addFriend(name: String, handle: String, city: String): Long =
        withContext(Dispatchers.IO) {
            val cleanHandle = handle.trim().removePrefix("@").lowercase()
                .replace(Regex("[^a-z0-9_.]"), "_")
                .ifBlank { "friend" }
            val preset = (1..4).random()
            val id = dao.insertThread(
                FriendThread(
                    friendName = name.trim().ifBlank { "New Friend" },
                    friendHandle = "@$cleanHandle",
                    avatarPreset = preset,
                    city = city.trim().ifBlank { "India" },
                    statusText = "Just joined Chamak",
                    isOnline = true,
                    lastMessage = "Say hi and start chatting!",
                    lastMessageTime = System.currentTimeMillis(),
                    unreadCount = 0
                )
            )
            id
        }

    suspend fun markThreadRead(threadId: Long) = withContext(Dispatchers.IO) {
        val thread = dao.getThreadById(threadId) ?: return@withContext
        if (thread.unreadCount > 0) {
            dao.updateThread(thread.copy(unreadCount = 0))
        }
    }

    suspend fun sendMessage(
        threadId: Long,
        text: String,
        messageType: String = "text",
        tipCoins: Int = 0
    ): Boolean = withContext(Dispatchers.IO) {
        val trimmed = text.trim()
        if (trimmed.isEmpty() && tipCoins <= 0) return@withContext false
        val now = System.currentTimeMillis()
        if (tipCoins > 0) {
            val ok = debitCoins(
                coins = tipCoins,
                title = "Friend Tip Sent",
                subtitle = "Gift inside friend chat",
                txType = "gift",
                status = "Completed"
            )
            if (!ok) return@withContext false
        }
        val displayMsg = if (tipCoins > 0) "Sent $tipCoins Chamak Coins! $trimmed".trim() else trimmed
        dao.insertMessage(
            ChatMessage(
                threadId = threadId,
                isFromMe = true,
                text = displayMsg,
                messageType = messageType,
                tipCoins = tipCoins,
                createdAt = now
            )
        )
        val thread = dao.getThreadById(threadId)
        if (thread != null) {
            dao.updateThread(
                thread.copy(
                    lastMessage = displayMsg,
                    lastMessageTime = now,
                    unreadCount = 0
                )
            )
        }
        true
    }

    suspend fun sendGiftToReel(reel: VideoReel, coins: Int): Boolean = withContext(Dispatchers.IO) {
        if (coins <= 0) return@withContext false
        val ok = debitCoins(
            coins = coins,
            title = "Gift to ${reel.creatorName}",
            subtitle = "Reel appreciation • ${reel.creatorHandle}",
            txType = "gift",
            status = "Completed"
        )
        if (ok) {
            dao.updateReel(reel.copy(coinsEarned = reel.coinsEarned + coins))
        }
        ok
    }

    suspend fun claimDailyCheckIn(): Boolean = withContext(Dispatchers.IO) {
        val today = todayKey()
        val profile = dao.getProfile() ?: UserProfile()
        if (profile.lastCheckInDate == today) return@withContext false
        val bonus = 30
        dao.upsertProfile(
            profile.copy(
                coinsBalance = profile.coinsBalance + bonus,
                lifetimeCoinsEarned = profile.lifetimeCoinsEarned + bonus,
                lastCheckInDate = today
            )
        )
        dao.insertTransaction(
            WalletTransaction(
                title = "Daily Check-in Bonus",
                subtitle = "Creator streak reward • $today",
                coinsDelta = bonus,
                rupeesDisplay = "+₹${formatRupees(bonus)}",
                txType = "bonus",
                status = "Completed"
            )
        )
        true
    }

    suspend fun claimMilestone(key: String, title: String, rewardCoins: Int) =
        withContext(Dispatchers.IO) {
            dao.claimMilestone(ClaimedMilestone(milestoneKey = key))
            creditCoins(
                coins = rewardCoins,
                title = "Milestone: $title",
                subtitle = "Creator goal unlocked",
                txType = "milestone"
            )
        }

    suspend fun requestWithdraw(coins: Int, destination: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (coins < 500) {
                return@withContext Result.failure(IllegalArgumentException("Minimum redemption is 500 coins (₹50)."))
            }
            if (destination.trim().length < 5) {
                return@withContext Result.failure(IllegalArgumentException("Enter a valid UPI ID or account label."))
            }
            val ok = debitCoins(
                coins = coins,
                title = "Redeem Request",
                subtitle = "To ${destination.trim()} (Local demo)",
                txType = "redeem",
                status = "Pending Review"
            )
            if (ok) {
                Result.success(Unit)
            } else {
                Result.failure(IllegalStateException("Insufficient coin balance."))
            }
        }

    private suspend fun creditCoins(coins: Int, title: String, subtitle: String, txType: String) {
        val profile = dao.getProfile() ?: UserProfile()
        dao.upsertProfile(
            profile.copy(
                coinsBalance = profile.coinsBalance + coins,
                lifetimeCoinsEarned = profile.lifetimeCoinsEarned + coins
            )
        )
        dao.insertTransaction(
            WalletTransaction(
                title = title,
                subtitle = subtitle,
                coinsDelta = coins,
                rupeesDisplay = "+₹${formatRupees(coins)}",
                txType = txType,
                status = "Completed"
            )
        )
    }

    private suspend fun debitCoins(
        coins: Int,
        title: String,
        subtitle: String,
        txType: String,
        status: String
    ): Boolean {
        val profile = dao.getProfile() ?: UserProfile()
        if (profile.coinsBalance < coins) return false
        dao.upsertProfile(
            profile.copy(coinsBalance = profile.coinsBalance - coins)
        )
        dao.insertTransaction(
            WalletTransaction(
                title = title,
                subtitle = subtitle,
                coinsDelta = -coins,
                rupeesDisplay = "-₹${formatRupees(coins)}",
                txType = txType,
                status = status
            )
        )
        return true
    }

    companion object {
        const val COINS_PER_RUPEE = 10 // 100 coins = ₹10.00

        fun formatRupees(coins: Int): String {
            val rupees = coins / COINS_PER_RUPEE.toDouble()
            return String.format(Locale.US, "%.2f", rupees)
        }

        fun todayKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        suspend fun copyUriToAppStorage(
            context: Context,
            sourceUri: Uri,
            folder: String,
            extension: String
        ): String? = withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(context.filesDir, folder).apply { mkdirs() }
                val dest = File(dir, "chamak_${System.currentTimeMillis()}.$extension")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                } ?: return@runCatching null
                Uri.fromFile(dest).toString()
            }.getOrNull()
        }
    }
}
