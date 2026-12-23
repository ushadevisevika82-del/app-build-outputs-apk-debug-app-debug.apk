package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChamakDatabase
import com.example.data.ChamakRepository
import com.example.data.ChatMessage
import com.example.data.FriendThread
import com.example.data.ReelComment
import com.example.data.UserProfile
import com.example.data.VideoReel
import com.example.data.WalletTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ChamakTab {
    REELS, CHAT, CREATE, WALLET, PROFILE
}

data class CreatorMilestone(
    val key: String,
    val title: String,
    val description: String,
    val rewardCoins: Int,
    val isUnlocked: Boolean,
    val isClaimed: Boolean
)

class ChamakViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ChamakRepository = ChamakRepository(
        ChamakDatabase.getInstance(application).chamakDao()
    )
) : AndroidViewModel(application) {

    private val _activeTab = MutableStateFlow(ChamakTab.REELS)
    val activeTab: StateFlow<ChamakTab> = _activeTab.asStateFlow()

    private val _activeChatThreadId = MutableStateFlow<Long?>(null)
    val activeChatThreadId: StateFlow<Long?> = _activeChatThreadId.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _isPublishing = MutableStateFlow(false)
    val isPublishing: StateFlow<Boolean> = _isPublishing.asStateFlow()

    val profile: StateFlow<UserProfile?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val reels: StateFlow<List<VideoReel>> = repository.reelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myReels: StateFlow<List<VideoReel>> = repository.myReelsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val threads: StateFlow<List<FriendThread>> = repository.threadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalUnreadMessages: StateFlow<Int> = threads
        .map { list -> list.sumOf { it.unreadCount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val transactions: StateFlow<List<WalletTransaction>> = repository.transactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val milestones: StateFlow<List<CreatorMilestone>> = combine(
        repository.profileFlow,
        repository.myReelsFlow,
        repository.reelsFlow,
        repository.myMessageCountFlow,
        repository.claimedMilestonesFlow
    ) { prof, mine, all, myMsgCount, claimed ->
        val claimedSet = claimed.toSet()
        val likedCount = all.count { it.isLiked }
        listOf(
            CreatorMilestone(
                key = "profile_ready",
                title = "Complete Creator Profile",
                description = "Add your name, @handle, and bio to unlock creator rewards.",
                rewardCoins = 50,
                isUnlocked = prof?.isOnboarded == true,
                isClaimed = "profile_ready" in claimedSet
            ),
            CreatorMilestone(
                key = "first_reel",
                title = "Publish Your First Video",
                description = "Record or pick a video from gallery and post it to Reels.",
                rewardCoins = 100,
                isUnlocked = mine.isNotEmpty(),
                isClaimed = "first_reel" in claimedSet
            ),
            CreatorMilestone(
                key = "first_chat",
                title = "Message a Friend",
                description = "Say hi or share a reel inside the Chat tab.",
                rewardCoins = 25,
                isUnlocked = myMsgCount > 0,
                isClaimed = "first_chat" in claimedSet
            ),
            CreatorMilestone(
                key = "like_three",
                title = "Support 3 Creators",
                description = "Like at least 3 videos in the community Reels feed.",
                rewardCoins = 30,
                isUnlocked = likedCount >= 3,
                isClaimed = "like_three" in claimedSet
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.seedIfNeeded()
        }
    }

    fun selectTab(tab: ChamakTab) {
        _activeTab.value = tab
        if (tab != ChamakTab.CHAT) {
            _activeChatThreadId.value = null
        }
    }

    fun openChat(threadId: Long) {
        _activeTab.value = ChamakTab.CHAT
        _activeChatThreadId.value = threadId
        viewModelScope.launch {
            repository.markThreadRead(threadId)
        }
    }

    fun closeChat() {
        _activeChatThreadId.value = null
    }

    fun observeComments(reelId: Long): Flow<List<ReelComment>> = repository.observeComments(reelId)

    fun observeMessages(threadId: Long): Flow<List<ChatMessage>> = repository.observeMessages(threadId)

    fun saveProfile(
        displayName: String,
        handle: String,
        bio: String,
        city: String,
        category: String,
        pickedAvatarUri: Uri?,
        avatarPresetIndex: Int,
        showSavedMessage: Boolean = true
    ) {
        viewModelScope.launch {
            val savedUri = pickedAvatarUri?.let {
                ChamakRepository.copyUriToAppStorage(getApplication(), it, "images", "jpg")
                    ?: it.toString()
            }
            repository.saveProfile(
                displayName = displayName,
                handle = handle,
                bio = bio,
                city = city,
                category = category,
                avatarUri = savedUri,
                avatarPresetIndex = avatarPresetIndex,
                markOnboarded = true
            )
            if (showSavedMessage) {
                emitToast("Profile saved!")
            }
        }
    }

    fun toggleLike(reel: VideoReel) {
        viewModelScope.launch {
            repository.toggleLike(reel)
        }
    }

    fun toggleSave(reel: VideoReel) {
        viewModelScope.launch {
            repository.toggleSave(reel)
            emitToast(if (!reel.isSaved) "Saved to Profile" else "Removed from Saved")
        }
    }

    fun recordShare(reel: VideoReel) {
        viewModelScope.launch {
            repository.incrementShare(reel)
        }
    }

    fun addComment(reel: VideoReel, text: String) {
        viewModelScope.launch {
            repository.addComment(reel, text)
        }
    }

    fun sendGiftToReel(reel: VideoReel, coins: Int) {
        viewModelScope.launch {
            val ok = repository.sendGiftToReel(reel, coins)
            if (ok) {
                emitToast("Sent $coins coins to ${reel.creatorName}!")
            } else {
                emitToast("Not enough coins in your wallet.")
            }
        }
    }

    fun publishReel(
        caption: String,
        hashtags: String,
        musicTrack: String,
        category: String,
        durationSec: Int,
        sourceVideoUri: Uri?,
        sourceCoverUri: Uri?,
        coverPresetName: String,
        onPublished: () -> Unit
    ) {
        if (_isPublishing.value) return
        _isPublishing.value = true
        viewModelScope.launch {
            try {
                val savedVideo = sourceVideoUri?.let {
                    ChamakRepository.copyUriToAppStorage(getApplication(), it, "videos", "mp4")
                        ?: it.toString()
                }
                val savedCover = sourceCoverUri?.let {
                    ChamakRepository.copyUriToAppStorage(getApplication(), it, "images", "jpg")
                        ?: it.toString()
                }
                repository.publishReel(
                    caption = caption,
                    hashtags = hashtags,
                    musicTrack = musicTrack,
                    category = category,
                    durationSec = durationSec,
                    videoUri = savedVideo,
                    coverImageUri = savedCover,
                    coverPresetName = coverPresetName
                )
                emitToast("Video published! +50 Chamak Coins earned")
                _activeTab.value = ChamakTab.REELS
                onPublished()
            } catch (_: Exception) {
                emitToast("Could not publish video. Please try again.")
            } finally {
                _isPublishing.value = false
            }
        }
    }

    fun deleteReel(reelId: Long) {
        viewModelScope.launch {
            repository.deleteReel(reelId)
            emitToast("Video deleted")
        }
    }

    fun addFriend(name: String, handle: String, city: String) {
        viewModelScope.launch {
            val threadId = repository.addFriend(name, handle, city)
            emitToast("Friend added! Start chatting.")
            openChat(threadId)
        }
    }

    fun sendChatMessage(threadId: Long, text: String, tipCoins: Int = 0) {
        viewModelScope.launch {
            val ok = repository.sendMessage(
                threadId = threadId,
                text = text,
                messageType = if (tipCoins > 0) "tip" else "text",
                tipCoins = tipCoins
            )
            if (!ok) {
                emitToast("Not enough coins to send this tip.")
            } else if (tipCoins > 0) {
                emitToast("Sent $tipCoins coins!")
            }
        }
    }

    fun shareReelToFriend(threadId: Long, reel: VideoReel) {
        viewModelScope.launch {
            repository.sendMessage(
                threadId = threadId,
                text = "Check out this reel by ${reel.creatorHandle}: \"${reel.caption.take(60)}\"",
                messageType = "reel",
                tipCoins = 0
            )
            emitToast("Shared to chat!")
        }
    }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val claimed = repository.claimDailyCheckIn()
            if (claimed) {
                emitToast("+30 Daily Check-in Coins added!")
            } else {
                emitToast("Today's bonus already claimed. Come back tomorrow!")
            }
        }
    }

    fun claimMilestone(milestone: CreatorMilestone) {
        if (!milestone.isUnlocked || milestone.isClaimed) return
        viewModelScope.launch {
            repository.claimMilestone(milestone.key, milestone.title, milestone.rewardCoins)
            emitToast("+${milestone.rewardCoins} coins claimed!")
        }
    }

    fun requestWithdraw(coins: Int, destination: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.requestWithdraw(coins, destination)
            result.onSuccess {
                emitToast("Redeem request recorded (Local demo)")
                onDone(true)
            }.onFailure { err ->
                emitToast(err.message ?: "Unable to submit request.")
                onDone(false)
            }
        }
    }

    private fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }
}
