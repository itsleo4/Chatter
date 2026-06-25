package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class ChattrRepository(private val database: AppDatabase) {
    private val chatDao = database.chatDao()
    private val messageDao = database.messageDao()
    private val profileDao = database.profileDao()
    private val storyDao = database.storyDao()
    private val supportDao = database.supportDao()
    private val callHistoryDao = database.callHistoryDao()
    private val notificationDao = database.notificationDao()

    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()
    val allProfiles: Flow<List<ProfileEntity>> = profileDao.getAllProfiles()
    val allStories: Flow<List<StoryEntity>> = storyDao.getAllStories()
    val supportConfig: Flow<SupportConfigEntity?> = supportDao.getSupportConfig()
    val allCallHistory: Flow<List<CallHistoryEntity>> = callHistoryDao.getAllCallHistory()
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.getAllNotifications()

    suspend fun insertNotification(notification: NotificationEntity) {
        notificationDao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(id: Int) {
        notificationDao.markAsRead(id)
    }

    suspend fun clearAllNotifications() {
        notificationDao.clearAllNotifications()
    }

    fun getMessagesForChat(chatId: String): Flow<List<MessageEntity>> {
        return messageDao.getMessagesForChat(chatId)
    }

    fun getProfileById(id: String): Flow<ProfileEntity?> {
        return profileDao.getProfileById(id)
    }

    suspend fun insertMessage(message: MessageEntity) {
        messageDao.insertMessage(message)
        // Auto update the last message in chat
        chatDao.updateLastMessage(message.chatId, message.content, message.timestamp)
    }

    suspend fun insertChat(chat: ChatEntity) {
        chatDao.insertChat(chat)
    }

    suspend fun insertProfile(profile: ProfileEntity) {
        profileDao.insertProfile(profile)
    }

    suspend fun insertStory(story: StoryEntity) {
        storyDao.insertStory(story)
    }

    suspend fun deleteStory(storyId: String) {
        storyDao.deleteStory(storyId)
    }

    suspend fun insertSupportConfig(config: SupportConfigEntity) {
        supportDao.insertSupportConfig(config)
    }

    suspend fun updateMessageReaction(messageId: Int, reaction: String) {
        messageDao.updateMessageReaction(messageId, reaction)
    }

    suspend fun editMessage(messageId: Int, newContent: String) {
        messageDao.editMessage(messageId, newContent)
    }

    suspend fun updateMessageStarred(id: Int, isStarred: Boolean) {
        messageDao.updateMessageStarred(id, isStarred)
    }

    suspend fun updateMessagePinned(id: Int, isPinned: Boolean) {
        messageDao.updateMessagePinned(id, isPinned)
    }

    suspend fun deleteMessage(messageId: Int) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun deleteChat(chatId: String) {
        chatDao.deleteChatById(chatId)
    }

    suspend fun markChatAsRead(chatId: String) {
        chatDao.updateUnreadCount(chatId, 0)
    }

    suspend fun updateUnreadCount(chatId: String, count: Int) {
        chatDao.updateUnreadCount(chatId, count)
    }

    suspend fun insertCall(call: CallHistoryEntity) {
        callHistoryDao.insertCall(call)
    }

    suspend fun clearCallHistory() {
        callHistoryDao.clearCallHistory()
    }

    suspend fun clearAllData() {
        chatDao.clearChats()
        messageDao.clearMessages()
        profileDao.clearProfiles()
        storyDao.clearStories()
        notificationDao.clearAllNotifications()
        callHistoryDao.clearCallHistory()
    }

    suspend fun seedDatabaseIfEmpty() {
        // Seed Support Configuration
        val existingSupport = supportDao.getSupportConfig().first()
        if (existingSupport == null) {
            supportDao.insertSupportConfig(
                SupportConfigEntity(
                    id = "default",
                    serverStatus = "Operational"
                )
            )
        }
    }
}
