package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String = "",
    val bio: String,
    val avatarUrl: String = "",
    val instagram: String = "",
    val isOnline: Boolean = false,
    val lastSeen: String = "Recently",
    val friendshipStatus: String = "NONE", // "NONE", "SENT", "RECEIVED", "FRIENDS", "BLOCKED"
    val createdAt: Long = System.currentTimeMillis(),
    val avatarId: String = "minimal",
    val avatarConfig: String = "{\"emoji\":\"👤\",\"backgroundColor\":\"#1F1F1F\",\"borderStyle\":\"none\"}"
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val avatarId: String = "minimal",
    val avatarConfig: String = "{}",
    val lastMessage: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isGroup: Boolean = false,
    val unreadCount: Int = 0,
    val groupMembers: String = "", // Comma-separated list of profile IDs: "me,nitin,pawan"
    val groupAdmins: String = ""   // Comma-separated list of admin IDs: "me"
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chatId: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isEdited: Boolean = false,
    val reaction: String = "", // reaction emoji
    val isStarred: Boolean = false,
    val isPinned: Boolean = false,
    val parentMessageId: Int? = null,
    val quotedContent: String? = null,
    val quotedSender: String? = null,
    val attachmentType: String? = null, // "IMAGE", "VIDEO", "DOCUMENT", "AUDIO", "VOICE", "LOCATION", "CONTACT"
    val attachmentUrl: String? = null,
    val attachmentName: String? = null,
    val attachmentSize: String? = null
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val userAvatar: String,
    val contentText: String,
    val bgGradientIndex: Int = 0, // 0 to 4 for different aesthetic story background cards
    val expiresAt: Long = System.currentTimeMillis() + 86400000 // 24 hours
)

@Entity(tableName = "support_config")
data class SupportConfigEntity(
    @PrimaryKey val id: String = "default",
    val upiId: String = "",
    val paypalUrl: String = "",
    val instagramUrl: String = "",
    val githubUrl: String = "",
    val websiteUrl: String = "",
    val privacyPolicyUrl: String = "",
    val termsUrl: String = "",
    val serverStatus: String = "Operational",
    val upiQrUrl: String = "",
    val paypalQrUrl: String = ""
)

@Entity(tableName = "call_history")
data class CallHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val avatarUrl: String,
    val isVideo: Boolean,
    val isIncoming: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val durationSec: Int = 0, // 0 means missed call
    val status: String = "MISSED" // "MISSED", "INCOMING", "OUTGOING"
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "FRIEND_REQUEST", "ACCEPTED_REQUEST", "GROUP_INVITE", "MISSED_CALL", "MENTION", "REACTION"
    val senderName: String,
    val senderAvatar: String = "",
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val extraData: String = ""
)
