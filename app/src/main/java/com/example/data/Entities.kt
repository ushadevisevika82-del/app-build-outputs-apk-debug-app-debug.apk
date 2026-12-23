package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "",
    val handle: String = "",
    val bio: String = "",
    val city: String = "Mumbai",
    val category: String = "Creator",
    val avatarUri: String? = null,
    val avatarPresetIndex: Int = 0,
    val followersCount: Int = 128,
    val followingCount: Int = 46,
    val coinsBalance: Int = 120,
    val lifetimeCoinsEarned: Int = 120,
    val lastCheckInDate: String = "",
    val isOnboarded: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_reels")
data class VideoReel(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val creatorName: String,
    val creatorHandle: String,
    val creatorAvatarPreset: Int = 0,
    val creatorAvatarUri: String? = null,
    val caption: String,
    val hashtags: String = "#chamak #trending",
    val musicTrack: String = "Original Audio",
    val category: String = "Trending",
    val durationSec: Int = 15,
    val videoUri: String? = null,
    val coverImageUri: String? = null,
    val coverPresetName: String = "dance", // "dance", "streetfood", "music"
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val viewsCount: Int = 0,
    val coinsEarned: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isMine: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reel_comments")
data class ReelComment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reelId: Long,
    val authorName: String,
    val authorHandle: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "friend_threads")
data class FriendThread(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val friendName: String,
    val friendHandle: String,
    val avatarPreset: Int = 1,
    val city: String = "Delhi",
    val statusText: String = "Making reels",
    val isOnline: Boolean = true,
    val lastMessage: String = "",
    val lastMessageTime: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: Long,
    val isFromMe: Boolean,
    val text: String,
    val messageType: String = "text", // "text", "tip", "reel"
    val tipCoins: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val coinsDelta: Int, // positive = earned, negative = redeemed/sent
    val rupeesDisplay: String,
    val txType: String, // "bonus", "reel", "gift", "milestone", "redeem"
    val status: String = "Completed", // "Completed", "Pending Review"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "claimed_milestones")
data class ClaimedMilestone(
    @PrimaryKey val milestoneKey: String,
    val claimedAt: Long = System.currentTimeMillis()
)
