package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChamakDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    // Reels
    @Query("SELECT * FROM video_reels ORDER BY createdAt DESC")
    fun observeAllReels(): Flow<List<VideoReel>>

    @Query("SELECT * FROM video_reels WHERE isMine = 1 ORDER BY createdAt DESC")
    fun observeMyReels(): Flow<List<VideoReel>>

    @Query("SELECT COUNT(*) FROM video_reels")
    suspend fun countReels(): Int

    @Query("SELECT * FROM video_reels WHERE id = :id")
    suspend fun getReelById(id: Long): VideoReel?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReel(reel: VideoReel): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReels(reels: List<VideoReel>)

    @Update
    suspend fun updateReel(reel: VideoReel)

    @Query("DELETE FROM video_reels WHERE id = :id")
    suspend fun deleteReelById(id: Long)

    // Comments
    @Query("SELECT * FROM reel_comments WHERE reelId = :reelId ORDER BY createdAt DESC")
    fun observeCommentsForReel(reelId: Long): Flow<List<ReelComment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: ReelComment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<ReelComment>)

    // Friends & Chat
    @Query("SELECT * FROM friend_threads ORDER BY lastMessageTime DESC")
    fun observeThreads(): Flow<List<FriendThread>>

    @Query("SELECT COUNT(*) FROM friend_threads")
    suspend fun countThreads(): Int

    @Query("SELECT * FROM friend_threads WHERE id = :threadId")
    suspend fun getThreadById(threadId: Long): FriendThread?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: FriendThread): Long

    @Update
    suspend fun updateThread(thread: FriendThread)

    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
    fun observeMessages(threadId: Long): Flow<List<ChatMessage>>

    @Query("SELECT COUNT(*) FROM chat_messages WHERE isFromMe = 1")
    fun observeMyMessageCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessage>)

    // Wallet & Transactions
    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<WalletTransaction>>

    @Query("SELECT COUNT(*) FROM wallet_transactions")
    suspend fun countTransactions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransaction)

    // Milestones
    @Query("SELECT milestoneKey FROM claimed_milestones")
    fun observeClaimedMilestoneKeys(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun claimMilestone(claimed: ClaimedMilestone)
}
