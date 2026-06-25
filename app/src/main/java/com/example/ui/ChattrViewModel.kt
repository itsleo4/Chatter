package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.network.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Register : Screen()
    object ForgotPassword : Screen()
    object Main : Screen()
    object Settings : Screen()
    object Notifications : Screen()
    data class Conversation(val chatId: String) : Screen()
    data class CallScreen(
        val name: String,
        val avatarUrl: String,
        val isVideo: Boolean,
        val isIncoming: Boolean
    ) : Screen()
}

enum class MainTab {
    HOME, SEARCH, GROUPS, CALLS, PROFILE
}

class ChattrViewModel(
    private val repository: ChattrRepository,
    private val context: Context
) : ViewModel() {

    private val supabaseUrl: String
        get() {
            val url = com.example.BuildConfig.SUPABASE_URL
            return if (url.isNullOrEmpty()) "https://wayouuqqbqcwurbakvok.supabase.co" else url
        }

    private val supabaseKey: String
        get() {
            val key = com.example.BuildConfig.SUPABASE_ANON_KEY
            return if (key.isNullOrEmpty()) "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6IndheW91dXFxYnFjd3VyYmFrdm9rIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIzOTE0OTUsImV4cCI6MjA5Nzk2NzQ5NX0.flTubpdl_4KvMXtpgKQ0ZAB3mLCf-6pDj5a-okIhQyM" else key
        }

    private val authApi by lazy { SupabaseClient.getAuthApi(supabaseUrl) }
    private val dbApi by lazy { SupabaseClient.getDbApi(supabaseUrl) }

    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow<MainTab>(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _activeStory = MutableStateFlow<StoryEntity?>(null)
    val activeStory: StateFlow<StoryEntity?> = _activeStory.asStateFlow()

    private val _activeProfile = MutableStateFlow<ProfileEntity?>(null)
    val activeProfile: StateFlow<ProfileEntity?> = _activeProfile.asStateFlow()

    private val _isBiometricLocked = MutableStateFlow(false)
    val isBiometricLocked: StateFlow<Boolean> = _isBiometricLocked.asStateFlow()

    private val _isPremiumUser = MutableStateFlow(false)
    val isPremiumUser: StateFlow<Boolean> = _isPremiumUser.asStateFlow()

    private val _loginEmail = MutableStateFlow("")
    val loginEmail: StateFlow<String> = _loginEmail.asStateFlow()

    // Real DB-driven state flows
    val chats: StateFlow<List<ChatEntity>> = repository.allChats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profiles: StateFlow<List<ProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val supportConfig: StateFlow<SupportConfigEntity?> = repository.supportConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val callHistory: StateFlow<List<CallHistoryEntity>> = repository.allCallHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // App Lock PIN Settings
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _isPinSetup = MutableStateFlow(false)
    val isPinSetup: StateFlow<Boolean> = _isPinSetup.asStateFlow()

    private val _pinCode = MutableStateFlow("")
    val pinCode: StateFlow<String> = _pinCode.asStateFlow()
    val appLockPin: StateFlow<String> = pinCode

    // Dynamically query messages when inside a conversation
    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeMessages: StateFlow<List<MessageEntity>> = _activeChatId
        .flatMapLatest { chatId ->
            if (chatId != null) repository.getMessagesForChat(chatId) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Typing and Recording state simulation
    private val _chatStatusText = MutableStateFlow<String?>(null)
    val chatStatusText: StateFlow<String?> = _chatStatusText.asStateFlow()

    init {
        // Load initial Pin Lock status
        val prefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
        val savedPin = prefs.getString("pin_code", "") ?: ""
        _pinCode.value = savedPin
        _isPinSetup.value = savedPin.isNotEmpty()
        if (savedPin.isNotEmpty()) {
            _isAppLocked.value = true
        }

        viewModelScope.launch {
            // Seed the database if it's empty
            repository.seedDatabaseIfEmpty()
            
            // Splash duration animation
            delay(2800)
            
            val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
            val isLoggedIn = sessionPrefs.getBoolean("is_logged_in", false)
            
            if (isLoggedIn) {
                _currentScreen.value = Screen.Main
            } else {
                _currentScreen.value = Screen.Login
            }
        }
    }

    // Navigation methods
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen is Screen.Conversation) {
            _activeChatId.value = screen.chatId
            viewModelScope.launch {
                repository.markChatAsRead(screen.chatId)
            }
        } else {
            _activeChatId.value = null
        }
    }

    fun switchTab(tab: MainTab) {
        _currentTab.value = tab
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private val _searchResults = MutableStateFlow<List<ProfileDto>>(emptyList())
    val searchResults: StateFlow<List<ProfileDto>> = _searchResults.asStateFlow()

    fun performGlobalSearch(query: String) {
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            try {
                val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                val token = sessionPrefs.getString("access_token", "") ?: ""
                
                if (token.isNotEmpty()) {
                    val orFilter = "or=(username.ilike.*$query*,display_name.ilike.*$query*)"
                    val response = dbApi.searchProfiles(
                        apiKey = supabaseKey,
                        token = "Bearer $token",
                        orFilter = orFilter
                    )
                    if (response.isSuccessful) {
                        _searchResults.value = response.body() ?: emptyList()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setActiveStory(story: StoryEntity?) {
        _activeStory.value = story
    }

    fun setActiveProfile(profile: ProfileEntity?) {
        _activeProfile.value = profile
    }

    fun toggleBiometrics(enabled: Boolean) {
        _isBiometricLocked.value = enabled
    }

    fun markNotificationAsRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun updateMyProfile(username: String, bio: String, displayName: String, avatarId: String, avatarConfig: String) {
        viewModelScope.launch {
            val myProfile = repository.allProfiles.first().find { it.id == "me" } ?: ProfileEntity(
                id = "me",
                username = username,
                displayName = displayName,
                bio = bio
            )
            val updated = myProfile.copy(
                username = username,
                displayName = displayName,
                bio = bio,
                avatarId = avatarId,
                avatarConfig = avatarConfig
            )
            repository.insertProfile(updated)

            // Dynamic background push to Supabase
            try {
                val token = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                    .getString("access_token", "") ?: ""
                if (token.isNotEmpty()) {
                    dbApi.upsertProfile(
                        apiKey = supabaseKey,
                        token = "Bearer $token",
                        profile = ProfileDto(
                            id = "me",
                            username = username,
                            display_name = displayName,
                            bio = bio,
                            avatar_url = "",
                            instagram = "",
                            avatar_id = avatarId,
                            avatar_config = avatarConfig
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Business actions: Auth
    fun updateLoginEmail(email: String) {
        _loginEmail.value = email
    }

    fun handleLogin(password: String) {
        viewModelScope.launch {
            val email = _loginEmail.value
            if (email.isBlank() || password.isBlank()) {
                Toast.makeText(context, "Please enter an email and password.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            try {
                val authResponse = authApi.signInWithPassword(
                    apiKey = supabaseKey,
                    request = SignInRequest(email = email, password = password)
                )
                if (authResponse.isSuccessful && authResponse.body() != null) {
                    val token = authResponse.body()?.access_token ?: ""
                    val userId = authResponse.body()?.user?.id ?: "me"
                    
                    val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                    sessionPrefs.edit()
                        .putBoolean("is_logged_in", true)
                        .putString("login_email", email)
                        .putString("access_token", token)
                        .putString("user_id", userId)
                        .apply()

                    navigateTo(Screen.Main)
                } else {
                    Toast.makeText(context, "Login failed. Check credentials.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun handleRegister(username: String, displayName: String, email: String, password: String, avatarId: String, avatarConfig: String) {
        viewModelScope.launch {
            // Ensure no existing session data interferes
            val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
            sessionPrefs.edit().clear().apply()

            val securePrefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
            securePrefs.edit().clear().apply()

            repository.clearAllData()

            try {
                val signUpResponse = authApi.signUp(
                    apiKey = supabaseKey,
                    request = SignUpRequest(
                        email = email,
                        password = password,
                        data = mapOf("username" to username)
                    )
                )

                if (signUpResponse.isSuccessful && signUpResponse.body() != null) {
                    val authBody = signUpResponse.body()!!
                    val token = authBody.access_token ?: ""
                    val userId = authBody.user?.id ?: "me"

                    val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                    sessionPrefs.edit()
                        .putBoolean("is_logged_in", true)
                        .putString("login_email", email)
                        .putString("access_token", token)
                        .putString("user_id", userId)
                        .apply()

                    val selfProfile = ProfileEntity(
                        id = userId,
                        username = username,
                        displayName = displayName,
                        bio = "Hey there! I am using CHATTR.",
                        avatarId = avatarId,
                        avatarConfig = avatarConfig
                    )
                    repository.insertProfile(selfProfile)

                    try {
                        dbApi.upsertProfile(
                            apiKey = supabaseKey,
                            token = "Bearer $token",
                            profile = ProfileDto(
                                id = userId,
                                username = username,
                                display_name = displayName,
                                bio = "Hey there! I am using CHATTR.",
                                avatar_url = "",
                                instagram = "",
                                avatar_id = avatarId,
                                avatar_config = avatarConfig
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    navigateTo(Screen.Main)
                } else {
                    Toast.makeText(context, "Registration failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun handleLogout() {
        val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
        sessionPrefs.edit()
            .putBoolean("is_logged_in", false)
            .remove("access_token")
            .remove("user_id")
            .apply()
        
        // Clear secure prefs too
        val securePrefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
        securePrefs.edit().clear().apply()

        viewModelScope.launch {
            repository.clearAllData()
            navigateTo(Screen.Login)
        }
    }

    // Messaging actions
    fun sendMessage(
        content: String,
        parentMessageId: Int? = null,
        quotedContent: String? = null,
        quotedSender: String? = null,
        attachmentType: String? = null,
        attachmentUrl: String? = null,
        attachmentName: String? = null,
        attachmentSize: String? = null
    ) {
        val chatId = _activeChatId.value ?: return
        viewModelScope.launch {
            val message = MessageEntity(
                chatId = chatId,
                senderId = "me",
                senderName = "You",
                content = content,
                timestamp = System.currentTimeMillis(),
                parentMessageId = parentMessageId,
                quotedContent = quotedContent,
                quotedSender = quotedSender,
                attachmentType = attachmentType,
                attachmentUrl = attachmentUrl,
                attachmentName = attachmentName,
                attachmentSize = attachmentSize
            )
            repository.insertMessage(message)

            // Dynamic backend sync to Supabase for real-time messages
            try {
                val sessionPrefs = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                val token = sessionPrefs.getString("access_token", "") ?: ""
                val userId = sessionPrefs.getString("user_id", "me") ?: "me"
                if (token.isNotEmpty()) {
                    dbApi.sendMessage(
                        apiKey = supabaseKey,
                        token = "Bearer $token",
                        message = MessageDto(
                            conversation_id = chatId,
                            sender_id = userId,
                            sender_name = "You",
                            content = content
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun editMessage(messageId: Int, newContent: String) {
        viewModelScope.launch {
            repository.editMessage(messageId, newContent)
        }
    }

    fun addReaction(messageId: Int, emoji: String) {
        viewModelScope.launch {
            repository.updateMessageReaction(messageId, emoji)
        }
    }

    fun toggleMessageStarred(messageId: Int, isStarred: Boolean) {
        viewModelScope.launch {
            repository.updateMessageStarred(messageId, isStarred)
        }
    }

    fun toggleMessagePinned(messageId: Int, isPinned: Boolean) {
        viewModelScope.launch {
            repository.updateMessagePinned(messageId, isPinned)
        }
    }

    fun deleteMessage(messageId: Int) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            repository.deleteChat(chatId)
        }
    }

    fun forwardMessage(message: MessageEntity, targetChatId: String) {
        viewModelScope.launch {
            val forwarded = MessageEntity(
                chatId = targetChatId,
                senderId = "me",
                senderName = "You",
                content = "Fwd: ${message.content}",
                timestamp = System.currentTimeMillis(),
                attachmentType = message.attachmentType,
                attachmentUrl = message.attachmentUrl,
                attachmentName = message.attachmentName,
                attachmentSize = message.attachmentSize
            )
            repository.insertMessage(forwarded)
        }
    }

    // Stories actions
    fun publishStory(text: String, gradientIndex: Int) {
        viewModelScope.launch {
            val story = StoryEntity(
                id = "story_me_${System.currentTimeMillis()}",
                userId = "me",
                username = "You",
                userAvatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
                contentText = text,
                bgGradientIndex = gradientIndex
            )
            repository.insertStory(story)
        }
    }

    // Contact addition action (Create Chat)
    fun startNewChat(profile: ProfileEntity) {
        viewModelScope.launch {
            val chat = ChatEntity(
                id = "chat_${profile.id}",
                name = profile.displayName.ifEmpty { profile.username },
                avatarId = profile.avatarId,
                avatarConfig = profile.avatarConfig,
                lastMessage = "Let's chat! 👋",
                timestamp = System.currentTimeMillis()
            )
            repository.insertChat(chat)
            navigateTo(Screen.Conversation(chat.id))
        }
    }

    fun discoverUser(username: String) {
        val cleanName = if (username.startsWith("@")) username.substring(1) else username
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            try {
                val token = context.getSharedPreferences("chattr_session_prefs", Context.MODE_PRIVATE)
                    .getString("access_token", "") ?: ""
                val response = dbApi.getProfiles(
                    apiKey = supabaseKey,
                    token = "Bearer $token",
                    select = "*"
                )
                if (response.isSuccessful) {
                    val matching = response.body()?.find { it.username.equals(cleanName, ignoreCase = true) }
                    if (matching != null) {
                        val newProfile = ProfileEntity(
                            id = matching.id,
                            username = matching.username,
                            displayName = matching.display_name ?: matching.username,
                            bio = matching.bio ?: "Hey there! I am using CHATTR.",
                            avatarId = matching.avatar_id ?: "minimal",
                            avatarConfig = matching.avatar_config ?: "{}",
                            friendshipStatus = "NONE"
                        )
                        repository.insertProfile(newProfile)
                        return@launch
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun updateFriendshipStatus(profileId: String, status: String) {
        viewModelScope.launch {
            val profile = repository.allProfiles.first().find { it.id == profileId }
            if (profile != null) {
                val updated = profile.copy(friendshipStatus = status)
                repository.insertProfile(updated)

                // Instantly generate a real notification in the bottom panel / bell!
                val notificationType = when (status) {
                    "SENT" -> "FRIEND_REQUEST"
                    "FRIENDS" -> "ACCEPTED_REQUEST"
                    "BLOCKED" -> "REACTION"
                    else -> "MENTION"
                }
                val notificationContent = when (status) {
                    "SENT" -> "You sent a friend request to @${profile.username}."
                    "FRIENDS" -> "You and @${profile.username} are now friends!"
                    "BLOCKED" -> "You blocked @${profile.username}."
                    else -> "Friend request status updated."
                }
                repository.insertNotification(
                    NotificationEntity(
                        type = notificationType,
                        senderName = profile.displayName.ifEmpty { profile.username },
                        senderAvatar = profile.avatarId,
                        content = notificationContent,
                        timestamp = System.currentTimeMillis()
                    )
                )

                // If status is FRIENDS, automatically start the chat
                if (status == "FRIENDS") {
                    startNewChat(updated)
                }
            }
        }
    }

    // Payments / Support Config setting update
    fun saveSupportSettings(
        upiId: String,
        paypalUrl: String,
        instagramUrl: String,
        githubUrl: String,
        websiteUrl: String,
        privacyUrl: String,
        termsUrl: String
    ) {
        viewModelScope.launch {
            val config = SupportConfigEntity(
                id = "default",
                upiId = upiId,
                paypalUrl = paypalUrl,
                instagramUrl = instagramUrl,
                githubUrl = githubUrl,
                websiteUrl = websiteUrl,
                privacyPolicyUrl = privacyUrl,
                termsUrl = termsUrl,
                serverStatus = "100% Operational (Updated)"
            )
            repository.insertSupportConfig(config)
        }
    }

    // Group logic
    fun createGroup(groupName: String, selectedUserIds: List<String>, avatarId: String, avatarConfig: String) {
        viewModelScope.launch {
            val members = (selectedUserIds + "me").joinToString(",")
            val groupId = "group_${System.currentTimeMillis()}"
            val chat = ChatEntity(
                id = groupId,
                name = groupName,
                avatarId = avatarId.ifEmpty { "viking" },
                avatarConfig = avatarConfig.ifEmpty { "{}" },
                lastMessage = "Group created! Welcome.",
                timestamp = System.currentTimeMillis(),
                isGroup = true,
                groupMembers = members,
                groupAdmins = "me"
            )
            repository.insertChat(chat)
            navigateTo(Screen.Conversation(groupId))
        }
    }

    fun addMemberToGroup(chatId: String, profileId: String) {
        viewModelScope.launch {
            val chatList = repository.allChats.first()
            val targetChat = chatList.find { it.id == chatId }
            if (targetChat != null) {
                val currentMembers = targetChat.groupMembers.split(",").filter { it.isNotEmpty() }.toMutableList()
                if (!currentMembers.contains(profileId)) {
                    currentMembers.add(profileId)
                    val updated = targetChat.copy(groupMembers = currentMembers.joinToString(","))
                    repository.insertChat(updated)
                    // Send system notification message
                    val message = MessageEntity(
                        chatId = chatId,
                        senderId = "system",
                        senderName = "System",
                        content = "Added user to the group.",
                        timestamp = System.currentTimeMillis()
                    )
                    repository.insertMessage(message)
                }
            }
        }
    }

    fun removeMemberFromGroup(chatId: String, profileId: String) {
        viewModelScope.launch {
            val chatList = repository.allChats.first()
            val targetChat = chatList.find { it.id == chatId }
            if (targetChat != null) {
                val currentMembers = targetChat.groupMembers.split(",").filter { it.isNotEmpty() && it != profileId }
                val updated = targetChat.copy(groupMembers = currentMembers.joinToString(","))
                repository.insertChat(updated)
                // Send system notification message
                val message = MessageEntity(
                    chatId = chatId,
                    senderId = "system",
                    senderName = "System",
                    content = "Removed user from the group.",
                    timestamp = System.currentTimeMillis()
                )
                repository.insertMessage(message)
            }
        }
    }

    fun leaveGroup(chatId: String) {
        viewModelScope.launch {
            val chatList = repository.allChats.first()
            val targetChat = chatList.find { it.id == chatId }
            if (targetChat != null) {
                val currentMembers = targetChat.groupMembers.split(",").filter { it.isNotEmpty() && it != "me" }
                val updated = targetChat.copy(groupMembers = currentMembers.joinToString(","))
                repository.insertChat(updated)
                navigateTo(Screen.Main)
            }
        }
    }

    // Call Actions
    fun initiateCall(name: String, avatar: String, isVideo: Boolean, isIncoming: Boolean = false) {
        viewModelScope.launch {
            val call = CallHistoryEntity(
                name = name,
                avatarUrl = avatar,
                isVideo = isVideo,
                isIncoming = isIncoming,
                timestamp = System.currentTimeMillis(),
                durationSec = if (isIncoming) 0 else 45, // default simulation call length
                status = if (isIncoming) "MISSED" else "OUTGOING"
            )
            repository.insertCall(call)
            navigateTo(Screen.CallScreen(name, avatar, isVideo, isIncoming))
        }
    }

    fun saveCallResult(name: String, avatar: String, isVideo: Boolean, isIncoming: Boolean, answered: Boolean, durationSec: Int) {
        viewModelScope.launch {
            val status = if (!answered) "MISSED" else if (isIncoming) "INCOMING" else "OUTGOING"
            val call = CallHistoryEntity(
                name = name,
                avatarUrl = avatar,
                isVideo = isVideo,
                isIncoming = isIncoming,
                timestamp = System.currentTimeMillis(),
                durationSec = durationSec,
                status = status
            )
            repository.insertCall(call)
        }
    }

    // Pin Lock Security System
    fun setupPinCode(pin: String) {
        val prefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("pin_code", pin).apply()
        _pinCode.value = pin
        _isPinSetup.value = true
        _isAppLocked.value = false
        Toast.makeText(context, "PIN code locked successfully!", Toast.LENGTH_SHORT).show()
    }

    fun updateAppLockPin(pin: String) {
        setupPinCode(pin)
    }

    fun verifyAndUnlockPin(pin: String): Boolean {
        val prefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
        val savedPin = prefs.getString("pin_code", "") ?: ""
        if (pin == savedPin) {
            _isAppLocked.value = false
            return true
        }
        return false
    }

    fun disablePinCode(pin: String): Boolean {
        val prefs = context.getSharedPreferences("chattr_secure_prefs", Context.MODE_PRIVATE)
        val savedPin = prefs.getString("pin_code", "") ?: ""
        if (pin == savedPin) {
            prefs.edit().remove("pin_code").apply()
            _pinCode.value = ""
            _isPinSetup.value = false
            _isAppLocked.value = false
            Toast.makeText(context, "PIN code removed successfully!", Toast.LENGTH_SHORT).show()
            return true
        }
        return false
    }
}

class ChattrViewModelFactory(
    private val repository: ChattrRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChattrViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChattrViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
