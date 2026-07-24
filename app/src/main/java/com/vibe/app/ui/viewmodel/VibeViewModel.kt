package com.vibe.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibe.app.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VibeViewModel : ViewModel() {

    // Onboarding State
    private val _onboardingPage = MutableStateFlow(0)
    val onboardingPage = _onboardingPage.asStateFlow()

    private val _selectedVibe = MutableStateFlow("Chaos")
    val selectedVibe = _selectedVibe.asStateFlow()

    private val _selectedAiCompanion = MutableStateFlow("Pixel")
    val selectedAiCompanion = _selectedAiCompanion.asStateFlow()

    private val _isOnboardingCompleted = MutableStateFlow(false)
    val isOnboardingCompleted = _isOnboardingCompleted.asStateFlow()

    // Bottom Navigation State
    private val _currentTab = MutableStateFlow("home")
    val currentTab = _currentTab.asStateFlow()

    // Home Feed State
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts = _posts.asStateFlow()

    private val _isFeedLoading = MutableStateFlow(false)
    val isFeedLoading = _isFeedLoading.asStateFlow()

    // Explore Screen State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedExploreChip = MutableStateFlow("Trending")
    val selectedExploreChip = _selectedExploreChip.asStateFlow()

    // Create Screen State
    private val _createType = MutableStateFlow<String?>(null)
    val createType = _createType.asStateFlow()

    private val _isRadialMenuExpanded = MutableStateFlow(false)
    val isRadialMenuExpanded = _isRadialMenuExpanded.asStateFlow()

    private val _publishSuccessMessage = MutableStateFlow<String?>(null)
    val publishSuccessMessage = _publishSuccessMessage.asStateFlow()

    // Squads State
    private val _squads = MutableStateFlow<List<Squad>>(emptyList())
    val squads = _squads.asStateFlow()

    private val _selectedSquad = MutableStateFlow<Squad?>(null)
    val selectedSquad = _selectedSquad.asStateFlow()

    // AI Companion State
    private val _aiCompanionHistory = MutableStateFlow<List<SquadChatMsg>>(emptyList())
    val aiCompanionHistory = _aiCompanionHistory.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    // Notifications State
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications = _notifications.asStateFlow()

    // Current User State (Aura, Era, etc. dynamic updating)
    private val _currentUser = MutableStateFlow(MockData.currentUser)
    val currentUser = _currentUser.asStateFlow()

    init {
        loadMockData()
    }

    private fun loadMockData() {
        viewModelScope.launch {
            _isFeedLoading.value = true
            delay(1200) // Realistic skeleton-loading simulator
            _posts.value = MockData.mockPosts
            _squads.value = MockData.mockSquads
            _notifications.value = MockData.mockNotifications
            _isFeedLoading.value = false

            // Default AI message welcome
            _aiCompanionHistory.value = listOf(
                SquadChatMsg(
                    senderUsername = "Pixel",
                    isAiMascot = true,
                    messageText = "Yo, I'm Pixel, your AI therapist, hype-man, and professional roaster. What bad decisions are we making today?",
                    time = "10:30"
                )
            )
        }
    }

    // Onboarding Actions
    fun setOnboardingPage(page: Int) {
        _onboardingPage.value = page
    }

    fun selectVibe(vibe: String) {
        _selectedVibe.value = vibe
        // Sync back to current user data
        _currentUser.value = _currentUser.value.copy(
            currentMood = "💀 Goblin Mode active ($vibe edition)"
        )
    }

    fun selectAiCompanion(aiName: String) {
        _selectedAiCompanion.value = aiName
        _currentUser.value = _currentUser.value.copy(aiCompanionName = aiName)

        // Reset AI history with appropriate mascot welcome
        _aiCompanionHistory.value = listOf(
            SquadChatMsg(
                senderUsername = aiName,
                isAiMascot = true,
                messageText = "Yo! I'm $aiName. Let's make some chaos together. Ask me to Roast You, Fix a Caption, or give Relationship Advice.",
                time = "10:30"
            )
        )
    }

    fun completeOnboarding() {
        _isOnboardingCompleted.value = true
    }

    // Bottom Navigation Actions
    fun navigateToTab(tab: String) {
        _currentTab.value = tab
    }

    // Home Feed Actions
    fun toggleReaction(postId: String, emoji: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                val countMap = post.emojiReactions.toMutableMap()
                val currentCount = countMap[emoji] ?: 0
                countMap[emoji] = currentCount + 1
                post.copy(emojiReactions = countMap)
            } else post
        }
        // Gain aura points on interacting
        adjustAura(10)
    }

    fun toggleSavePost(postId: String) {
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                post.copy(isSaved = !post.isSaved)
            } else post
        }
    }

    fun addCommentToPost(postId: String, commentText: String) {
        if (commentText.isBlank()) return
        val newComment = Comment(
            username = _currentUser.value.username,
            text = commentText,
            timeAgo = "Just now"
        )
        _posts.value = _posts.value.map { post ->
            if (post.id == postId) {
                post.copy(
                    comments = post.comments + newComment,
                    commentsCount = post.commentsCount + 1
                )
            } else post
        }
        adjustAura(25)
    }

    // Explore Actions
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setExploreChip(chip: String) {
        _selectedExploreChip.value = chip
    }

    // Create Actions
    fun openCreateScreen(type: String) {
        _createType.value = type
        _isRadialMenuExpanded.value = false
    }

    fun closeCreateScreen() {
        _createType.value = null
    }

    fun setRadialMenuExpanded(expanded: Boolean) {
        _isRadialMenuExpanded.value = expanded
    }

    fun publishPost(contentText: String) {
        val typeStr = _createType.value ?: "Lore Drop"
        val postType = when (typeStr) {
            "Confession" -> PostType.CONFESSION
            "AI Story" -> PostType.AI_ROAST
            "Meme" -> PostType.DAILY_CHALLENGE
            else -> PostType.LORE_DROP
        }

        val newPost = Post(
            id = "p_user_${System.currentTimeMillis()}",
            user = _currentUser.value,
            type = postType,
            contentText = contentText,
            commentsCount = 0,
            sharesCount = 0,
            comments = emptyList()
        )

        _posts.value = listOf(newPost) + _posts.value
        _createType.value = null

        viewModelScope.launch {
            _publishSuccessMessage.value = "Successfully dropped."
            adjustAura(100)
            delay(2000)
            _publishSuccessMessage.value = null
        }
    }

    // Squad Actions
    fun selectSquad(squad: Squad?) {
        _selectedSquad.value = squad
    }

    fun sendSquadChatMessage(squadId: String, text: String) {
        if (text.isBlank()) return
        val userMsg = SquadChatMsg(
            senderUsername = _currentUser.value.username,
            messageText = text,
            time = "Just now"
        )

        _squads.value = _squads.value.map { squad ->
            if (squad.id == squadId) {
                squad.copy(chatHistory = squad.chatHistory + userMsg)
            } else squad
        }

        // Auto update selected squad reference to re-render chat
        _selectedSquad.value = _squads.value.find { it.id == squadId }

        // Spawn a funny reaction from the Squad AI Mascot
        viewModelScope.launch {
            delay(1500)
            val squad = _squads.value.find { it.id == squadId } ?: return@launch
            val mascotReplies = listOf(
                "That's definitely high-vibe behaviour.",
                "Chaos points increased by +10.",
                "Honestly, sounds like a skill issue.",
                "Let's vote on this inside the Voice room, guys.",
                "Can someone ban @code_gremlin for 5 minutes please? 💀"
            )
            val randomReply = mascotReplies.random()
            val mascotMsg = SquadChatMsg(
                senderUsername = squad.sharedAiMascot,
                isAiMascot = true,
                messageText = randomReply,
                time = "Just now"
            )

            _squads.value = _squads.value.map { sq ->
                if (sq.id == squadId) {
                    sq.copy(chatHistory = sq.chatHistory + mascotMsg)
                } else sq
            }
            _selectedSquad.value = _squads.value.find { it.id == squadId }
        }
    }

    // AI Companion Interaction
    fun sendAiMessage(promptCategory: String) {
        val userMsg = SquadChatMsg(
            senderUsername = _currentUser.value.username,
            messageText = promptCategory,
            time = "Just now"
        )
        _aiCompanionHistory.value = _aiCompanionHistory.value + userMsg

        viewModelScope.launch {
            _isAiLoading.value = true
            delay(1500) // Delay to show loading animation

            val replies = MockData.mockAiResponses[promptCategory] ?: listOf("Error loading vibe matrix.")
            val randomReply = replies.random()

            val aiMsg = SquadChatMsg(
                senderUsername = _selectedAiCompanion.value,
                isAiMascot = true,
                messageText = randomReply,
                time = "Just now"
            )

            _aiCompanionHistory.value = _aiCompanionHistory.value + aiMsg
            _isAiLoading.value = false

            // Random aura adjustments
            adjustAura((-50..50).random())
        }
    }

    // Custom text AI Message
    fun sendCustomAiMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = SquadChatMsg(
            senderUsername = _currentUser.value.username,
            messageText = text,
            time = "Just now"
        )
        _aiCompanionHistory.value = _aiCompanionHistory.value + userMsg

        viewModelScope.launch {
            _isAiLoading.value = true
            delay(1500)

            val customReplies = listOf(
                "Interesting. Tell me more about your delulu theory.",
                "My database says that has zero rizz.",
                "Have you considered drinking water and taking a nap?",
                "That's definitely a choice. Not a good one, but a choice.",
                "I am literally just a bundle of silicon and logic, and even I know that is a bad idea. 💀"
            )

            val aiMsg = SquadChatMsg(
                senderUsername = _selectedAiCompanion.value,
                isAiMascot = true,
                messageText = customReplies.random(),
                time = "Just now"
            )

            _aiCompanionHistory.value = _aiCompanionHistory.value + aiMsg
            _isAiLoading.value = false
        }
    }

    // Notifications Actions
    fun markNotificationRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isUnread = false) else it
        }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    // Profile Actions
    fun updateUserMood(newMood: String) {
        _currentUser.value = _currentUser.value.copy(currentMood = newMood)
    }

    fun adjustAura(points: Int) {
        _currentUser.value = _currentUser.value.copy(
            auraPoints = _currentUser.value.auraPoints + points
        )
    }

    fun resetApp() {
        // Reset onboarding to showcase from splash screen again
        _onboardingPage.value = 0
        _isOnboardingCompleted.value = false
        _currentTab.value = "home"
        loadMockData()
    }
}
