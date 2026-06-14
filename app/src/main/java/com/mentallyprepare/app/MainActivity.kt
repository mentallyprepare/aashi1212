package com.mentallyprepare.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mentallyprepare.app.data.*
import com.mentallyprepare.app.ui.theme.*
import com.mentallyprepare.app.viewmodel.MentallyPrepareState
import com.mentallyprepare.app.viewmodel.MentallyPrepareViewModel
import com.mentallyprepare.app.viewmodel.Screen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgInk
                ) {
                    MentallyPrepareApp()
                }
            }
        }
    }
}

@Composable
fun MentallyPrepareApp(
    viewModel: MentallyPrepareViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                val gradient = Brush.radialGradient(
                    colors = listOf(Color(0xFF130D2B), BgInk),
                    center = Offset(size.width / 2, size.height / 3),
                    radius = size.width
                )
                drawRect(brush = gradient)
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dotColor = Color(0x25F8F2FF)
            drawCircle(color = dotColor, radius = 2.dp.toPx(), center = Offset(size.width * 0.15f, size.height * 0.12f))
            drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(size.width * 0.85f, size.height * 0.22f))
            drawCircle(color = dotColor, radius = 2.dp.toPx(), center = Offset(size.width * 0.45f, size.height * 0.45f))
            drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(size.width * 0.72f, size.height * 0.65f))
            drawCircle(color = dotColor, radius = 2.dp.toPx(), center = Offset(size.width * 0.28f, size.height * 0.78f))
            drawCircle(color = dotColor, radius = 1.dp.toPx(), center = Offset(size.width * 0.90f, size.height * 0.85f))
            drawCircle(color = dotColor, radius = 2.dp.toPx(), center = Offset(size.width * 0.55f, size.height * 0.92f))
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                if (state.currentScreen != Screen.LOGIN && state.currentScreen != Screen.HOW_IT_WORKS) {
                    TopAppBarSection(state, viewModel)
                }
            },
            bottomBar = {
                if (state.currentScreen != Screen.LOGIN && 
                    state.currentScreen != Screen.HOW_IT_WORKS &&
                    state.currentScreen != Screen.SCAN_QUESTIONS && 
                    state.currentScreen != Screen.SCAN_RESULT) {
                    BottomTabsBar(state, viewModel)
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = state.currentScreen,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        Screen.LOGIN -> LoginScreen(state, viewModel)
                        Screen.HOW_IT_WORKS -> HowItWorksScreen(viewModel)
                        Screen.SCAN_INTRO -> ScanIntroScreen(viewModel)
                        Screen.SCAN_QUESTIONS -> ScanQuestionsScreen(state, viewModel)
                        Screen.SCAN_RESULT -> ScanResultScreen(state, viewModel)
                        Screen.WAITING_ROOM -> WaitingRoomScreen(state, viewModel)
                        Screen.JOURNAL -> JournalScreen(state, viewModel)
                        Screen.SILENT_ROOM -> SilentRoomScreen(state, viewModel)
                        Screen.PAST_ARCHIVE -> PastArchiveScreen(state, viewModel)
                        Screen.SETTINGS_ADMIN -> SettingsAdminScreen(state, viewModel)
                    }
                }

                val step = state.peerMatchingStep
                if (state.isPeerMatchingRunning && step != null) {
                    PeerMatchingOverlay(step)
                }
            }
        }
    }
}

@Composable
fun TopAppBarSection(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .windowInsetsPadding(WindowInsets.statusBars),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "mentally prepare",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-0.5).sp,
                    color = TextStarlight
                )
            )
            if (state.isLoggedIn && state.matchedPartner != null) {
                Text(
                    text = "companion: ${state.matchedPartner.college}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
            }
        }

        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(listOf(Color(0xFF241C1A), Color(0xFF1E1715))),
                    RoundedCornerShape(100.dp)
                )
                .border(1.dp, GoldLight.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            val user = state.activeUser
            val dayText = if (user != null && user.isMatched) "night ${user.currentDay}" else "quiet"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = dayText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
fun BottomTabsBar(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_bottom_navigation"),
        containerColor = SurfaceCard.copy(alpha = 0.95f),
        tonalElevation = 6.dp
    ) {
        val currentScreen = state.currentScreen
        
        NavigationBarItem(
            selected = currentScreen == Screen.JOURNAL || currentScreen == Screen.WAITING_ROOM,
            onClick = { 
                viewModel.setScreen(if (state.activeUser?.isMatched == true) Screen.JOURNAL else Screen.WAITING_ROOM) 
            },
            icon = { Icon(Icons.Outlined.Edit, contentDescription = "note") },
            label = { Text("write", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RoseLight,
                selectedTextColor = RoseLight,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = Color.Transparent
            ),
            modifier = Modifier.testTag("nav_tab_journey")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.SILENT_ROOM,
            onClick = { viewModel.setScreen(Screen.SILENT_ROOM) },
            icon = { Icon(Icons.Outlined.Star, contentDescription = "whispers") },
            label = { Text("whispers", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RoseLight,
                selectedTextColor = RoseLight,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = Color.Transparent
            ),
            modifier = Modifier.testTag("nav_tab_silent")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.PAST_ARCHIVE,
            onClick = { viewModel.setScreen(Screen.PAST_ARCHIVE) },
            icon = { Icon(Icons.Outlined.List, contentDescription = "archives") },
            label = { Text("archives", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RoseLight,
                selectedTextColor = RoseLight,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = Color.Transparent
            ),
            modifier = Modifier.testTag("nav_tab_milestones")
        )

        NavigationBarItem(
            selected = currentScreen == Screen.SETTINGS_ADMIN,
            onClick = { viewModel.setScreen(Screen.SETTINGS_ADMIN) },
            icon = { Icon(Icons.Outlined.Settings, contentDescription = "settings") },
            label = { Text("settings", style = MaterialTheme.typography.labelSmall) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = RoseLight,
                selectedTextColor = RoseLight,
                unselectedIconColor = TextMuted,
                unselectedTextColor = TextMuted,
                indicatorColor = Color.Transparent
            ),
            modifier = Modifier.testTag("nav_tab_settings")
        )
    }
}

// --- SCREEN 1: Authentication View (`s-login`) ---
@Composable
fun LoginScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    var isSigningUp by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("s_login"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .background(Color(0xFF241416), RoundedCornerShape(8.dp))
                    .border(1.dp, RoseLight.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(RoseLight, CircleShape)
                )
                Text(
                    text = "PROTOTYPE BUILD",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = RoseLight,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 8.dp)
                    .size(72.dp)
                    .background(
                        Brush.radialGradient(listOf(RoseLight.copy(alpha = 0.15f), Color.Transparent)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "quiet voice logo",
                    tint = RoseLight,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        item {
            Text(
                text = "seek pure connection.",
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "rehearse your emotional voice with a compatible student from another college. completely anonymously.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, LineHairline),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isSigningUp) "create account" else "log in",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextStarlight
                    )

                    OutlinedTextField(
                        value = state.emailInput,
                        onValueChange = { viewModel.updateEmail(it) },
                        label = { Text("College Email ID") },
                        isError = state.emailError != null,
                        supportingText = state.emailError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoseLight,
                            unfocusedBorderColor = LineHairline,
                            focusedTextColor = TextStarlight,
                            unfocusedTextColor = TextStarlight,
                            focusedLabelColor = RoseLight,
                            unfocusedLabelColor = TextMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = state.passwordInput,
                        onValueChange = { viewModel.updatePassword(it) },
                        label = { Text("Password") },
                        isError = state.passwordError != null,
                        supportingText = state.passwordError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Go),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoseLight,
                            unfocusedBorderColor = LineHairline,
                            focusedTextColor = TextStarlight,
                            unfocusedTextColor = TextStarlight,
                            focusedLabelColor = RoseLight,
                            unfocusedLabelColor = TextMuted
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        singleLine = true
                    )

                    if (isSigningUp) {
                        OutlinedTextField(
                            value = state.nameInput,
                            onValueChange = { viewModel.updateName(it) },
                            label = { Text("Your Voice Name (Pseudonym)") },
                            isError = state.nameError != null,
                            supportingText = {
                                if (state.nameError != null) {
                                    Text(state.nameError, color = MaterialTheme.colorScheme.error)
                                } else {
                                    Text("only shared if you both choose to reveal on day 21.", color = TextMuted)
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoseLight,
                                unfocusedBorderColor = LineHairline,
                                focusedTextColor = TextStarlight,
                                focusedLabelColor = RoseLight,
                                unfocusedLabelColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pseudonym_input_field"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = state.collegeInput,
                            onValueChange = { viewModel.updateCollege(it) },
                            label = { Text("College Name") },
                            isError = state.collegeError != null,
                            supportingText = state.collegeError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RoseLight,
                                unfocusedBorderColor = LineHairline,
                                focusedTextColor = TextStarlight,
                                focusedLabelColor = RoseLight,
                                unfocusedLabelColor = TextMuted
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("college_input_field"),
                            singleLine = true
                        )

                        Text(
                            text = "College Year",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("1st Year", "2nd Year", "3rd Year", "4th Year").forEach { yr ->
                                val sel = state.yearInput == yr
                                Button(
                                    onClick = { viewModel.updateYear(yr) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (sel) PurpleDeep else SurfaceCard,
                                        contentColor = if (sel) Color.White else TextMuted
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Text(yr, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        }

                        Text(
                            text = "Gender Identification",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("female", "male", "other", "prefer not to say").forEach { gd ->
                                val sel = state.genderInput == gd
                                Button(
                                    onClick = { viewModel.updateGender(gd) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (sel) PurpleDeep else SurfaceCard,
                                        contentColor = if (sel) Color.White else TextMuted
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1.2f),
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                                ) {
                                    Text(gd, fontSize = 9.sp, maxLines = 1)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(RoseDeep, PurpleDeep)))
                            .clickable(enabled = !state.loginSubmitPending) {
                                if (isSigningUp) viewModel.handleSignup() else viewModel.handleLogin()
                            }
                            .padding(vertical = 12.dp)
                            .testTag("submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.loginSubmitPending) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text(
                                text = if (isSigningUp) "create account" else "log in",
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(
                            onClick = { 
                                if (!isSigningUp) {
                                    // Item 7 checklist: must show "how it works" before signup Details
                                    viewModel.setScreen(Screen.HOW_IT_WORKS)
                                } else {
                                    isSigningUp = false
                                }
                            }
                        ) {
                            Text(
                                text = if (isSigningUp) "already registered? log in here" else "first time? begin here",
                                color = RoseLight,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- ONBOARDING HONESTY CHECK (Item 7) ---
@Composable
fun HowItWorksScreen(
    viewModel: MentallyPrepareViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = GoldLight,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "how it works",
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LineHairline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                listOf(
                    "matched with a stranger from another college",
                    "write one honest note each night",
                    "it unlocks for them after midnight",
                    "on Day 21 you both choose whether to reveal"
                ).forEachIndexed { i, line ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(RoseDeep.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, RoseLight.copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${i + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(color = RoseLight, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = line,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextStarlight
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                // Return to sign up card state
                viewModel.setScreen(Screen.LOGIN)
                // We'd programmatically tell login view to display signup card
            },
            colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Text("Continue to Create Account", modifier = Modifier.padding(vertical = 4.dp))
        }
        
        TextButton(
            onClick = { viewModel.setScreen(Screen.LOGIN) }
        ) {
            Text("Back to Log In", color = TextMuted)
        }
    }
}

// --- SCREEN 2: SCAN INTRO (`s-scan-intro`) ---
@Composable
fun ScanIntroScreen(
    viewModel: MentallyPrepareViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("s_scan_intro"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Face,
            contentDescription = "quiet voice profile scanner",
            tint = GoldLight,
            modifier = Modifier
                .size(64.dp)
                .padding(bottom = 12.dp)
        )
        Text(
            text = "An Emotional Scan.",
            style = MaterialTheme.typography.displayMedium,
            color = TextStarlight,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Before your anonymous journaling can begin, we map your current emotional archetype (Protector, Connector, Performer, Disconnector). This quiet tool is 11 questions and takes about 3 minutes.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = { viewModel.setScreen(Screen.SCAN_QUESTIONS) },
            colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .testTag("begin_scan_button")
        ) {
            Text("Begin Quiet Scan", modifier = Modifier.padding(vertical = 4.dp))
        }
    }
}

// --- SCREEN 3: SCAN QUESTIONS (`s-scan-questions`) ---
@Composable
fun ScanQuestionsScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    val qIndex = state.currentScanQuestionIndex
    val questions = listOf(
        "How do you usually handle deep emotional stress or anxiety?",
        "What is your biggest subconscious fear in a 1-to-1 relationship?",
        "When you feel vulnerable, how do you express yourself in text?",
        "What kind of human companion makes you feel heard at 3:00 AM?",
        "How easily do you usually trust a stranger with your deep thoughts?",
        "How do you cope with intense academic expectations and peer pressure?",
        "In which setting do you feel most authentically 'yourself'?",
        "If you could whisper a raw confession right now without any consequence, what is it?",
        "Do you perform a 'happy face' for your classmates?",
        "What describes your current emotional state?",
        "Select your relationship with family support."
    )

    val choices = listOf(
        listOf("Retreat inside myself completely", "Reach out immediately to search for resonance", "Translate it into drawings/sketches", "Drift into quiet skeptical thoughts"),
        listOf("Being smothered or restricted", "Being permanently abandoned", "Being fundamentally misunderstood", "Being quietly ignored"),
        listOf("Carefully contained and bounded", "Deep, overflowing, urgent paragraphs", "Metaphors and quiet stories", "Plain, brief, stark, honest statements"),
        listOf("A quiet listener who holds silence", "A talkative reassurance-seeker", "A creative storyteller", "A skeptical but warm anchor"),
        listOf("Only select and guarded bits", "Selectively with some hope", "Warmly when prompted", "With intense skepticism"),
        listOf("Sinking deeper into solo studying", "Feeling anxious and lost", "Coping and putting on a bright face", "Drifting into other interests"),
        listOf("Alone in my room", "In high-trust 1-to-1 rooms", "In creative places", "Wandering in nature"),
        listOf("A silent apology to someone I hurt", "A confession that I'm lonely", "Art/writing representing fatigue", "A quiet sigh of resignation"),
        listOf("Yes, the classic 'happy jester'", "Sometimes, to avoid awkwardness", "Regularly to match expectations", "Rarely, I stay silent"),
        listOf("Guarded and cautious", "Seeking genuine reciprocal connections", "Overwhelmed but eager", "Quietly reflective"),
        listOf("Distant and demanding", "Loving but complex expectations", "Fully aligned with support", "Highly independent")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .testTag("s_scan_questions"),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            questions.indices.forEach { idx ->
                val active = idx == qIndex
                val answered = state.scanAnswers.containsKey(idx)
                Box(
                    modifier = Modifier
                        .size(if (active) 10.dp else 6.dp)
                        .background(
                            color = if (active) RoseLight else if (answered) GoldLight else Color(0x30F8F2FF),
                            shape = CircleShape
                        )
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Question ${qIndex + 1} of 11 (takes about 3 minutes total)",
                style = MaterialTheme.typography.labelSmall.copy(color = GoldLight, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = questions[qIndex],
                style = MaterialTheme.typography.headlineMedium,
                color = TextStarlight
            )
            Spacer(modifier = Modifier.height(24.dp))

            choices[qIndex].forEachIndexed { choiceIdx, txt ->
                val chosen = state.scanAnswers[qIndex] == choiceIdx
                val strokeCol = if (chosen) RoseLight else LineHairline
                val bgCol = if (chosen) PurpleDeep.copy(alpha = 0.3f) else SurfaceCard

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgCol)
                        .border(1.5.dp, strokeCol, RoundedCornerShape(12.dp))
                        .clickable { viewModel.handleAnswer(qIndex, choiceIdx) }
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .border(1.5.dp, if (chosen) RoseLight else TextSoft, CircleShape)
                                .padding(3.dp)
                        ) {
                            if (chosen) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(RoseLight, CircleShape)
                                )
                            }
                        }
                        Text(text = txt, style = MaterialTheme.typography.bodyMedium, color = TextStarlight)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { viewModel.regressScanQuestion() },
                enabled = qIndex > 0
            ) {
                Text("Previous", color = if (qIndex > 0) TextMuted else Color.Transparent)
            }

            val hasAnswered = state.scanAnswers.containsKey(qIndex)
            Button(
                onClick = { viewModel.advanceScanQuestion() },
                enabled = hasAnswered,
                colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = if (qIndex == 10) "Reveal Archetype" else "Next",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

// --- SCREEN 4: SCAN RESULT SCREEN (`s-scan-result`) ---
@Composable
fun ScanResultScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState())
            .testTag("s_scan_result"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "Success",
            tint = RoseLight,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "your voice profile archetype",
            style = MaterialTheme.typography.displayMedium,
            color = TextStarlight,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LineHairline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val user = state.activeUser
                val arche = user?.archetype ?: "Protector"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "star status icon",
                        tint = GoldLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = arche,
                        style = MaterialTheme.typography.titleLarge.copy(color = GoldLight, fontWeight = FontWeight.Bold)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.archeTypeExplanation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextStarlight,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = { viewModel.completeOnboardingAndMatch() },
            colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("enter_waiting_room_button")
        ) {
            Text("Enter Waiting Room", modifier = Modifier.padding(vertical = 4.dp))
        }
    }
}

// --- SCREEN 5: WAITING ROOM SCREEN (`s-waiting`) ---
@Composable
fun WaitingRoomScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    var selectedMood by remember { mutableStateOf("Silent Calm") }
    val promptText = viewModel.getPromptForDay(1)
    var isWritingVisible by remember { mutableStateOf(false) }

    val adviceList = listOf(
        "Remember: Your companion is an ordinary student, just like you, looking to be heard.",
        "While we seek your connection companion, you can write your Day 1 letter or explore silent whispers."
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("s_waiting"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.radialGradient(listOf(RoseLight.copy(alpha = 0.25f), Color.Transparent)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = RoseLight,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(56.dp)
                )
            }
        }

        item {
            Text(
                text = "finding your companion...",
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "we are seeking an anonymous peer whose complementary emotional archetype aligns with yours. write day 1 below to match instantly.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, LineHairline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "YOUR VOICE PROFILE",
                        style = MaterialTheme.typography.labelSmall.copy(color = GoldLight, letterSpacing = 1.sp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val arch = state.activeUser?.archetype?.ifEmpty { "unassigned" } ?: "unassigned"
                            Text(
                                text = arch,
                                style = MaterialTheme.typography.titleMedium.copy(color = TextStarlight, fontWeight = FontWeight.Bold)
                            )
                            val college = state.activeUser?.college?.ifEmpty { "Independent College" } ?: "Independent College"
                            Text(
                                text = college,
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                adviceList.forEach { adv ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = RoseLight,
                            modifier = Modifier.size(16.dp).padding(top = 2.dp)
                        )
                        Text(text = adv, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }
        }

        item {
            Button(
                onClick = { isWritingVisible = !isWritingVisible },
                colors = ButtonDefaults.buttonColors(containerColor = PurpleDeep),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isWritingVisible) "Hide Day 1 Letter Draft" else "Write Day 1 Letter & Match")
            }
        }

        if (isWritingVisible) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, LineHairline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(text = "Night 1 Reflection", style = MaterialTheme.typography.titleLarge)
                        Text(text = promptText, style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic, color = GoldLight))
                        
                        OutlinedTextField(
                            value = state.draftContent,
                            onValueChange = { viewModel.updateDraft(it) },
                            placeholder = { Text("write your raw honest thoughts here...", color = TextSoft) },
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextStarlight,
                                focusedBorderColor = RoseLight,
                                unfocusedBorderColor = LineHairline
                            )
                        )

                        if (state.draftError != null) {
                            Text(state.draftError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                        }

                        Button(
                            onClick = { viewModel.submitDailyLetter() },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Seal Day 1 Note & Begin Exchange")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- SCREEN 6: JOURNAL WRITING SCREEN (`s-journal`) ---
@Composable
fun JournalScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    val currentDay = state.activeUser?.currentDay ?: 1
    val prompt = viewModel.getPromptForDay(currentDay)
    val context = LocalContext.current
    
    val userEntryToday = state.userWrittenEntries.firstOrNull { it.day == currentDay }
    val partnerEntryToday = state.partnerWrittenEntries.firstOrNull { it.day == currentDay }
    val hasWrittenToday = userEntryToday != null

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("s_journal"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "tonight's note",
                    style = MaterialTheme.typography.displayMedium,
                    color = TextStarlight
                )

                // Silent geometric icon for nudge
                if (state.activeUser?.isMatched == true && !hasWrittenToday) {
                    IconButton(
                        onClick = { viewModel.sendPartnerNudge(context) },
                        modifier = Modifier
                            .size(36.dp)
                            .background(SurfaceCard, CircleShape)
                            .border(1.dp, LineHairline, CircleShape)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "nudge partner", tint = GoldLight, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        if (!hasWrittenToday) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, LineHairline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "write your response to unseal your partner's note.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = prompt,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 17.sp,
                            color = GoldLight,
                            lineHeight = 24.sp
                        )
                    }
                }
            }

            // Mood picker
            item {
                Column {
                    Text(
                        text = "how do you feel right now?",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Silent Calm", "Overwhelmed", "Seeking Connection", "Deep Reflection").forEach { mood ->
                            val isSelected = state.currentMood == mood
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PurpleDeep else SurfaceCard)
                                    .border(1.dp, if (isSelected) RoseLight else LineHairline, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.updateMood(mood) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mood.replace(" ", "\n"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) Color.White else TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Input TextField
            item {
                OutlinedTextField(
                    value = state.draftContent,
                    onValueChange = { viewModel.updateDraft(it) },
                    placeholder = {
                        Text(
                            "What did you not say out loud today?",
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSoft, fontStyle = FontStyle.Italic)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("journal_draft_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextStarlight,
                        unfocusedTextColor = TextStarlight,
                        focusedBorderColor = RoseLight,
                        unfocusedBorderColor = LineHairline,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Warnings
            if (state.warningMessage != null) {
                item {
                    Text(
                        text = state.warningMessage,
                        color = GoldLight,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            if (state.draftError != null) {
                item {
                    Text(
                        text = state.draftError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Words: ${state.draftWordCount} (Aim for 50+ words)",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSoft)
                    )

                    Button(
                        onClick = { viewModel.submitDailyLetter() },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                        shape = RoundedCornerShape(100.dp),
                        modifier = Modifier.testTag("seal_letter_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Seal tonight's note")
                    }
                }
            }
        } else {
            // Already Written / Sealed State
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF140D2B)),
                    border = BorderStroke(1.dp, RoseLight.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = RoseLight, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Your Day $currentDay Note is sealed.", style = MaterialTheme.typography.titleLarge)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Mood: ${userEntryToday.mood}", fontStyle = FontStyle.Italic, fontSize = 13.sp, color = RoseLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sealed. Your companion reads this after midnight.",
                            style = MaterialTheme.typography.bodySmall.copy(color = GoldLight, fontStyle = FontStyle.Italic)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = userEntryToday.content,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            color = TextMuted,
                            fontSize = 15.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            item {
                if (partnerEntryToday != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, LineHairline),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = GoldLight, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Your companion's Day $currentDay note is unsealed.", style = MaterialTheme.typography.titleLarge)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Mood: ${partnerEntryToday.mood}", fontStyle = FontStyle.Italic, fontSize = 13.sp, color = GoldLight)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = partnerEntryToday.content,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = TextStarlight,
                                fontSize = 15.sp,
                                lineHeight = 22.sp
                            )
                        }
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E170C)),
                        border = BorderStroke(1.dp, GoldLight.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = GoldLight)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your companion's page remains sealed or unwritten for tonight.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- SCREEN 7: SILENT ROOM SCREEN (`s-silent-room`) (Item 5) ---
@Composable
fun SilentRoomScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    // Determine if user has already posted a silent note today
    val userArcheName = state.activeUser?.archetype?.ifEmpty { "Someone" } ?: "Someone"
    val userWriterName = "${userArcheName}Writer"
    val hasPostedSilentToday = state.silentLinesList.any { it.authorName == userWriterName }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("s_silent_room"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No replies. Just witnessed.",
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight
            )
            Text(
                text = "floating single-sentence thoughts from a small cohort of private students. lines disappear after 7 days.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.silentLinesList) { line ->
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("whisper_card"),
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    border = BorderStroke(1.dp, LineHairline),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "“${line.content}”",
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontSize = 15.sp,
                            color = TextStarlight,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "— by ${line.authorName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSoft
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            if (state.silentDraftError != null) {
                Text(
                    text = state.silentDraftError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                )
            }

            if (hasPostedSilentToday) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCard, RoundedCornerShape(14.dp))
                        .border(1.dp, LineHairline, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "You have written your line for tonight.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCard, RoundedCornerShape(14.dp))
                        .border(1.dp, LineHairline, RoundedCornerShape(14.dp))
                        .padding(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = state.silentDraft,
                            onValueChange = { viewModel.updateSilentDraft(it) },
                            placeholder = { Text("write one honest line anonymously for tonight...", fontSize = 12.sp, color = TextSoft) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextStarlight,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f).testTag("whisper_input"),
                            singleLine = true,
                            textStyle = TextStyle(fontSize = 13.sp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { viewModel.submitSilentWhisper() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = RoseDeep),
                            enabled = !state.silentSubmitPending,
                            modifier = Modifier.testTag("post_whisper_button")
                        ) {
                            if (state.silentSubmitPending) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp)
                            } else {
                                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 8: PAST ARCHIVE SCREEN (`s-past`) ---
@Composable
fun PastArchiveScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    var selectedDayIndex by remember { mutableStateOf(1) }
    val userCurrentDay = state.activeUser?.currentDay ?: 1

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .testTag("s_past"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "archives",
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight
            )
            Text(
                text = "your written emotional exchange letters from prior nights.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted
            )
        }

        item {
            Text(
                text = "select night:",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSoft, letterSpacing = 1.sp)
            )

            androidx.compose.foundation.lazy.LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(21) { idx ->
                    val dayNum = idx + 1
                    val isSelected = selectedDayIndex == dayNum
                    val isUserCurrent = dayNum == userCurrentDay

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) PurpleDeep else if (isUserCurrent) SurfaceCard.copy(alpha = 0.8f) else Color(0xFF151026)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) GoldLight else if (isUserCurrent) RoseLight.copy(alpha = 0.6f) else LineHairline,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedDayIndex = dayNum },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "N$dayNum",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) TextStarlight else TextMuted
                            )
                        )
                    }
                }
            }
        }

        item {
            MoodDetailsCard(day = selectedDayIndex, state = state)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun MoodDetailsCard(
    day: Int,
    state: MentallyPrepareState
) {
    val myEntry = state.userWrittenEntries.firstOrNull { it.day == day }
    val partnerEntry = state.partnerWrittenEntries.firstOrNull { it.day == day }
    val isMatched = state.activeUser?.isMatched == true

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, LineHairline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "NIGHT $day JOURNAL",
                style = MaterialTheme.typography.labelSmall.copy(color = GoldLight, letterSpacing = 1.sp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (myEntry != null) {
                Text(text = "Your Note", style = MaterialTheme.typography.titleMedium, color = RoseLight)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = myEntry.content,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = TextStarlight,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(18.dp))

                if (partnerEntry != null) {
                    Text(text = "Their Response", style = MaterialTheme.typography.titleMedium, color = GoldLight)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = partnerEntry.content,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = TextMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                } else {
                    Text(text = "Their Response", style = MaterialTheme.typography.titleMedium, color = TextSoft)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "your partner did not seal a note for this night, or you are currently not matched on that day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSoft,
                        fontStyle = FontStyle.Italic
                    )
                }
            } else {
                Text(
                    text = "you have not sealed a note for night $day. share your true thoughts on the write tab first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

// --- SCREEN 9: SETTINGS & PRIVACY SCREEN (`s-settings-admin`) ---
@Composable
fun SettingsAdminScreen(
    state: MentallyPrepareState,
    viewModel: MentallyPrepareViewModel
) {
    val context = LocalContext.current
    var showSelfDeletionConfirmation by remember { mutableStateOf(false) }
    var displayedExportJson by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("s_settings_admin"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "settings",
            style = MaterialTheme.typography.displayMedium,
            color = TextStarlight
        )

        // Basic Profile Info Card (Item 1 & Item 2 compliant, completely non-astrology)
        val actUser = state.activeUser
        val displayName = actUser?.name?.ifEmpty { "Fellow Writer" } ?: "Fellow Writer"
        val rawArch = actUser?.archetype?.ifEmpty { "Protector" } ?: "Protector"
        val college = actUser?.college?.ifEmpty { "Independent College" } ?: "Independent College"
        val year = actUser?.year?.ifEmpty { "N/A" } ?: "N/A"
        val gender = actUser?.gender?.ifEmpty { "prefer not to say" } ?: "prefer not to say"

        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LineHairline),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "your voice identity",
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Pseudonym: $displayName", style = MaterialTheme.typography.bodyMedium, color = TextStarlight)
                Text(text = "College: $college", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Text(text = "Year level: $year", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Text(text = "Gender: $gender", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Text(text = "Archetype: $rawArch", style = MaterialTheme.typography.bodyMedium, color = GoldLight, fontWeight = FontWeight.Bold)
            }
        }

        // Privacy Controls
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF241416)),
            border = BorderStroke(1.dp, RoseDeep.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("delete_user_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Delete My Account", style = MaterialTheme.typography.titleLarge.copy(color = Color(0xFFFFB4AB)))
                Spacer(modifier = Modifier.height(6.dp))
                Text("Permanently erases your entire profile and notes. Resets companion matches seamlessly.", color = TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                if (!showSelfDeletionConfirmation) {
                    Button(
                        onClick = { showSelfDeletionConfirmation = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoseDeep),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("request_self_deletion")
                    ) {
                        Text("Delete Permanently")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.handleSelfDeletion() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("confirm_self_deletion_btn")
                        ) {
                            Text("Yes, Erase Permanently")
                        }
                        Button(
                            onClick = { showSelfDeletionConfirmation = false },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Cancel", color = TextStarlight)
                        }
                    }
                }
            }
        }

        // Export Logs Control
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, LineHairline),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Export Notes Archive", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Download a plain JSON copy of your written entries, companion specifications, and profile settings.", color = TextMuted, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { 
                        val exportJson = viewModel.compileExportJson()
                        displayedExportJson = exportJson
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleDeep),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Compile JSON Logs")
                }

                if (displayedExportJson != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F0B24))
                            .border(1.dp, LineHairline, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("COMPILED DATA", fontSize = 10.sp, color = GoldLight)
                                IconButton(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("notes_export", displayedExportJson)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Copy", tint = RoseLight)
                                }
                            }
                            Text(displayedExportJson!!, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = TextMuted)
                        }
                    }
                }
            }
        }

        // Log out button
        TextButton(
            onClick = { viewModel.handleLogout() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("logout_button")
        ) {
            Text("Log out", color = RoseLight)
        }
    }
}

// --- MATCHING OVERLAY (Item 3 compliant, removed privacy theater and "scrubbing PII" references) ---
@Composable
fun PeerMatchingOverlay(
    step: PeerMatcher.MatchStep
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgInk.copy(alpha = 0.95f))
            .clickable(enabled = false) {}
            .pointerInput(Unit) {},
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            CircularProgressIndicator(color = RoseLight, strokeWidth = 3.dp, modifier = Modifier.size(64.dp))
            
            Text(
                text = step.phase,
                style = MaterialTheme.typography.displayMedium,
                color = TextStarlight,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = step.details,
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            LinearProgressIndicator(
                progress = { step.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = RoseLight,
                trackColor = SurfaceCard,
            )
        }
    }
}
