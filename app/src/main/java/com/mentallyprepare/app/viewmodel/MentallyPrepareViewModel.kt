package com.mentallyprepare.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mentallyprepare.app.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Screen {
    LOGIN,
    HOW_IT_WORKS, // New "how it works" screen before signup as requested in Item 7
    SCAN_INTRO,
    SCAN_QUESTIONS,
    SCAN_RESULT,
    WAITING_ROOM,
    JOURNAL,      // 'write' Tonight's Note
    SILENT_ROOM,  // 'whispers' No replies, just witnessed
    PAST_ARCHIVE, // 'past' Past notes list
    SETTINGS_ADMIN // 'settings' Profile settings & privacy
}

data class MentallyPrepareState(
    val currentScreen: Screen = Screen.LOGIN,
    val activeUser: User? = null,
    val matchedPartner: User? = null,
    val isLoggedIn: Boolean = false,
    
    // Inputs & Error States for Form Validation (Item 6)
    val emailInput: String = "",
    val emailError: String? = null,
    val passwordInput: String = "",
    val passwordError: String? = null,
    val nameInput: String = "",
    val nameError: String? = null,
    val collegeInput: String = "",
    val collegeError: String? = null,
    val yearInput: String = "1st Year",
    val genderInput: String = "prefer not to say", // Optional gender (Item 7)
    val preferenceInput: String = "All",
    val loginSubmitPending: Boolean = false,
    
    // Onboarding Scan
    val currentScanQuestionIndex: Int = 0,
    val scanAnswers: Map<Int, Int> = emptyMap(),
    val archeTypeExplanation: String = "",
    
    // Journal Tonight's Note (Item 2)
    val draftContent: String = "",
    val draftWordCount: Int = 0,
    val draftError: String? = null,
    val currentMood: String = "Silent Calm", // Silent Calm, Overwhelmed, Seeking Connection, Deep Reflection
    val warningMessage: String? = null,
    val hasTriggeredCrisis: Boolean = false,
    
    // Database feeds
    val entries: List<JournalEntry> = emptyList(),
    val userWrittenEntries: List<JournalEntry> = emptyList(),
    val partnerWrittenEntries: List<JournalEntry> = emptyList(),
    val journalStreak: Int = 0,
    
    // Matching Simulation Status
    val isPeerMatchingRunning: Boolean = false,
    val peerMatchingStep: PeerMatcher.MatchStep? = null,
    val matchedCompanionDetails: String? = null,
    val lastNudgeTimeMillis: Long = 0,
    
    // Silent Room (Item 5)
    val silentLinesList: List<SilentLine> = emptyList(),
    val silentDraft: String = "",
    val silentDraftError: String? = null,
    val silentSubmitPending: Boolean = false
)

class MentallyPrepareViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val dao = db.mentallyPrepareDao()

    private val _uiState = MutableStateFlow(MentallyPrepareState())
    val uiState: StateFlow<MentallyPrepareState> = _uiState.asStateFlow()

    init {
        // Run database seeding if database is empty
        viewModelScope.launch(Dispatchers.IO) {
            DatabaseInitializer.seedDatabaseIfEmpty(application)
            // Attempt auto login of user with ID 1
            val user = dao.getUserSync(1)
            if (user != null) {
                observeUserData(1)
                _uiState.update { 
                    it.copy(
                        isLoggedIn = true,
                        currentScreen = if (user.isOnboarded) {
                            if (user.isMatched) Screen.JOURNAL else Screen.WAITING_ROOM
                        } else {
                            Screen.SCAN_INTRO
                        }
                    )
                }
            }
        }
        loadSilentFeeds()
    }

    private fun observeUserData(userId: Int) {
        viewModelScope.launch {
            dao.getUserFlow(userId).collect { user ->
                if (user != null) {
                    _uiState.update { it.copy(activeUser = user, isLoggedIn = true) }
                    
                    // Fetch mate profile if matches exist
                    if (user.isMatched && user.matchedUserId != 0) {
                        launch {
                            val partnerObj = dao.getUserSync(user.matchedUserId)
                            _uiState.update { it.copy(matchedPartner = partnerObj) }
                        }
                        launch {
                            dao.getJournalEntriesFlow(userId, user.matchedUserId).collect { combined ->
                                _uiState.update { currentState ->
                                    val userEntries = combined.filter { it.userId == userId }
                                    val partnerEntries = combined.filter { it.userId == user.matchedUserId }
                                    val streak = calculateCurrentStreak(userEntries, user.currentDay)
                                    currentState.copy(
                                        entries = combined,
                                        userWrittenEntries = userEntries,
                                        partnerWrittenEntries = partnerEntries,
                                        journalStreak = streak
                                    )
                                }
                            }
                        }
                    } else {
                        launch {
                            dao.getJournalEntriesFlow(userId, 0).collect { combined ->
                                _uiState.update { currentState ->
                                    val userEntries = combined.filter { it.userId == userId }
                                    val streak = calculateCurrentStreak(userEntries, user.currentDay)
                                    currentState.copy(
                                        entries = combined,
                                        userWrittenEntries = userEntries,
                                        partnerWrittenEntries = emptyList(),
                                        matchedPartner = null,
                                        journalStreak = streak
                                    )
                                }
                            }
                        }
                    }
                } else {
                    _uiState.update { it.copy(activeUser = null, isLoggedIn = false) }
                }
            }
        }
    }

    private fun loadSilentFeeds() {
        viewModelScope.launch {
            // Lines disappear after 7 days (Item 5)
            val cutTime = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
            dao.getSilentLinesFlow(cutTime).collect { lines ->
                _uiState.update { it.copy(silentLinesList = lines) }
            }
        }
    }

    // --- Form Input Updates ---
    fun updateEmail(value: String) = _uiState.update { it.copy(emailInput = value, emailError = null) }
    fun updatePassword(value: String) = _uiState.update { it.copy(passwordInput = value, passwordError = null) }
    fun updateName(value: String) = _uiState.update { it.copy(nameInput = value, nameError = null) }
    fun updateCollege(value: String) = _uiState.update { it.copy(collegeInput = value, collegeError = null) }
    fun updateYear(value: String) = _uiState.update { it.copy(yearInput = value) }
    fun updateGender(value: String) = _uiState.update { it.copy(genderInput = value) }
    fun updatePreference(value: String) = _uiState.update { it.copy(preferenceInput = value) }

    fun handleLogin() {
        val state = uiState.value
        val emailErr = if (state.emailInput.trim().isEmpty()) {
            "please enter your college email ID"
        } else if (!state.emailInput.contains("@") || !state.emailInput.contains(".")) {
            "please enter a valid email address"
        } else null

        val passErr = if (state.passwordInput.trim().isEmpty()) {
            "please enter your passcode"
        } else if (state.passwordInput.length < 4) {
            "password must be at least 4 characters"
        } else null

        if (emailErr != null || passErr != null) {
            _uiState.update { it.copy(emailError = emailErr, passwordError = passErr) }
            return
        }

        _uiState.update { it.copy(loginSubmitPending = true) }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val existing = dao.getUserSync(1)
                if (existing != null && existing.email.lowercase() == state.emailInput.lowercase()) {
                    observeUserData(1)
                    _uiState.update { 
                        it.copy(
                            loginSubmitPending = false,
                            currentScreen = if (existing.isOnboarded) {
                                if (existing.isMatched) Screen.JOURNAL else Screen.WAITING_ROOM
                            } else {
                                Screen.SCAN_INTRO
                            }
                        ) 
                    }
                } else {
                    // Create basic user entry
                    val newUser = User(
                        id = 1,
                        email = state.emailInput,
                        name = "Fellow Writer",
                        isVerified = true,
                        isOnboarded = false
                    )
                    dao.insertUser(newUser)
                    observeUserData(1)
                    _uiState.update { 
                        it.copy(
                            loginSubmitPending = false,
                            currentScreen = Screen.SCAN_INTRO
                        ) 
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(loginSubmitPending = false) }
            }
        }
    }

    fun handleSignup() {
        val state = uiState.value
        val emailErr = if (state.emailInput.trim().isEmpty()) {
            "please enter your college email ID"
        } else if (!state.emailInput.contains("@") || !state.emailInput.contains(".")) {
            "please enter a valid email address"
        } else null

        val passErr = if (state.passwordInput.trim().isEmpty()) {
            "please enter your password"
        } else if (state.passwordInput.length < 4) {
            "password must be at least 4 characters"
        } else null

        val nameErr = if (state.nameInput.trim().isEmpty()) {
            "your voice name cannot be empty"
        } else null

        val collegeErr = if (state.collegeInput.trim().isEmpty()) {
            "your college name cannot be empty"
        } else null

        if (emailErr != null || passErr != null || nameErr != null || collegeErr != null) {
            _uiState.update { 
                it.copy(
                    emailError = emailErr, 
                    passwordError = passErr,
                    nameError = nameErr,
                    collegeError = collegeErr
                ) 
            }
            return
        }

        _uiState.update { it.copy(loginSubmitPending = true) }

        viewModelScope.launch(Dispatchers.IO) {
            // Treatment as automatic user creation
            val newUser = User(
                id = 1,
                email = state.emailInput,
                name = state.nameInput,
                college = state.collegeInput,
                year = state.yearInput,
                gender = state.genderInput,
                matchPreference = state.preferenceInput,
                isOnboarded = false,
                isVerified = true
            )
            dao.insertUser(newUser)
            observeUserData(1)
            _uiState.update { 
                it.copy(
                    loginSubmitPending = false,
                    currentScreen = Screen.SCAN_INTRO
                ) 
            }
        }
    }

    fun handleLogout() {
        _uiState.update { 
            it.copy(
                isLoggedIn = false,
                activeUser = null,
                currentScreen = Screen.LOGIN,
                emailInput = "",
                passwordInput = "",
                nameInput = "",
                collegeInput = "",
                emailError = null,
                passwordError = null,
                nameError = null,
                collegeError = null
            ) 
        }
    }

    // --- Onboarding / Emotional Scan Actions ---
    fun setScreen(screen: Screen) = _uiState.update { it.copy(currentScreen = screen) }

    fun handleAnswer(questionIndex: Int, choiceIndex: Int) {
        val currentAnswers = uiState.value.scanAnswers.toMutableMap()
        currentAnswers[questionIndex] = choiceIndex
        _uiState.update { it.copy(scanAnswers = currentAnswers) }
    }

    fun advanceScanQuestion() {
        val state = uiState.value
        if (state.currentScanQuestionIndex < 10) {
            _uiState.update { it.copy(currentScanQuestionIndex = state.currentScanQuestionIndex + 1) }
        } else {
            calculateArchetype()
        }
    }

    fun regressScanQuestion() {
        val state = uiState.value
        if (state.currentScanQuestionIndex > 0) {
            _uiState.update { it.copy(currentScanQuestionIndex = state.currentScanQuestionIndex - 1) }
        }
    }

    private fun calculateArchetype() {
        val answers = uiState.value.scanAnswers
        var protectorWeight = 0
        var connectorWeight = 0
        var performerWeight = 0
        var disconnectorWeight = 0

        answers.forEach { (q, choice) ->
            when (choice) {
                0 -> protectorWeight += 3
                1 -> connectorWeight += 3
                2 -> performerWeight += 3
                3 -> disconnectorWeight += 3
            }
        }

        val maxScore = maxOf(protectorWeight, connectorWeight, performerWeight, disconnectorWeight)
        val archetype = when {
            maxScore == protectorWeight -> "Protector"
            maxScore == connectorWeight -> "Connector"
            maxScore == performerWeight -> "Performer"
            else -> "Disconnector"
        }

        // Beautiful tone matching "lowercase warmth, short sentences" (Item 2)
        val explanation = when (archetype) {
            "Protector" -> "You are a Protector. You hold emotions deeply, valuing quiet boundaries and safe pacing before sharing your heart."
            "Connector" -> "You are a Connector. You seek beautiful reciprocal warmth and reassurance, longing for letters that truly match your depth."
            "Performer" -> "You are a Performer. You express your soul poetically, translating complex feelings into beautiful inner metaphors."
            else -> "You are a Disconnector. You carry skepticism but hold profound introspective wisdom, often writing with stark honesty."
        }

        _uiState.update { 
            it.copy(
                currentScreen = Screen.SCAN_RESULT,
                archeTypeExplanation = explanation
            ) 
        }

        // Save archetype to user database room
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            if (user != null) {
                dao.updateUser(user.copy(
                    archetype = archetype,
                    name = uiState.value.nameInput.ifEmpty { "Fellow Writer" },
                    college = uiState.value.collegeInput.ifEmpty { "Independent College" },
                    year = uiState.value.yearInput,
                    gender = uiState.value.genderInput,
                    matchPreference = uiState.value.preferenceInput
                ))
            }
        }
    }

    fun completeOnboardingAndMatch() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1) ?: return@launch
            val potentialPartners = dao.getAllPotentialPartners()
            val preferredArchetype = when (user.archetype) {
                "Connector" -> "Protector"
                "Protector" -> "Connector"
                "Performer" -> "Protector"
                else -> "Performer"
            }
            
            var matchUser = potentialPartners.firstOrNull { it.archetype == preferredArchetype && !it.isMatched }
            if (matchUser == null) {
                matchUser = potentialPartners.firstOrNull { !it.isMatched } ?: potentialPartners.first()
            }

            dao.updateUser(user.copy(
                isOnboarded = true,
                isMatched = true,
                matchedUserId = matchUser.id,
                currentDay = 1
            ))
            dao.updateUser(matchUser.copy(
                isMatched = true,
                matchedUserId = user.id
            ))

            _uiState.update { 
                it.copy(
                    currentScreen = Screen.JOURNAL
                ) 
            }
        }
    }

    // --- Journal / Tonight's Note Actions (Item 2) ---
    fun updateDraft(text: String) {
        val wordCount = text.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
        _uiState.update { 
            it.copy(
                draftContent = text,
                draftWordCount = wordCount,
                draftError = null
            ) 
        }
        performLiveTextScanner(text)
    }

    fun updateMood(mood: String) = _uiState.update { it.copy(currentMood = mood) }

    private fun performLiveTextScanner(text: String) {
        val hasEmail = text.contains("@") && text.contains(".")
        val hasPhone = text.contains(Regex("[0-9]{10}")) || text.contains(Regex("\\+[0-9]{11,12}"))
        val hasSocial = text.contains("instagram.com") || text.contains("@") && text.length > 5 && !text.contains(" ")
        
        val warning = when {
            hasPhone -> "Contains a phone number. For safety, keep contact details hidden until Day 21!"
            hasEmail -> "Contains an email address. Stay fully anonymous to rehearse emotional honesty!"
            hasSocial -> "Contains an Instagram handle. Let's practice being known purely for your words first."
            else -> null
        }

        val hasCrisis = text.lowercase().contains(Regex("self-harm|ends it|suicide|die|depression|hurt myself"))

        _uiState.update { 
            it.copy(
                warningMessage = warning,
                hasTriggeredCrisis = hasCrisis
            ) 
        }
    }

    fun submitDailyLetter() {
        val state = uiState.value
        val user = state.activeUser ?: return

        if (state.draftContent.trim().isEmpty()) {
            _uiState.update { it.copy(draftError = "your note is empty. please write some honest thoughts before sealing.") }
            return
        }

        val prompt = getPromptForDay(user.currentDay)
        val writtenContent = state.draftContent
        val chosenMood = state.currentMood

        _uiState.update { it.copy(draftError = null, isPeerMatchingRunning = true) }

        viewModelScope.launch(Dispatchers.Main) {
            // Local DB insertion in IO sphere
            viewModelScope.launch(Dispatchers.IO) {
                val existing = dao.getEntryForDay(user.id, user.currentDay)
                if (existing == null) {
                    dao.insertEntry(
                        JournalEntry(
                            userId = user.id,
                            day = user.currentDay,
                            content = writtenContent,
                            mood = chosenMood,
                            prompt = prompt
                        )
                    )
                } else {
                    dao.insertEntry(existing.copy(content = writtenContent, mood = chosenMood))
                }
            }

            // Simulated pipeline of 2 steps with honest text (Item 3)
            PeerMatcher.simulateMatchingFlow().collect { step ->
                _uiState.update { it.copy(peerMatchingStep = step) }
            }

            // Complete simulation and set details
            viewModelScope.launch(Dispatchers.IO) {
                val updatedUser = dao.getUserSync(user.id) ?: user
                var activePartnerId = updatedUser.matchedUserId
                
                if (!updatedUser.isMatched || activePartnerId == 0) {
                    val fallbackPartners = dao.getAllPotentialPartners()
                    val targetPartner = fallbackPartners.firstOrNull { !it.isMatched && it.id != updatedUser.id }
                        ?: fallbackPartners.firstOrNull { it.id != updatedUser.id }
                        ?: fallbackPartners.first()

                    activePartnerId = targetPartner.id
                    dao.updateUser(updatedUser.copy(
                        isMatched = true,
                        matchedUserId = targetPartner.id
                    ))
                    dao.updateUser(targetPartner.copy(
                        isMatched = true,
                        matchedUserId = updatedUser.id
                    ))
                }

                val activePartner = dao.getUserSync(activePartnerId)
                
                _uiState.update {
                    it.copy(
                        draftContent = "",
                        draftWordCount = 0,
                        warningMessage = null,
                        isPeerMatchingRunning = false,
                        peerMatchingStep = null,
                        matchedCompanionDetails = "Synced securely with a peer from ${activePartner?.college ?: "independent college"}"
                    )
                }
            }
        }
    }

    // --- Silent Room Whispering (Item 5) ---
    fun updateSilentDraft(text: String) = _uiState.update { it.copy(silentDraft = text, silentDraftError = null) }

    fun submitSilentWhisper() {
        val state = uiState.value
        if (state.silentDraft.trim().isEmpty()) {
            _uiState.update { it.copy(silentDraftError = "whisper is empty. please write a line before posting.") }
            return
        }

        _uiState.update { it.copy(silentSubmitPending = true, silentDraftError = null) }

        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            val name = if (user != null && user.archetype.isNotEmpty()) {
                "${user.archetype}Writer"
            } else {
                "Someone"
            }

            dao.insertSilentLine(
                SilentLine(
                    authorName = name,
                    content = state.silentDraft
                )
            )

            _uiState.update { it.copy(silentDraft = "", silentSubmitPending = false) }
        }
    }

    // --- Reveal Actions ---
    fun updateRevealChoice(choice: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            if (user != null) {
                dao.updateUser(user.copy(revealChoice = choice))
                val partner = dao.getUserSync(user.matchedUserId)
                if (partner != null) {
                    val partnerChoice = when (partner.id) {
                        101 -> "firstName"
                        102 -> "nameCollege"
                        else -> "socialHandles"
                    }
                    dao.updateUser(user.copy(
                        revealChoice = choice,
                        partnerRevealChoice = partnerChoice
                    ))
                }
            }
        }
    }

    // --- System / Admin Tools inside Room Transaction ---
    fun jumpToDay(day: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            if (user != null) {
                dao.updateUser(user.copy(currentDay = day))
            }
        }
    }

    fun simulatePartnerWriting() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            if (user != null && user.isMatched) {
                val partnerEntry = dao.getEntryForDay(user.matchedUserId, user.currentDay)
                if (partnerEntry == null) {
                    val partner = dao.getUserSync(user.matchedUserId)
                    val content = when (partner?.archetype) {
                        "Protector" -> "I wanted to share that today made me deeply reflective of boundaries. I'm learning to listen statefully."
                        "Connector" -> "It is so comforting writing to you. Today felt long, but your honesty gives me beautiful warmth."
                        else -> "Bangalore felt neon/dreamy today. I spent hours translating my thoughts into color sketches."
                    }
                    dao.insertEntry(
                        JournalEntry(
                            userId = user.matchedUserId,
                            day = user.currentDay,
                            content = content,
                            mood = "Deep Reflection",
                            prompt = getPromptForDay(user.currentDay)
                        )
                    )
                }
            }
        }
    }

    fun handleForceRematch() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserSync(1)
            if (user != null && user.isMatched) {
                val oldPartnerId = user.matchedUserId
                val oldPartner = dao.getUserSync(oldPartnerId)
                if (oldPartner != null) {
                    dao.updateUser(oldPartner.copy(isMatched = false, matchedUserId = 0))
                }

                val nextPartner = dao.getAllPotentialPartners().firstOrNull { it.id != oldPartnerId && !it.isMatched }
                    ?: dao.getAllPotentialPartners().firstOrNull { it.id != oldPartnerId }
                    ?: dao.getAllPotentialPartners().first()

                dao.updateUser(user.copy(
                    isMatched = true,
                    matchedUserId = nextPartner.id,
                    currentDay = 1,
                    revealChoice = "anonymous",
                    partnerRevealChoice = "anonymous"
                ))
                dao.updateUser(nextPartner.copy(
                    isMatched = true,
                    matchedUserId = user.id
                ))
            }
        }
    }

    fun handleSelfDeletion() {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteUserDataTx(1)
            _uiState.update { 
                it.copy(
                    activeUser = null,
                    isLoggedIn = false,
                    currentScreen = Screen.LOGIN,
                    emailInput = "",
                    passwordInput = ""
                ) 
            }
        }
    }

    fun compileExportJson(): String {
        val user = uiState.value.activeUser
        val partner = uiState.value.matchedPartner
        val entries = uiState.value.entries
        val baseId = user?.id ?: 1

        val userFields = """
            "user": {
                "id": $baseId,
                "email": "${user?.email ?: "not provided"}",
                "name": "${user?.name ?: "anonymous"}",
                "college": "${user?.college ?: "none"}",
                "year": "${user?.year ?: "n/a"}",
                "archetype": "${user?.archetype ?: "unassigned"}"
            }
        """.trimIndent()

        val partnerFields = """
            "matched_partner": {
                "college": "${partner?.college ?: "none"}",
                "year": "${partner?.year ?: "n/a"}",
                "archetype": "${partner?.archetype ?: "unassigned"}"
            }
        """.trimIndent()

        val lettersMapped = entries.joinToString(",\n") {
            """
                {
                    "day": ${it.day},
                    "author": "${if (it.userId == baseId) "Me" else "Companion"}",
                    "mood": "${it.mood}",
                    "content": "${it.content.replace("\"", "\\\"")}"
                }
            """.trimIndent()
        }

        return "{\n$userFields,\n$partnerFields,\n\"exchanged_letters\": [\n$lettersMapped\n]\n}"
    }

    fun getPromptForDay(day: Int): String {
        return when (day) {
            1 -> "Describe a part of yourself that you regularly hide from close friends."
            2 -> "What is a 3am thought you've had recently but haven't said out loud?"
            3 -> "If you could tell someone in your family the raw truth about your academic stress, what would it sound like?"
            4 -> "When was the last time you were proud of yourself but felt awkward showing it?"
            5 -> "What does loneliness feel like to you on a Sunday evening?"
            6 -> "Tell me about a friendship drift that still lingers in your mind."
            7 -> "Write down a promise you want to make to yourself for the next two weeks."
            8 -> "What's an apologetic truth you wish you could send to an ex-partner or old friend?"
            9 -> "Do you perform a 'happy role' for your friends? What is the price of that role?"
            10 -> "If you could spend resources on bringing quiet calmness instead of visual attraction, what would it look like?"
            11 -> "How has your view of your partner shifted since reading their Day 1 letter?"
            12 -> "If you could change one choice you made in the last 12 months, what would it be?"
            13 -> "What are you hiding under the sentence: 'Yeah, I am totally fine'?"
            14 -> "Identify your current emotional boundaries. What limits have you chosen?"
            15 -> "What makes you feel most insecure when presenting your heart to others?"
            16 -> "What piece of art or music describes your current inner state?"
            17 -> "When did you first realize that your parents are just vulnerable human beings?"
            18 -> "What is the single line you wrote that you'd feel most exposed by if someone else read it?"
            19 -> "In what way are you currently standing in your own way?"
            20 -> "If our notes end tomorrow and we stay anonymous, what is the one thing you want me to remember about your voice?"
            21 -> "Reveal choice moment. Are you ready to see who was listening?"
            else -> "Take a deep breath and share whatever is resting in your mind tonight."
        }
    }

    private fun calculateCurrentStreak(entries: List<JournalEntry>, currentDay: Int): Int {
        if (entries.isEmpty()) return 0
        val writtenDays = entries.map { it.day }.toSet()
        var streak = 0
        val wroteToday = writtenDays.contains(currentDay)
        var testDay = if (wroteToday) currentDay else currentDay - 1
        while (testDay > 0 && writtenDays.contains(testDay)) {
            streak++
            testDay--
        }
        return streak
    }

    fun sendPartnerNudge(context: Context) {
        val now = System.currentTimeMillis()
        _uiState.update { 
            it.copy(
                lastNudgeTimeMillis = now
            ) 
        }
        android.widget.Toast.makeText(
            context,
            "Pulse nudge emitted! Your companion has been notified inside their app: 'Someone is still waiting to hear from you.'",
            android.widget.Toast.LENGTH_LONG
        ).show()
    }
}
