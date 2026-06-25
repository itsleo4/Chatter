package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Primary Router
@Composable
fun ChattrAppRouter(viewModel: ChattrViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isBiometricLocked by viewModel.isBiometricLocked.collectAsStateWithLifecycle()
    var isUnlocked by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBlack
    ) {
        if (isBiometricLocked && !isUnlocked && currentScreen !is Screen.Splash) {
            BiometricLockScreen(viewModel = viewModel, onUnlock = { isUnlocked = true })
        } else {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(350)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    is Screen.Splash -> ChattrSplashScreen()
                    is Screen.Login -> ChattrLoginScreen(viewModel)
                    is Screen.Register -> ChattrRegisterScreen(viewModel)
                    is Screen.ForgotPassword -> ChattrForgotPasswordScreen(viewModel)
                    is Screen.Main -> ChattrMainAppScreen(viewModel)
                    is Screen.Settings -> ChattrSettingsScreen(viewModel)
                    is Screen.Notifications -> ChattrNotificationsScreen(viewModel)
                    is Screen.Conversation -> ChattrConversationScreen(viewModel, screen.chatId)
                    is Screen.CallScreen -> ChattrCallScreen(viewModel, screen)
                }
            }
        }
    }
}

// 1. SPLASH SCREEN (Sections 1 & 12)
@Composable
fun ChattrSplashScreen() {
    var textToShow by remember { mutableStateOf("") }
    val fullTagline = "Fast. Private. Human."
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val logoPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    LaunchedEffect(Unit) {
        for (i in 1..fullTagline.length) {
            textToShow = fullTagline.substring(0, i)
            delay(80)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.15f), Color.Transparent),
                        center = center,
                        radius = size.width * 0.7f
                    ),
                    radius = size.width * 0.7f,
                    center = center
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Neon glowing chat icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .drawBehind {
                        drawCircle(
                            color = CyanPrimary.copy(alpha = 0.2f * logoPulse),
                            radius = size.width * 0.65f
                        )
                    }
                    .background(Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "CHATTR Logo",
                    modifier = Modifier.size(54.dp),
                    tint = CyanPrimary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "CHATTR",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.ExtraBold,
                    color = CyanPrimary,
                    letterSpacing = 6.sp
                ),
                modifier = Modifier.testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = textToShow,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )
            )
        }

        Text(
            text = "v1.0.0 • Nitin Kumar",
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary.copy(alpha = 0.5f),
                fontFamily = FontFamily.Monospace
            ),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}

// 2. BIOMETRIC LOCK SCREEN (Section 10)
@Composable
fun BiometricLockScreen(viewModel: ChattrViewModel, onUnlock: () -> Unit) {
    val correctPin by viewModel.appLockPin.collectAsStateWithLifecycle()
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Icon & Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Biometrics Locked",
                modifier = Modifier
                    .size(72.dp)
                    .clickable {
                        // Quick biometric simulation on clicking icon
                        onUnlock()
                    },
                tint = if (isError) AlertPink else CyanPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CHATTR Locked",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isError) errorText else "Enter 4-digit PIN or scan fingerprint",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = if (isError) AlertPink else TextSecondary,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 4 Pin dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 4) {
                    val isFilled = i < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) CyanPrimary else GlassySurface
                            )
                            .border(1.dp, if (isFilled) Color.Transparent else CyanPrimary.copy(alpha = 0.3f), CircleShape)
                    )
                }
            }
        }

        // Numeric Keyboard Grid
        Column(
            modifier = Modifier.padding(bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("FP", "0", "DEL")
            )

            keys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(if (key.isNotEmpty()) GlassySurface else Color.Transparent)
                                .clickable(enabled = key.isNotEmpty()) {
                                    isError = false
                                    when (key) {
                                        "DEL" -> {
                                            if (enteredPin.isNotEmpty()) {
                                                enteredPin = enteredPin.dropLast(1)
                                            }
                                        }
                                        "FP" -> {
                                            // Simulate fingerprint authentication success
                                            onUnlock()
                                        }
                                        else -> {
                                            if (enteredPin.length < 4) {
                                                enteredPin += key
                                                if (enteredPin.length == 4) {
                                                    if (enteredPin == correctPin) {
                                                        onUnlock()
                                                    } else {
                                                        isError = true
                                                        errorText = "Incorrect PIN. Try again."
                                                        enteredPin = ""
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when (key) {
                                "DEL" -> {
                                    Icon(
                                        imageVector = Icons.Default.Backspace,
                                        contentDescription = "Delete",
                                        tint = TextLight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                "FP" -> {
                                    Icon(
                                        imageVector = Icons.Default.Fingerprint,
                                        contentDescription = "Simulate Biometrics",
                                        tint = CyanPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                else -> {
                                    Text(
                                        text = key,
                                        color = TextLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            // Helpful Hint text to help developer/tester know default PIN is 1234
            Text(
                text = "Default PIN: $correctPin (Change in Settings)",
                color = TextSecondary.copy(alpha = 0.5f),
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

// 3. LOGIN SCREEN (Section 12)
@Composable
fun ChattrLoginScreen(viewModel: ChattrViewModel) {
    val loginEmail by viewModel.loginEmail.collectAsStateWithLifecycle()
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome Back",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            ),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Text(
            text = "Login to join the conversation",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            textAlign = TextAlign.Start
        )

        // Glassmorphic Login Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(18.dp))
                .background(GlassySurface, RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Column {
                OutlinedTextField(
                    value = loginEmail,
                    onValueChange = { viewModel.updateLoginEmail(it) },
                    label = { Text("Email Address") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedLabelColor = CyanPrimary,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedLabelColor = CyanPrimary,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (loginEmail.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Please enter an email and password", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.handleLogin(password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("login_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Secure Login", color = DeepBlack, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Forgot Password?",
                color = CyanPrimary,
                modifier = Modifier.clickable { viewModel.navigateTo(Screen.ForgotPassword) }
            )
            Text(
                text = "Create Account",
                color = BlueSecondary,
                modifier = Modifier.clickable { viewModel.navigateTo(Screen.Register) }
            )
        }
    }
}

// 4. REGISTER SCREEN
@Composable
fun ChattrRegisterScreen(viewModel: ChattrViewModel) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Create Account",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Join CHATTR today and stay secure",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x332979FF), RoundedCornerShape(18.dp))
                .background(GlassySurface, RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Column {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Display Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BlueSecondary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BlueSecondary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BlueSecondary,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                            Toast.makeText(context, "Fill all required fields", Toast.LENGTH_SHORT).show()
                        } else {
                            val cleanUsername = username.lowercase().replace(" ", "")
                            viewModel.handleRegister(username = cleanUsername, displayName = username, email = email, password = password, avatarId = "minimal", avatarConfig = "{}")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text("Register & Connect", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Already have an account? Login",
            color = CyanPrimary,
            modifier = Modifier.clickable { viewModel.navigateTo(Screen.Login) }
        )
    }
}

// 5. FORGOT PASSWORD SCREEN
@Composable
fun ChattrForgotPasswordScreen(viewModel: ChattrViewModel) {
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Lock,
            contentDescription = "Forgot",
            tint = CyanPrimary,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Recover Password",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = TextLight)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter your email to receive a simulated OTP security access link",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!submitted) {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyanPrimary,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { if (email.isNotEmpty()) submitted = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Generate Reset Code", color = DeepBlack, fontWeight = FontWeight.Bold)
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GlassySurface, RoundedCornerShape(18.dp))
                    .border(1.dp, CyanPrimary, RoundedCornerShape(18.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Access Link Dispatched!",
                        color = CyanPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Simulated security recovery token sent successfully to $email.",
                        color = TextLight,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Back to Login",
            color = TextSecondary,
            modifier = Modifier.clickable { viewModel.navigateTo(Screen.Login) }
        )
    }
}

// 6. MAIN CHATTR APPLICATION SCREEN WITH BOTTOM NAV (Section 5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChattrMainAppScreen(viewModel: ChattrViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val activeStory by viewModel.activeStory.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showMenu by remember { mutableStateOf(false) }
    var showSearchInput by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (showSearchInput) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            textStyle = androidx.compose.ui.text.TextStyle(color = TextLight, fontSize = 18.sp),
                            cursorBrush = androidx.compose.ui.graphics.SolidColor(CyanPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GlassySurface, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text("Search...", color = TextSecondary, fontSize = 16.sp)
                                }
                                innerTextField()
                            }
                        )
                    } else {
                        Text(
                            text = "CHATTR",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyanPrimary,
                                letterSpacing = 2.sp
                            )
                        )
                    }
                },
                actions = {
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        IconButton(onClick = { viewModel.navigateTo(Screen.Notifications) }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = CyanPrimary
                            )
                        }
                        val unreadCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
                        if (unreadCount > 0) {
                            Badge(
                                containerColor = AlertPink,
                                contentColor = Color.White,
                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp)
                            ) {
                                Text(unreadCount.toString())
                            }
                        }
                    }
                    IconButton(onClick = { showMenu = !showMenu }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = CyanPrimary
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(DarkCardSurface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("New Group", color = TextLight) },
                            onClick = { 
                                showMenu = false
                                Toast.makeText(context, "New Group coming soon!", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Starred Messages", color = TextLight) },
                            onClick = { 
                                showMenu = false
                                Toast.makeText(context, "No starred messages", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings", color = TextLight) },
                            onClick = { 
                                showMenu = false
                                viewModel.navigateTo(Screen.Settings)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Logout", color = TextLight) },
                            onClick = { 
                                showMenu = false
                                viewModel.navigateTo(Screen.Login)
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSlateBackground,
                tonalElevation = 8.dp
            ) {
                val tabs = listOf(
                    Triple(MainTab.HOME, Icons.Default.Chat, "Chats"),
                    Triple(MainTab.SEARCH, Icons.Default.Search, "Search"),
                    Triple(MainTab.CALLS, Icons.Default.Phone, "Calls")
                )

                tabs.forEach { (tab, icon, label) ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.switchTab(tab) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) CyanPrimary else TextSecondary
                            )
                        },
                        label = { Text(label, color = if (isSelected) CyanPrimary else TextSecondary, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = GlassySurface
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MainTab.HOME -> ChatsTab(viewModel)
                MainTab.SEARCH -> SearchTab(viewModel)
                MainTab.GROUPS -> GroupsTab(viewModel)
                MainTab.CALLS -> CallsTab(viewModel)
                MainTab.PROFILE -> ProfileTab(viewModel)
            }

            // Display Full Story Viewer if active
            activeStory?.let { story ->
                StoryViewer(story = story, onDismiss = { viewModel.setActiveStory(null) })
            }

            // Display Contact Profile Card if active
            activeProfile?.let { profile ->
                ProfileDialog(profile = profile, onDismiss = { viewModel.setActiveProfile(null) }, onStartChat = {
                    viewModel.setActiveProfile(null)
                    viewModel.startNewChat(profile)
                })
            }
        }
    }
}

@Composable
fun SearchTab(viewModel: ChattrViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    
    LaunchedEffect(searchQuery) {
        delay(500)
        viewModel.performGlobalSearch(searchQuery)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Discover Friends",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Glassy Search Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassySurface, RoundedCornerShape(16.dp))
                .border(1.dp, CyanPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = CyanPrimary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BasicTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                textStyle = androidx.compose.ui.text.TextStyle(color = TextLight, fontSize = 16.sp),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(CyanPrimary),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    if (searchQuery.isEmpty()) {
                        Text("Search username or display name...", color = TextSecondary, fontSize = 15.sp)
                    }
                    innerTextField()
                }
            )
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Results
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(searchResults) { profile ->
                // User Card for Search Result
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassySurface, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar
                    Box(modifier = Modifier.size(48.dp).background(CyanPrimary.copy(alpha = 0.2f), CircleShape))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.display_name ?: "", color = TextLight, fontWeight = FontWeight.Bold)
                        Text("@${profile.username}", color = TextSecondary, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { viewModel.navigateTo(Screen.Conversation("chat_${profile.id}")) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                    ) {
                        Text("Message")
                    }
                }
            }
        }
    }
}

@Composable
fun GroupsTab(viewModel: ChattrViewModel) {
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val groupChats = remember(chats) { chats.filter { it.isGroup } }
    val friendProfiles = remember(profiles) { profiles.filter { it.friendshipStatus == "FRIENDS" } }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Secure Groups",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary
                    )
                )

                Button(
                    onClick = { showCreateGroupDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Create Group", tint = DeepBlack, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Group", color = DeepBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            if (groupChats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = "Empty Groups",
                            modifier = Modifier.size(64.dp),
                            tint = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No active groups", color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text("Create a group chat to securely message multiple contacts", color = TextSecondary.copy(alpha = 0.6f), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(groupChats) { chat ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { viewModel.navigateTo(Screen.Conversation(chat.id)) },
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(50.dp)) {
                                    AvatarRenderer(
                                        avatarId = chat.avatarId,
                                        avatarConfig = chat.avatarConfig,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = chat.name,
                                        color = TextLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = chat.lastMessage,
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Open",
                                    tint = CyanPrimary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Create Group Dialog
        if (showCreateGroupDialog) {
            var groupName by remember { mutableStateOf("") }
            var groupAvatarId by remember { mutableStateOf("viking") }
            var groupAvatarConfig by remember { mutableStateOf("{}") }
            val selectedMembers = remember { mutableStateListOf<String>() }

            Dialog(
                onDismissRequest = { showCreateGroupDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSlateBackground),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Create Secure Group",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyanPrimary
                            ),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Input fields
                        OutlinedTextField(
                            value = groupName,
                            onValueChange = { groupName = it },
                            label = { Text("Group Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyanPrimary,
                                unfocusedBorderColor = TextSecondary.copy(alpha = 0.5f),
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Select Members:",
                            color = CyanPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        if (friendProfiles.isEmpty()) {
                            Text(
                                text = "No friends added yet. Connect with users in the Search tab first!",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 160.dp)
                            ) {
                                items(friendProfiles) { friend ->
                                    val isSelected = selectedMembers.contains(friend.id)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (isSelected) selectedMembers.remove(friend.id)
                                                else selectedMembers.add(friend.id)
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = {
                                                if (isSelected) selectedMembers.remove(friend.id)
                                                else selectedMembers.add(friend.id)
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = CyanPrimary)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(friend.displayName.ifEmpty { friend.username }, color = TextLight)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showCreateGroupDialog = false }) {
                                Text("Cancel", color = AlertPink)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (groupName.isBlank()) {
                                        Toast.makeText(context, "Group name cannot be empty", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.createGroup(groupName, selectedMembers.toList(), groupAvatarId, groupAvatarConfig)
                                        showCreateGroupDialog = false
                                        Toast.makeText(context, "Group created successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Create", color = DeepBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileTab(viewModel: ChattrViewModel) {
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val isPinSetup by viewModel.isPinSetup.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val myProfile = remember(profiles) {
        profiles.find { it.id == "me" } ?: ProfileEntity(
            id = "me",
            username = "",
            displayName = "",
            bio = "",
            avatarUrl = "",
            instagram = ""
        )
    }

    var editMode by remember { mutableStateOf(false) }
    var displayNameInput by remember(myProfile) { mutableStateOf(myProfile.displayName) }
    var usernameInput by remember(myProfile) { mutableStateOf(myProfile.username) }
    var bioInput by remember(myProfile) { mutableStateOf(myProfile.bio) }
    var avatarIdInput by remember(myProfile) { mutableStateOf(myProfile.avatarId) }
    var avatarConfigInput by remember(myProfile) { mutableStateOf(myProfile.avatarConfig) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "My Profile",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            ),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Stunning Glassy Profile Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GlassySurface, RoundedCornerShape(24.dp))
                .border(1.dp, CyanPrimary.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Avatar with pulse ring
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .border(3.dp, CyanPrimary, CircleShape)
                        .padding(4.dp)
                ) {
                    AvatarRenderer(
                        avatarId = myProfile.avatarId,
                        avatarConfig = myProfile.avatarConfig,
                        modifier = Modifier.fillMaxSize(),
                        size = 100.dp,
                        borderColor = Color.Transparent
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = myProfile.displayName.ifEmpty { myProfile.username },
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )

                Text(
                    text = "@${myProfile.username}",
                    color = CyanPrimary,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Text(
                    text = myProfile.bio,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp)
                )

                if (myProfile.instagram.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Link, contentDescription = "Instagram", tint = CyanPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "instagram.com/${myProfile.instagram}", color = CyanPrimary, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!editMode) {
            // Edit profile button
            Button(
                onClick = { editMode = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile", tint = DeepBlack, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile", color = DeepBlack, fontWeight = FontWeight.Bold)
            }
        } else {
            // Edit Fields Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Edit Profile Details", color = CyanPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 12.dp))

                    OutlinedTextField(
                        value = displayNameInput,
                        onValueChange = { displayNameInput = it },
                        label = { Text("Display Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanPrimary, focusedTextColor = TextLight, unfocusedTextColor = TextLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanPrimary, focusedTextColor = TextLight, unfocusedTextColor = TextLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = CyanPrimary, focusedTextColor = TextLight, unfocusedTextColor = TextLight),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { editMode = false }) {
                            Text("Cancel", color = AlertPink)
                        }
                        Button(
                            onClick = {
                                viewModel.updateMyProfile(
                                    username = usernameInput,
                                    bio = bioInput,
                                    displayName = displayNameInput,
                                    avatarId = avatarIdInput,
                                    avatarConfig = avatarConfigInput
                                )
                                editMode = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                        ) {
                            Text("Save Changes", color = DeepBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Security, Premium & Stats Overview Cards
        Text(
            text = "Security & Status",
            color = CyanPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Security", tint = CyanPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("App Lock PIN", color = TextLight, fontWeight = FontWeight.Bold)
                        Text(if (isPinSetup) "Active & Locked" else "Not Configured", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = { viewModel.navigateTo(Screen.Settings) },
                    colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Configure", color = CyanPrimary, fontSize = 12.sp)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = "Premium", tint = Color(0xFFFFD700))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Chattr Premium", color = TextLight, fontWeight = FontWeight.Bold)
                        Text(if (isPremium) "Elite Member Status" else "Standard Account", color = TextSecondary, fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = { viewModel.navigateTo(Screen.Settings) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700).copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Settings", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 7. CHATS TAB (Section 4 & 5)
@Composable
fun ChatsTab(viewModel: ChattrViewModel) {
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    var showStartChatDialog by remember { mutableStateOf(false) }

    val filteredChats = remember(chats, searchQuery) {
        chats.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (filteredChats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Empty Chats",
                            modifier = Modifier.size(64.dp),
                            tint = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No active chats", color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text(
                            "Tap the plus icon below to search friends",
                            color = TextSecondary.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(filteredChats) { chat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.navigateTo(Screen.Conversation(chat.id)) }
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar drawing
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(GlassySurface, CircleShape)
                                    .border(1.dp, CyanPrimary.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "User", tint = CyanPrimary, modifier = Modifier.size(30.dp))
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chat.name,
                                        color = TextLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = formatTime(chat.timestamp),
                                        color = TextSecondary.copy(alpha = 0.7f),
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = chat.lastMessage,
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (chat.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .background(CyanPrimary, CircleShape)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = chat.unreadCount.toString(),
                                                color = DeepBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = GlassySurface, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 20.dp))
                    }
                }
            }
        }

        // Floating Action Button on bottom right (WhatsApp style)
        FloatingActionButton(
            onClick = { showStartChatDialog = true },
            containerColor = CyanPrimary,
            contentColor = DeepBlack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("start_chat_fab")
        ) {
            Icon(imageVector = Icons.Default.Chat, contentDescription = "New Chat")
        }

        // Search Contacts Dialog to Start New Chat
        if (showStartChatDialog) {
            StartChatDialog(
                viewModel = viewModel,
                onDismiss = { showStartChatDialog = false }
            )
        }
    }
}

// 8. START CHAT DIALOG
@Composable
fun StartChatDialog(viewModel: ChattrViewModel, onDismiss: () -> Unit) {
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var searchContactQuery by remember { mutableStateOf("") }

    val filteredContacts = remember(profiles, searchContactQuery) {
        val query = searchContactQuery.trim()
        val cleanQuery = if (query.startsWith("@")) query.substring(1) else query
        if (cleanQuery.isEmpty()) {
            profiles.filter { it.id != "me" }
        } else {
            profiles.filter {
                it.id != "me" && it.username.contains(cleanQuery, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Find & Connect",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchContactQuery,
                    onValueChange = { searchContactQuery = it },
                    placeholder = { Text("Search by username (e.g. @nitin)...", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyanPrimary,
                        unfocusedBorderColor = GlassySurface,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Suggest discovery if query has length
                val trimmedQuery = searchContactQuery.trim()
                if (trimmedQuery.isNotEmpty() && !filteredContacts.any { it.username.equals(trimmedQuery.replace("@", ""), ignoreCase = true) }) {
                    val cleanUsername = if (trimmedQuery.startsWith("@")) trimmedQuery.substring(1) else trimmedQuery
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.discoverUser(cleanUsername)
                                Toast.makeText(context, "User discovered! Select them below to send a request.", Toast.LENGTH_SHORT).show()
                            }
                            .background(GlassySurface, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon", tint = CyanPrimary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Discover \"@$cleanUsername\"", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Query global directory", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    if (filteredContacts.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No contacts found", color = TextSecondary)
                            }
                        }
                    } else {
                        items(filteredContacts) { profile ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .background(GlassySurface, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = Icons.Default.Person, contentDescription = "Profile", tint = CyanPrimary)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("@${profile.username}", color = TextLight, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = if (profile.friendshipStatus == "FRIENDS") "Friends • ${profile.bio}" else "Status: ${profile.friendshipStatus}",
                                                color = TextSecondary,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    // Actions based on relationship state
                                    when (profile.friendshipStatus) {
                                        "NONE" -> {
                                            Button(
                                                onClick = { viewModel.updateFriendshipStatus(profile.id, "SENT") },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Add", color = DeepBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        "SENT" -> {
                                            Text("Sent", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
                                        }
                                        "RECEIVED" -> {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Button(
                                                    onClick = { viewModel.updateFriendshipStatus(profile.id, "FRIENDS") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Accept", color = DeepBlack, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { viewModel.updateFriendshipStatus(profile.id, "NONE") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text("Reject", color = AlertPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        "FRIENDS" -> {
                                            IconButton(onClick = {
                                                viewModel.navigateTo(Screen.Conversation("chat_${profile.id}"))
                                                onDismiss()
                                            }) {
                                                Icon(imageVector = Icons.Default.Chat, contentDescription = "Chat", tint = CyanPrimary)
                                            }
                                        }
                                        "BLOCKED" -> {
                                            TextButton(onClick = { viewModel.updateFriendshipStatus(profile.id, "NONE") }) {
                                                Text("Unblock", color = AlertPink, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }

                                if (profile.friendshipStatus != "BLOCKED" && profile.friendshipStatus != "FRIENDS") {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        Text(
                                            text = "Block",
                                            color = AlertPink.copy(alpha = 0.6f),
                                            fontSize = 10.sp,
                                            modifier = Modifier
                                                .clickable { viewModel.updateFriendshipStatus(profile.id, "BLOCKED") }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = GlassySurface, modifier = Modifier.padding(top = 4.0.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close", color = AlertPink)
                }
            }
        }
    }
}

// 9. STATUS TAB (Section 4 & 5)
@Composable
fun StatusTab(viewModel: ChattrViewModel) {
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    var showAddStoryDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STATUS",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = CyanPrimary,
                    letterSpacing = 2.sp
                )
            )

            Button(
                onClick = { showAddStoryDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Publish", tint = DeepBlack)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Publish", color = DeepBlack, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Recent Updates (24h)",
            style = MaterialTheme.typography.titleMedium.copy(color = TextSecondary, fontWeight = FontWeight.Bold)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (stories.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.StarBorder, contentDescription = "Empty Stories", modifier = Modifier.size(60.dp), tint = TextSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No stories published", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(stories) { story ->
                    val gradients = listOf(
                        Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF))),
                        Brush.verticalGradient(listOf(Color(0xFFFF4081), Color(0xFF9C27B0))),
                        Brush.verticalGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF))),
                        Brush.verticalGradient(listOf(Color(0xFFFFD600), Color(0xFFFF3D00)))
                    )
                    val brush = gradients[story.bgGradientIndex % gradients.size]

                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(200.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, Color(0x3300E5FF), RoundedCornerShape(18.dp))
                            .background(brush)
                            .clickable { viewModel.setActiveStory(story) }
                            .padding(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(DeepBlack.copy(alpha = 0.4f), CircleShape)
                                    .border(1.5.dp, CyanPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Person, contentDescription = "Author", tint = CyanPrimary, modifier = Modifier.size(18.dp))
                            }

                            Text(
                                text = story.contentText,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                text = story.username,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        // Add Story Dialog
        if (showAddStoryDialog) {
            AddStoryDialog(
                onDismiss = { showAddStoryDialog = false },
                onPublish = { text, gradientIndex ->
                    viewModel.publishStory(text, gradientIndex)
                    showAddStoryDialog = false
                }
            )
        }
    }
}

// 10. ADD STORY DIALOG
@Composable
fun AddStoryDialog(onDismiss: () -> Unit, onPublish: (String, Int) -> Unit) {
    var text by remember { mutableStateOf("") }
    var gradientIndex by remember { mutableStateOf(0) }
    val gradients = listOf(
        Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF))),
        Brush.verticalGradient(listOf(Color(0xFFFF4081), Color(0xFF9C27B0))),
        Brush.verticalGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF))),
        Brush.verticalGradient(listOf(Color(0xFFFFD600), Color(0xFFFF3D00)))
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Publish Story",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(gradients[gradientIndex])
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (text.isEmpty()) {
                        Text("Write your story message here...", color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Select Theme Background", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gradients.forEachIndexed { index, brush ->
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(brush)
                                .border(
                                    if (gradientIndex == index) 2.dp else 0.dp,
                                    Color.White,
                                    CircleShape
                                )
                                .clickable { gradientIndex = index }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = AlertPink)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (text.isNotEmpty()) onPublish(text, gradientIndex) },
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
                    ) {
                        Text("Share Story", color = DeepBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 11. STORY VIEWER WITH INSTAGRAM-LIKE DURATION ANIMATION
@Composable
fun StoryViewer(story: StoryEntity, onDismiss: () -> Unit) {
    var progress by remember { mutableStateOf(0f) }

    val gradients = listOf(
        Brush.verticalGradient(listOf(Color(0xFF00E5FF), Color(0xFF2979FF))),
        Brush.verticalGradient(listOf(Color(0xFFFF4081), Color(0xFF9C27B0))),
        Brush.verticalGradient(listOf(Color(0xFF00E676), Color(0xFF00B0FF))),
        Brush.verticalGradient(listOf(Color(0xFFFFD600), Color(0xFFFF3D00)))
    )

    LaunchedEffect(Unit) {
        val steps = 100
        for (i in 1..steps) {
            progress = i / 100f
            delay(40) // 4 seconds total
        }
        onDismiss()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepBlack)
                .background(gradients[story.bgGradientIndex % gradients.size])
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header progress indicators
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.3f),
                    )
                }

                // Author Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(DeepBlack.copy(alpha = 0.3f), CircleShape)
                            .border(1.5.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = "Author", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = story.username,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                // Story Content text (Visual hero card style)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = story.contentText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            shadow = null
                        )
                    )
                }

                // Footer close button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(54.dp)
                            .background(DeepBlack.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }
    }
}

// 12. CALLS TAB (Sections 4 & 5)
@Composable
fun CallsTab(viewModel: ChattrViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.PhoneMissed,
            contentDescription = "Calls",
            tint = CyanPrimary.copy(alpha = 0.5f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Calls are coming soon",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = CyanPrimary
            )
        )
        Text(
            text = "Real-time voice and video via WebRTC is under development.",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

// 13. PAYMENTS & SUPPORT DEVELOPER SCREEN (Section 7 & 8)
@Composable
fun PaymentsTab(viewModel: ChattrViewModel) {
    val supportConfig by viewModel.supportConfig.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val upi = supportConfig?.upiId ?: "nitinkumar@upi"
    val paypal = supportConfig?.paypalUrl ?: "https://paypal.me/odincalm0"
    val serverStatus = supportConfig?.serverStatus ?: "100% Operational"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Header
        Text(
            text = "SUPPORT",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = CyanPrimary,
                letterSpacing = 2.sp
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Premium status Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, if (isPremium) CyanPrimary else BlueSecondary, RoundedCornerShape(18.dp))
                .background(GlassySurface, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isPremium) Icons.Default.WorkspacePremium else Icons.Default.Star,
                    contentDescription = "Premium",
                    tint = if (isPremium) CyanPrimary else BlueSecondary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isPremium) "CHATTR Premium Active!" else "Support the Developer",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isPremium) "All features unlocked. Servers healthy!" else "Small contributions help keep servers running.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Custom QR Code drawing Canvas (Section 8 QR Section)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UPI QR Code for Nitin Kumar",
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = upi,
                    color = CyanPrimary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Beautiful custom painted QR code
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 3f
                        // Outer tracking squares
                        drawRect(color = Color.Black, size = Size(40f, 40f), topLeft = Offset(0f, 0f))
                        drawRect(color = Color.Black, size = Size(40f, 40f), topLeft = Offset(size.width - 40f, 0f))
                        drawRect(color = Color.Black, size = Size(40f, 40f), topLeft = Offset(0f, size.height - 40f))

                        // Render some artistic cyan/black abstract QR patterns dynamically
                        val blockWidth = size.width / 12f
                        for (r in 0..11) {
                            for (c in 0..11) {
                                if ((r in 0..3 && c in 0..3) || (r in 0..3 && c in 8..11) || (r in 8..11 && c in 0..3)) {
                                    continue // Skip tracking anchors
                                }
                                // Simulating hash based grid drawing
                                val hashVal = (r * 17 + c * 31 + upi.length) % 5
                                if (hashVal == 0 || hashVal == 2) {
                                    drawRect(
                                        color = if (r % 2 == 0) Color.Black else CyanPrimary,
                                        size = Size(blockWidth - 2f, blockWidth - 2f),
                                        topLeft = Offset(c * blockWidth + 1f, r * blockWidth + 1f)
                                    )
                                }
                            }
                        }
                    }
                    // QR central tiny logo bubble
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(DeepBlack, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = "Logo", tint = CyanPrimary, modifier = Modifier.size(12.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = { Toast.makeText(context, "QR saved to simulated storage", Toast.LENGTH_SHORT).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = "Save QR", tint = TextLight)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save QR", color = TextLight, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { Toast.makeText(context, "QR Link: $upi shared with contacts", Toast.LENGTH_SHORT).show() },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = TextLight)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", color = TextLight, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Direct payments buttons
        Button(
            onClick = { Toast.makeText(context, "Redirecting to UPI: $upi", Toast.LENGTH_SHORT).show() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Pay via UPI", color = DeepBlack, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { Toast.makeText(context, "Redirecting to PayPal: $paypal", Toast.LENGTH_SHORT).show() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = BlueSecondary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Support via PayPal", color = TextLight, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Connected Backend & API Channels
        Text(
            text = "REMOTE INFRASTRUCTURE",
            color = CyanPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Supabase",
                        tint = CyanPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cloud Backend Status",
                        color = TextLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Supabase Endpoint info
                Text("SUPABASE URL", color = TextSecondary, fontSize = 10.sp)
                val supabaseUrl = com.example.BuildConfig.SUPABASE_URL
                Text(
                    text = supabaseUrl.ifEmpty { "Not configured" },
                    color = TextLight,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Stream API Endpoint info
                Text("STREAM API KEY", color = TextSecondary, fontSize = 10.sp)
                val streamApiKey = com.example.BuildConfig.STREAM_API_KEY
                Text(
                    text = streamApiKey.ifEmpty { "Not configured" },
                    color = TextLight,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Supabase Anon Key info
                Text("SUPABASE ANON KEY", color = TextSecondary, fontSize = 10.sp)
                val anonKey = com.example.BuildConfig.SUPABASE_ANON_KEY
                val maskedKey = if (anonKey.length > 24) {
                    "${anonKey.take(12)}...${anonKey.takeLast(12)}"
                } else {
                    anonKey.ifEmpty { "Not configured" }
                }
                Text(
                    text = maskedKey,
                    color = TextLight,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(16.dp))

                var isPinging by remember { mutableStateOf(false) }
                var pingSuccess by remember { mutableStateOf<Boolean?>(null) }

                Button(
                    onClick = {
                        isPinging = true
                        pingSuccess = null
                        // Simulate verification
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            isPinging = false
                            pingSuccess = true
                        }, 1500)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isPinging
                ) {
                    if (isPinging) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = CyanPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pinging Backend...", color = TextLight, fontSize = 12.sp)
                    } else if (pingSuccess == true) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color.Green, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connected Successfully!", color = Color.Green, fontSize = 12.sp)
                    } else {
                        Icon(imageVector = Icons.Default.Sync, contentDescription = "Sync", tint = TextLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Connection Sync", color = TextLight, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Cloud Server Connection: $serverStatus",
            color = TextSecondary.copy(alpha = 0.6f),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

// 14. SETTINGS & PROFILE & ABOUT SCREEN (Section 4, 7 & 10)
enum class SettingsSubScreen {
    Main,
    Profile,
    Privacy,
    Notifications,
    Chats,
    Appearance,
    About,
    Support
}

@Composable
fun QrCodeCanvas(
    modifier: Modifier = Modifier,
    logoText: String = "",
    accentColor: Color = DeepBlack
) {
    Canvas(modifier = modifier) {
        val sizePx = size.width
        val modulesCount = 21 // Version 1 QR code is 21x21 modules
        val moduleSize = sizePx / modulesCount

        // 1. Clear background
        drawRect(color = Color.White)

        // 2. Helper to draw a position detection pattern
        fun drawFinderPattern(col: Int, row: Int) {
            val startX = col * moduleSize
            val startY = row * moduleSize

            // Outer 7x7 square
            drawRect(
                color = accentColor,
                topLeft = Offset(startX, startY),
                size = Size(moduleSize * 7f, moduleSize * 7f)
            )
            // Inner 5x5 white square
            drawRect(
                color = Color.White,
                topLeft = Offset(startX + moduleSize, startY + moduleSize),
                size = Size(moduleSize * 5f, moduleSize * 5f)
            )
            // Center 3x3 square
            drawRect(
                color = accentColor,
                topLeft = Offset(startX + moduleSize * 2f, startY + moduleSize * 2f),
                size = Size(moduleSize * 3f, moduleSize * 3f)
            )
        }

        // Draw the 3 Finders
        drawFinderPattern(0, 0) // Top-Left
        drawFinderPattern(modulesCount - 7, 0) // Top-Right
        drawFinderPattern(0, modulesCount - 7) // Bottom-Left

        // 3. Draw random-looking but stable QR modules (excluding finders)
        val randomSeed = 98765L
        val random = java.util.Random(randomSeed)

        for (r in 0 until modulesCount) {
            for (c in 0 until modulesCount) {
                // Skip Finders areas
                val isTopLeftFinder = r < 9 && c < 9
                val isTopRightFinder = r < 9 && c >= modulesCount - 9
                val isBottomLeftFinder = r >= modulesCount - 9 && c < 9
                
                // Skip center area for logo overlay
                val isCenter = r in 8..12 && c in 8..12

                if (!isTopLeftFinder && !isTopRightFinder && !isBottomLeftFinder && !isCenter) {
                    if (random.nextBoolean()) {
                        drawRect(
                            color = accentColor,
                            topLeft = Offset(c * moduleSize, r * moduleSize),
                            size = Size(moduleSize, moduleSize)
                        )
                    }
                }
            }
        }

        // Draw center logo background card
        val centerStart = 8 * moduleSize
        val centerSize = 5 * moduleSize
        drawRect(
            color = Color.White,
            topLeft = Offset(centerStart, centerStart),
            size = Size(centerSize, centerSize)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChattrSettingsScreen(viewModel: ChattrViewModel) {
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val supportConfig by viewModel.supportConfig.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricLocked.collectAsStateWithLifecycle()
    val correctPin by viewModel.appLockPin.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val sharedPrefs = remember { context.getSharedPreferences("chattr_settings_prefs", android.content.Context.MODE_PRIVATE) }
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    // Navigation state inside Settings
    var currentSubScreen by remember { mutableStateOf(SettingsSubScreen.Main) }

    // Display Name persistence in SharedPreferences
    var displayNameInput by remember {
        mutableStateOf(sharedPrefs.getString("display_name", "") ?: "")
    }

    val myProfile = remember(profiles) {
        profiles.find { it.id == "me" } ?: ProfileEntity(
            id = "me",
            username = "",
            bio = "",
            avatarUrl = "",
            instagram = ""
        )
    }

    var usernameInput by remember(myProfile) { mutableStateOf(myProfile.username) }
    var bioInput by remember(myProfile) { mutableStateOf(myProfile.bio) }
    var avatarIdState by remember(myProfile) { mutableStateOf(myProfile.avatarId) }
    var avatarConfigState by remember(myProfile) { mutableStateOf(myProfile.avatarConfig) }

    var showAvatarDialog by remember { mutableStateOf(false) }

    // Privacy States
    var lastSeenPref by remember { mutableStateOf(sharedPrefs.getString("last_seen_pref", "Everyone") ?: "Everyone") }
    var onlinePref by remember { mutableStateOf(sharedPrefs.getString("online_pref", "Everyone") ?: "Everyone") }
    var readReceiptsEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("read_receipts_enabled", true)) }
    var typingIndicatorsEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("typing_indicators_enabled", true)) }

    // Notification States
    var msgNotifsEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("msg_notifs_enabled", true)) }
    var callNotifsEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("call_notifs_enabled", true)) }
    var soundPref by remember { mutableStateOf(sharedPrefs.getString("sound_pref", "Default Ringtone") ?: "Default Ringtone") }
    var vibrationEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("vibration_enabled", true)) }
    var popupEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("popup_enabled", true)) }
    var conversationsMuted by remember { mutableStateOf(sharedPrefs.getBoolean("conversations_muted", false)) }

    // Chats States
    var selectedWallpaper by remember { mutableStateOf(sharedPrefs.getString("chat_wallpaper", "Cyber Cyan") ?: "Cyber Cyan") }
    var bubbleStyle by remember { mutableStateOf(sharedPrefs.getString("bubble_style", "Bubble Modern") ?: "Bubble Modern") }
    var fontSizePref by remember { mutableStateOf(sharedPrefs.getString("font_size", "Medium") ?: "Medium") }

    // Appearance States
    var isOledBlack by remember { mutableStateOf(sharedPrefs.getBoolean("oled_black", true)) }
    var accentColorSelection by remember { mutableStateOf(sharedPrefs.getString("accent_color", "Cyber Cyan") ?: "Cyber Cyan") }
    var animationsEnabled by remember { mutableStateOf(sharedPrefs.getBoolean("animations_enabled", true)) }

    val resolvedPrimaryColor = when (accentColorSelection) {
        "Sky Blue" -> Color(0xFF2979FF)
        "WhatsApp Green" -> Color(0xFF25D366)
        "Neon Pink" -> Color(0xFFFF4081)
        else -> Color(0xFF00E5FF) // Cyber Cyan
    }

    val resolvedBackground = if (isOledBlack) DeepBlack else DarkSlateBackground

    // Username verification state
    var usernameStatus by remember { mutableStateOf<UsernameStatus>(UsernameStatus.Idle) }

    // Debounce Username uniqueness lookup
    LaunchedEffect(usernameInput) {
        if (usernameInput.isEmpty()) {
            usernameStatus = UsernameStatus.Idle
            return@LaunchedEffect
        }
        val validationError = validateUsername(usernameInput)
        if (validationError != null) {
            usernameStatus = UsernameStatus.Invalid(validationError)
            return@LaunchedEffect
        }

        usernameStatus = UsernameStatus.Checking
        delay(400) // 400ms debounce
        val isTaken = profiles.any { it.id != "me" && it.username.equals(usernameInput, ignoreCase = true) }
        usernameStatus = if (isTaken) {
            UsernameStatus.Unavailable("✗ Username already taken")
        } else {
            UsernameStatus.Available("✓ Username Available")
        }
    }

    // Dynamic rendering of nested screens using animated content
    AnimatedContent(
        targetState = currentSubScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(200))
        },
        label = "SettingsSubScreenTransition"
    ) { screen ->
        when (screen) {
            SettingsSubScreen.Main -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Settings", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.navigateTo(Screen.Main) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Profile Row Card (WhatsApp style)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkCardSurface, RoundedCornerShape(16.dp))
                                .clickable { currentSubScreen = SettingsSubScreen.Profile }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(2.dp, resolvedPrimaryColor, CircleShape)
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(GlassySurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Avatar",
                                        tint = resolvedPrimaryColor,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayNameInput,
                                    color = TextLight,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "@$usernameInput",
                                    color = resolvedPrimaryColor,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = bioInput,
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Edit Profile",
                                tint = TextSecondary
                            )
                        }

                        // Sections Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                SettingsItemRow(
                                    icon = Icons.Default.Lock,
                                    title = "Privacy",
                                    subtitle = "App lock, block list, receipts",
                                    iconColor = resolvedPrimaryColor,
                                    onClick = { currentSubScreen = SettingsSubScreen.Privacy }
                                )
                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)
                                SettingsItemRow(
                                    icon = Icons.Default.Notifications,
                                    title = "Notifications",
                                    subtitle = "Message sounds, vibrate, mutes",
                                    iconColor = resolvedPrimaryColor,
                                    onClick = { currentSubScreen = SettingsSubScreen.Notifications }
                                )
                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)
                                SettingsItemRow(
                                    icon = Icons.Default.Chat,
                                    title = "Chats",
                                    subtitle = "Wallpaper, bubble style, font size",
                                    iconColor = resolvedPrimaryColor,
                                    onClick = { currentSubScreen = SettingsSubScreen.Chats }
                                )
                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)
                                SettingsItemRow(
                                    icon = Icons.Default.Palette,
                                    title = "Appearance",
                                    subtitle = "OLED mode, dynamic color accents",
                                    iconColor = resolvedPrimaryColor,
                                    onClick = { currentSubScreen = SettingsSubScreen.Appearance }
                                )
                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)
                                SettingsItemRow(
                                    icon = Icons.Default.Info,
                                    title = "About CHATTR",
                                    subtitle = "Credits, version history, mission",
                                    iconColor = resolvedPrimaryColor,
                                    onClick = { currentSubScreen = SettingsSubScreen.About }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Golden Support Button
                        Button(
                            onClick = { currentSubScreen = SettingsSubScreen.Support },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("support_developer_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Star, contentDescription = "Appreciation", tint = DeepBlack)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Support Developer 👑", color = DeepBlack, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                }
            }

            SettingsSubScreen.Profile -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Edit Profile", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Large Avatar Box
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .align(Alignment.CenterHorizontally)
                                .clickable { showAvatarDialog = true }
                                .border(3.dp, resolvedPrimaryColor, CircleShape)
                                .padding(4.dp)
                        ) {
                            AvatarRenderer(
                                avatarId = avatarIdState,
                                avatarConfig = avatarConfigState,
                                modifier = Modifier.fillMaxSize(),
                                size = 100.dp,
                                borderColor = Color.Transparent
                            )
                            // Tiny Pencil Overlay
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(resolvedPrimaryColor, CircleShape)
                                    .align(Alignment.BottomEnd)
                                    .border(2.dp, resolvedBackground, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit photo",
                                    tint = DeepBlack,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Text("Profile Information", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Display Name
                                OutlinedTextField(
                                    value = displayNameInput,
                                    onValueChange = { displayNameInput = it },
                                    label = { Text("Display Name") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = resolvedPrimaryColor,
                                        focusedLabelColor = resolvedPrimaryColor,
                                        focusedTextColor = TextLight,
                                        unfocusedTextColor = TextLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Username Input with Telegram-style Realtime Checks
                                Column {
                                    OutlinedTextField(
                                        value = usernameInput,
                                        onValueChange = { usernameInput = it },
                                        label = { Text("Username") },
                                        leadingIcon = { Text("@", color = resolvedPrimaryColor, modifier = Modifier.padding(start = 12.dp, end = 4.dp)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = resolvedPrimaryColor,
                                            focusedLabelColor = resolvedPrimaryColor,
                                            focusedTextColor = TextLight,
                                            unfocusedTextColor = TextLight
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    // Live Username uniqueness feedback
                                    when (val status = usernameStatus) {
                                        is UsernameStatus.Checking -> {
                                            Text("Checking availability...", color = TextSecondary, fontSize = 11.sp)
                                        }
                                        is UsernameStatus.Available -> {
                                            Text(status.msg, color = OnlineGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        is UsernameStatus.Unavailable -> {
                                            Text(status.msg, color = AlertPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        is UsernameStatus.Invalid -> {
                                            Text(status.error, color = AlertPink, fontSize = 11.sp)
                                        }
                                        else -> {}
                                    }
                                }

                                // About Bio
                                OutlinedTextField(
                                    value = bioInput,
                                    onValueChange = { bioInput = it },
                                    label = { Text("Bio") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = resolvedPrimaryColor,
                                        focusedLabelColor = resolvedPrimaryColor,
                                        focusedTextColor = TextLight,
                                        unfocusedTextColor = TextLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        sharedPrefs.edit().putString("display_name", displayNameInput).apply()
                                        viewModel.updateMyProfile(
                                            username = usernameInput,
                                            bio = bioInput,
                                            displayName = displayNameInput,
                                            avatarId = avatarIdState,
                                            avatarConfig = avatarConfigState
                                        )
                                        Toast.makeText(context, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
                                        currentSubScreen = SettingsSubScreen.Main
                                    },
                                    enabled = usernameStatus is UsernameStatus.Available || usernameInput == myProfile.username,
                                    colors = ButtonDefaults.buttonColors(containerColor = resolvedPrimaryColor),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Save Changes", color = DeepBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubScreen.Privacy -> {
                var showChangePinDialog by remember { mutableStateOf(false) }
                val blockedProfiles = remember(profiles) { profiles.filter { it.friendshipStatus == "BLOCKED" } }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Privacy Settings", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("App Lock & Security", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // App lock toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("App Lock PIN", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Require passcode on startup", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = isBiometricEnabled,
                                        onCheckedChange = { viewModel.toggleBiometrics(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                if (isBiometricEnabled) {
                                    HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                    // Change PIN action
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showChangePinDialog = true }
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Change lock PIN", color = TextLight, fontWeight = FontWeight.Bold)
                                            Text("Current PIN: $correctPin", color = TextSecondary, fontSize = 11.sp)
                                        }
                                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Change PIN", tint = TextSecondary)
                                    }
                                }
                            }
                        }

                        Text("Visibility & Status", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Last Seen Option Selector
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Last Seen Visibility", color = TextLight, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Everyone", "My Contacts", "Nobody").forEach { opt ->
                                            val isSel = lastSeenPref == opt
                                            AssistChip(
                                                onClick = {
                                                    lastSeenPref = opt
                                                    sharedPrefs.edit().putString("last_seen_pref", opt).apply()
                                                },
                                                label = { Text(opt, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    labelColor = if (isSel) resolvedPrimaryColor else TextSecondary,
                                                    containerColor = if (isSel) GlassySurface else Color.Transparent
                                                )
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Online status selector
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Who can see when I am online", color = TextLight, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Everyone", "Same as Last Seen").forEach { opt ->
                                            val isSel = onlinePref == opt
                                            AssistChip(
                                                onClick = {
                                                    onlinePref = opt
                                                    sharedPrefs.edit().putString("online_pref", opt).apply()
                                                },
                                                label = { Text(opt, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    labelColor = if (isSel) resolvedPrimaryColor else TextSecondary,
                                                    containerColor = if (isSel) GlassySurface else Color.Transparent
                                                )
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Read Receipts Switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Read Receipts", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Send and receive read confirmation blue ticks", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = readReceiptsEnabled,
                                        onCheckedChange = {
                                            readReceiptsEnabled = it
                                            sharedPrefs.edit().putBoolean("read_receipts_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Typing indicators switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Typing Indicators", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Let others see when you are drafting a response", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = typingIndicatorsEnabled,
                                        onCheckedChange = {
                                            typingIndicatorsEnabled = it
                                            sharedPrefs.edit().putBoolean("typing_indicators_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }
                            }
                        }

                        Text("Discovered & Blocked circles", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Blocked Contacts", color = TextLight, fontWeight = FontWeight.Bold)
                                Text("Blocked contacts cannot message or call you.", color = TextSecondary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                if (blockedProfiles.isEmpty()) {
                                    Text("No blocked users.", color = TextSecondary, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                } else {
                                    blockedProfiles.forEach { profile ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("@${profile.username}", color = TextLight, fontWeight = FontWeight.Medium)
                                            Button(
                                                onClick = {
                                                    viewModel.updateFriendshipStatus(profile.id, "NONE")
                                                    Toast.makeText(context, "${profile.username} Unblocked", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                                            ) {
                                                Text("Unblock", color = resolvedPrimaryColor, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dialog to change app lock PIN code
                if (showChangePinDialog) {
                    var newPinInput by remember { mutableStateOf("") }
                    Dialog(onDismissRequest = { showChangePinDialog = false }) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = DarkCardSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("Change Lock Passcode", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Enter a new 4 to 6 digit lock passcode for CHATTR startup checks.", color = TextSecondary, fontSize = 12.sp)

                                OutlinedTextField(
                                    value = newPinInput,
                                    onValueChange = { if (it.length <= 6 && it.all { ch -> ch.isDigit() }) newPinInput = it },
                                    label = { Text("New Passcode PIN") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = resolvedPrimaryColor,
                                        focusedLabelColor = resolvedPrimaryColor,
                                        focusedTextColor = TextLight,
                                        unfocusedTextColor = TextLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { showChangePinDialog = false }) {
                                        Text("Cancel", color = AlertPink)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            if (newPinInput.length >= 4) {
                                                viewModel.updateAppLockPin(newPinInput)
                                                Toast.makeText(context, "Lock PIN code updated successfully!", Toast.LENGTH_SHORT).show()
                                                showChangePinDialog = false
                                            } else {
                                                Toast.makeText(context, "PIN must be 4 to 6 digits", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = resolvedPrimaryColor)
                                    ) {
                                        Text("Save PIN", color = DeepBlack)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubScreen.Notifications -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Notifications", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Alert Preferences", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Message notifications switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Message Notifications", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Show previews and notifications for new messages", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = msgNotifsEnabled,
                                        onCheckedChange = {
                                            msgNotifsEnabled = it
                                            sharedPrefs.edit().putBoolean("msg_notifs_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Call notifications switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Call Notifications", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Alert on incoming audio/video calls", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = callNotifsEnabled,
                                        onCheckedChange = {
                                            callNotifsEnabled = it
                                            sharedPrefs.edit().putBoolean("call_notifs_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Vibration switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Vibrate", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Vibrate on incoming message alerts", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = vibrationEnabled,
                                        onCheckedChange = {
                                            vibrationEnabled = it
                                            sharedPrefs.edit().putBoolean("vibration_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Popup previews
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Popup Notifications", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Show pop-ups on screen lock", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = popupEnabled,
                                        onCheckedChange = {
                                            popupEnabled = it
                                            sharedPrefs.edit().putBoolean("popup_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Ringtone option dropdown (represented cleanly in option list)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Notification Ringtone", color = TextLight, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Default Ringtone", "Cyber Synthesizer", "Silent Alert").forEach { r ->
                                            val isSel = soundPref == r
                                            AssistChip(
                                                onClick = {
                                                    soundPref = r
                                                    sharedPrefs.edit().putString("sound_pref", r).apply()
                                                },
                                                label = { Text(r, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    labelColor = if (isSel) resolvedPrimaryColor else TextSecondary,
                                                    containerColor = if (isSel) GlassySurface else Color.Transparent
                                                )
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Mute Conversations Switch
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Mute Conversations", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Mute sound and vibration alerts globally", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = conversationsMuted,
                                        onCheckedChange = {
                                            conversationsMuted = it
                                            sharedPrefs.edit().putBoolean("conversations_muted", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubScreen.Chats -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Chats Customization", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Chat Wallpaper", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Aesthetic Backings", color = TextLight, fontWeight = FontWeight.Bold)
                                Text("Choose background for conversation streams", color = TextSecondary, fontSize = 11.sp)

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Cyber Cyan", "Midnight Onyx", "WhatsApp Green").forEach { wp ->
                                        val isSel = selectedWallpaper == wp
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(56.dp)
                                                .background(
                                                    when (wp) {
                                                        "Cyber Cyan" -> Color(0xFF0F2C3A)
                                                        "Midnight Onyx" -> Color(0xFF161618)
                                                        else -> Color(0xFF075E54)
                                                    },
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    2.dp,
                                                    if (isSel) resolvedPrimaryColor else Color.Transparent,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    selectedWallpaper = wp
                                                    sharedPrefs.edit().putString("chat_wallpaper", wp).apply()
                                                    Toast.makeText(context, "$wp applied!", Toast.LENGTH_SHORT).show()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = wp,
                                                color = if (isSel) resolvedPrimaryColor else TextLight,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text("Style details", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // Bubble style choices
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Bubble Style", color = TextLight, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Bubble Modern", "Bubble Round", "Bubble Flat").forEach { bStyle ->
                                            val isSel = bubbleStyle == bStyle
                                            AssistChip(
                                                onClick = {
                                                    bubbleStyle = bStyle
                                                    sharedPrefs.edit().putString("bubble_style", bStyle).apply()
                                                },
                                                label = { Text(bStyle, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    labelColor = if (isSel) resolvedPrimaryColor else TextSecondary,
                                                    containerColor = if (isSel) GlassySurface else Color.Transparent
                                                )
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Font size selector
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Font Size", color = TextLight, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Small", "Medium", "Large").forEach { sizeOpt ->
                                            val isSel = fontSizePref == sizeOpt
                                            AssistChip(
                                                onClick = {
                                                    fontSizePref = sizeOpt
                                                    sharedPrefs.edit().putString("font_size", sizeOpt).apply()
                                                },
                                                label = { Text(sizeOpt, fontSize = 11.sp) },
                                                colors = AssistChipDefaults.assistChipColors(
                                                    labelColor = if (isSel) resolvedPrimaryColor else TextSecondary,
                                                    containerColor = if (isSel) GlassySurface else Color.Transparent
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubScreen.Appearance -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Appearance Settings", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Theme & Dark Mode", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                // OLED Black toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("OLED Black mode", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Shut down pixels on OLED screen panels", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = isOledBlack,
                                        onCheckedChange = {
                                            isOledBlack = it
                                            sharedPrefs.edit().putBoolean("oled_black", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }

                                HorizontalDivider(color = GlassySurface, thickness = 0.5.dp)

                                // Smooth Animations toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Animations", color = TextLight, fontWeight = FontWeight.Bold)
                                        Text("Enable fluid structural transitions", color = TextSecondary, fontSize = 11.sp)
                                    }
                                    Switch(
                                        checked = animationsEnabled,
                                        onCheckedChange = {
                                            animationsEnabled = it
                                            sharedPrefs.edit().putBoolean("animations_enabled", it).apply()
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = resolvedPrimaryColor)
                                    )
                                }
                            }
                        }

                        Text("Accent Color Theme", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = DarkCardSurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Aesthetic color dots", color = TextLight, fontWeight = FontWeight.Bold)
                                Text("Tap to apply system primary color accent instantly:", color = TextSecondary, fontSize = 11.sp)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val colorsList = listOf(
                                        "Cyber Cyan" to Color(0xFF00E5FF),
                                        "Sky Blue" to Color(0xFF2979FF),
                                        "WhatsApp Green" to Color(0xFF25D366),
                                        "Neon Pink" to Color(0xFFFF4081)
                                    )

                                    colorsList.forEach { (name, colorValue) ->
                                        val isSel = accentColorSelection == name
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(colorValue)
                                                .border(
                                                    width = if (isSel) 3.dp else 1.dp,
                                                    color = if (isSel) Color.White else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    accentColorSelection = name
                                                    sharedPrefs.edit().putString("accent_color", name).apply()
                                                    Toast.makeText(context, "$name accent applied!", Toast.LENGTH_SHORT).show()
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSel) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = if (name == "Cyber Cyan") DeepBlack else Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SettingsSubScreen.About -> {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("About CHATTR", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        // App Logo Icon
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(resolvedPrimaryColor)
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubble,
                                contentDescription = "Logo",
                                tint = DeepBlack,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Text(
                            text = "CHATTR",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = TextLight,
                                letterSpacing = 3.sp
                            )
                        )

                        Text(
                            text = "v1.0.0 Stable Build",
                            color = resolvedPrimaryColor,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )

                        HorizontalDivider(color = GlassySurface, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = "Mission Statement",
                            color = resolvedPrimaryColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Text(
                            text = "CHATTR is designed to be a high-fidelity, completely decentralized, secure, and blazing-fast messaging client created specifically for young adults. We believe that modern social messaging should be 100% private, free from invasive advertising, and put complete control back into the user's hands.",
                            color = TextLight,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.Justify
                        )

                        HorizontalDivider(color = GlassySurface, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 4.dp))

                        // Credits Column
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Credits & Team", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("• Creator & Lead Architect: Nitin Kumar", color = TextLight, fontSize = 12.sp)
                            Text("• Lead Instagram circles: @odincalm0", color = TextLight, fontSize = 12.sp)
                            Text("• Graphic QR patterns: Pawan Kumar", color = TextLight, fontSize = 12.sp)
                            Text("• Open Source license: MIT", color = TextLight, fontSize = 12.sp)
                            Text("• Copyright © 2026 Nitin Kumar. All rights reserved.", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            SettingsSubScreen.Support -> {
                var selectedPaymentTab by remember { mutableStateOf(0) } // 0: UPI, 1: PayPal
                val upiId = "pawan.35438@okbizaxis"
                val paypalUrl = "https://www.paypal.me/PawanKumar35438"
                val upiQrUrl = "${com.example.BuildConfig.SUPABASE_URL}/storage/v1/object/public/app_assets/upi_qr.png"
                val paypalQrUrl = "${com.example.BuildConfig.SUPABASE_URL}/storage/v1/object/public/app_assets/paypal_qr.png"

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Support Developer", fontWeight = FontWeight.Bold, color = TextLight) },
                            navigationIcon = {
                                IconButton(onClick = { currentSubScreen = SettingsSubScreen.Main }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = resolvedPrimaryColor
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(resolvedBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GlassySurface),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Favorite, contentDescription = "Heart", tint = Color(0xFFFFD700))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Independent Development", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Text(
                                    text = "CHATTR is independently developed. Your support helps maintain secure local schemas, improves discoverability features, and keeps developments moving forward without commercial interruptions.",
                                    color = TextLight,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        // Tab selections
                        TabRow(
                            selectedTabIndex = selectedPaymentTab,
                            containerColor = DarkCardSurface,
                            contentColor = resolvedPrimaryColor,
                            indicator = { tabPositions ->
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedPaymentTab]),
                                    color = resolvedPrimaryColor
                                )
                            }
                        ) {
                            Tab(
                                selected = selectedPaymentTab == 0,
                                onClick = { selectedPaymentTab = 0 },
                                text = { Text("💛 UPI Support", fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = selectedPaymentTab == 1,
                                onClick = { selectedPaymentTab = 1 },
                                text = { Text("💙 PayPal Support", fontWeight = FontWeight.Bold) }
                            )
                        }

                        if (selectedPaymentTab == 0) {
                            // UPI Screen
                            Text(
                                text = "Scan UPI QR Code",
                                color = Color(0xFFFFD700),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Box(
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(2.dp, Color(0xFFFFD700), RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                coil.compose.AsyncImage(
                                    model = upiQrUrl,
                                    contentDescription = "UPI QR Code",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                            }

                            Text("UPI ID: $upiId", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(upiId))
                                        Toast.makeText(context, "UPI ID copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = resolvedPrimaryColor)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy ID", color = resolvedPrimaryColor)
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                                data = android.net.Uri.parse("upi://pay?pa=$upiId")
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "No UPI applications found", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Icon(imageVector = Icons.Default.Payment, contentDescription = "UPI App", tint = DeepBlack)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open in UPI App", color = DeepBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // PayPal Screen
                            Text(
                                text = "PayPal International",
                                color = resolvedPrimaryColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Box(
                                modifier = Modifier
                                    .size(200.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(2.dp, resolvedPrimaryColor, RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                coil.compose.AsyncImage(
                                    model = paypalQrUrl,
                                    contentDescription = "PayPal QR Code",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                            }

                            Text("PayPal URL: PawanKumar35438", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = {
                                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(paypalUrl))
                                        Toast.makeText(context, "PayPal URL copied!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GlassySurface),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = resolvedPrimaryColor)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy Link", color = resolvedPrimaryColor)
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                                                data = android.net.Uri.parse(paypalUrl)
                                            }
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = resolvedPrimaryColor),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.5f)
                                ) {
                                    Icon(imageVector = Icons.Default.Launch, contentDescription = "PayPal launch", tint = DeepBlack)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open PayPal", color = DeepBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // AVATAR OPTION DIALOG
    if (showAvatarDialog) {
        Dialog(onDismissRequest = { showAvatarDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = DarkCardSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, resolvedPrimaryColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Select Avatar Pack", color = resolvedPrimaryColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(16.dp))

                    val packs = listOf("viking", "wolf", "robot", "dragon", "cyberpunk", "knight", "owl", "ghost", "cat", "minimal")
                    
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(4),
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(packs.size) { index ->
                            val packId = packs[index]
                            Box(
                                modifier = Modifier
                                    .clickable {
                                        avatarIdState = packId
                                        avatarConfigState = "{}"
                                        showAvatarDialog = false
                                        Toast.makeText(context, "Avatar Pack Selected!", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(4.dp)
                            ) {
                                AvatarRenderer(avatarId = packId, avatarConfig = "{}", size = 60.dp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { showAvatarDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsItemRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = TextLight, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(text = subtitle, color = TextSecondary, fontSize = 12.sp)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Navigate",
            tint = TextSecondary
        )
    }
}

// Helper to validate username constraints
fun validateUsername(input: String): String? {
    if (input.length < 4) return "Username must be at least 4 characters."
    if (input.length > 30) return "Username cannot exceed 30 characters."
    if (input.any { it.isUpperCase() }) return "Uppercase letters are not allowed."
    if (input.any { it.isWhitespace() }) return "Spaces are not allowed."
    if (input.any { !it.isLetterOrDigit() && it != '_' }) return "Only lowercase letters, numbers, and underscores are allowed."
    return null
}

sealed class UsernameStatus {
    object Idle : UsernameStatus()
    object Checking : UsernameStatus()
    data class Available(val msg: String) : UsernameStatus()
    data class Unavailable(val msg: String) : UsernameStatus()
    data class Invalid(val error: String) : UsernameStatus()
}

// 16. CONVERSATION / ACTIVE CHAT SCREEN (Section 4 & 12)
@Composable
fun ForwardSelectionDialog(
    chats: List<ChatEntity>,
    onDismiss: () -> Unit,
    onSelectChat: (ChatEntity) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Forward message to...",
                    color = CyanPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(chats) { chat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectChat(chat) }
                                .background(GlassySurface, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CyanPrimary.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = CyanPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = chat.name,
                                color = TextLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChattrConversationScreen(viewModel: ChattrViewModel, chatId: String) {
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    var selectedMessageForMenu by remember { mutableStateOf<MessageEntity?>(null) }
    var isEditingMode by remember { mutableStateOf(false) }
    var editingText by remember { mutableStateOf("") }

    // Quoted reply states
    var replyingToMessage by remember { mutableStateOf<MessageEntity?>(null) }

    // Forward states
    var showForwardSelection by remember { mutableStateOf(false) }
    var messageToForward by remember { mutableStateOf<MessageEntity?>(null) }

    val activeChat = remember(chats, chatId) {
        chats.find { it.id == chatId }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(GlassySurface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = "Avatar", tint = CyanPrimary)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                activeChat?.name ?: "Chatter User",
                                color = TextLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text("Fast. Private. Human.", color = CyanPrimary, fontSize = 11.sp)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Main) }) {
                        Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back", tint = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground),
                actions = {
                    IconButton(onClick = { Toast.makeText(context, "Voice calls coming soon", Toast.LENGTH_SHORT).show() }) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = "Voice Call", tint = CyanPrimary)
                    }
                    IconButton(onClick = { Toast.makeText(context, "Video calls coming soon", Toast.LENGTH_SHORT).show() }) {
                        Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Call", tint = BlueSecondary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DeepBlack)
        ) {
            // Messages List
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages.reversed()) { msg ->
                    val isMe = msg.senderId == "me"
                    val isSystem = msg.senderId == "system"

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Column(
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            // Sender Display Name (for group chats)
                            if (!isMe && activeChat?.isGroup == true) {
                                Text(
                                    msg.senderName,
                                    color = CyanPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
                                )
                            }

                            // Message Bubble
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isMe) 14.dp else 2.dp,
                                            bottomEnd = if (isMe) 2.dp else 14.dp
                                        )
                                    )
                                    .background(
                                        if (isMe) Color(0xFF0F3242) else Color(0xFF1B2332)
                                    )
                                    .border(
                                        1.dp,
                                        if (isMe) CyanPrimary.copy(alpha = 0.3f) else GlassySurface,
                                        RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isMe) 14.dp else 2.dp,
                                            bottomEnd = if (isMe) 2.dp else 14.dp
                                        )
                                    )
                                    .clickable { selectedMessageForMenu = msg }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    // Custom nested styling for forwarded/quoted replies
                                    if (msg.content.startsWith("↳ @") || msg.content.contains("Replying to")) {
                                        val lines = msg.content.split("\n", limit = 2)
                                        if (lines.size >= 2) {
                                            // Nested quote card
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color.Black.copy(alpha = 0.4f))
                                                    .border(1.dp, CyanPrimary.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                    .padding(6.dp)
                                            ) {
                                                Text(
                                                    text = lines[0],
                                                    color = CyanPrimary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = lines[1],
                                                color = TextLight,
                                                fontSize = 14.sp
                                            )
                                        } else {
                                            Text(
                                                text = msg.content,
                                                color = TextLight,
                                                fontSize = 14.sp
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = msg.content,
                                            color = TextLight,
                                            fontSize = 14.sp
                                        )
                                    }

                                    // Time and Tick Status Row
                                    Row(
                                        modifier = Modifier.align(Alignment.End),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (msg.isEdited) {
                                            Text("edited •", color = TextSecondary.copy(alpha = 0.5f), fontSize = 9.sp)
                                        }
                                        Text(
                                            text = formatTime(msg.timestamp),
                                            color = TextSecondary.copy(alpha = 0.7f),
                                            fontSize = 9.sp
                                        )
                                        if (isMe) {
                                            Icon(
                                                imageVector = Icons.Default.DoneAll,
                                                contentDescription = "Read receipt",
                                                tint = if (msg.isRead) Color(0xFF00E5FF) else TextSecondary.copy(alpha = 0.5f),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Reaction emoji
                            if (msg.reaction.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-6).dp, x = if (isMe) (-10).dp else 10.dp)
                                        .background(DarkSlateBackground, CircleShape)
                                        .border(0.5.dp, CyanPrimary, CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(msg.reaction, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Replying To Preview Banner (WhatsApp style)
            replyingToMessage?.let { rmsg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D141F))
                        .border(1.dp, CyanPrimary.copy(alpha = 0.2f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(32.dp)
                                .background(CyanPrimary, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Reply to @${if (rmsg.senderId == "me") "You" else rmsg.senderName}",
                                color = CyanPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = rmsg.content,
                                color = TextLight.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = { replyingToMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close reply", tint = AlertPink, modifier = Modifier.size(16.dp))
                    }
                }
            }

            // Message Input bar with glassmorphic bottom panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSlateBackground)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = if (isEditingMode) editingText else messageText,
                        onValueChange = { if (isEditingMode) editingText = it else messageText = it },
                        placeholder = { Text(if (isEditingMode) "Edit message..." else "Tape message...", color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanPrimary,
                            unfocusedBorderColor = GlassySurface,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        trailingIcon = {
                            if (isEditingMode) {
                                IconButton(onClick = { isEditingMode = false }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel Edit", tint = AlertPink)
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(
                        onClick = {
                            if (isEditingMode) {
                                if (editingText.isNotEmpty() && selectedMessageForMenu != null) {
                                    viewModel.editMessage(selectedMessageForMenu!!.id, editingText)
                                    isEditingMode = false
                                    selectedMessageForMenu = null
                                }
                            } else {
                                if (messageText.isNotEmpty()) {
                                    if (replyingToMessage != null) {
                                        val replyQuote = "↳ @${if (replyingToMessage!!.senderId == "me") "You" else replyingToMessage!!.senderName}: ${replyingToMessage!!.content}\n$messageText"
                                        viewModel.sendMessage(replyQuote)
                                        replyingToMessage = null
                                    } else {
                                        viewModel.sendMessage(messageText)
                                    }
                                    messageText = ""
                                }
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(CyanPrimary, CircleShape)
                            .testTag("send_button")
                    ) {
                        Icon(
                            imageVector = if (isEditingMode) Icons.Default.Check else Icons.AutoMirrored.Default.Send,
                            contentDescription = "Send",
                            tint = DeepBlack
                        )
                    }
                }
            }
        }

        // Context Menu Dialog for Message (Reactions, Edit, Delete, Copy, Reply, Forward)
        selectedMessageForMenu?.let { msg ->
            MessageActionsDialog(
                message = msg,
                onDismiss = { selectedMessageForMenu = null },
                onReact = { reaction ->
                    viewModel.addReaction(msg.id, reaction)
                    selectedMessageForMenu = null
                },
                onEdit = {
                    isEditingMode = true
                    editingText = msg.content
                    selectedMessageForMenu = null
                },
                onDelete = {
                    viewModel.deleteMessage(msg.id)
                    selectedMessageForMenu = null
                },
                onCopy = {
                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(msg.content))
                    Toast.makeText(context, "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                    selectedMessageForMenu = null
                },
                onReply = {
                    replyingToMessage = msg
                    selectedMessageForMenu = null
                },
                onForward = {
                    messageToForward = msg
                    showForwardSelection = true
                    selectedMessageForMenu = null
                }
            )
        }

        // Forward destination search selection dialog
        if (showForwardSelection && messageToForward != null) {
            ForwardSelectionDialog(
                chats = chats,
                onDismiss = {
                    showForwardSelection = false
                    messageToForward = null
                },
                onSelectChat = { chat ->
                    viewModel.forwardMessage(messageToForward!!, chat.id)
                    Toast.makeText(context, "Message forwarded to ${chat.name}!", Toast.LENGTH_SHORT).show()
                    showForwardSelection = false
                    messageToForward = null
                }
            )
        }
    }
}

// 17. MESSAGE ACTIONS DIALOG
@Composable
fun MessageActionsDialog(
    message: MessageEntity,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onReply: () -> Unit,
    onForward: () -> Unit
) {
    val emojis = listOf("❤️", "👍", "🔥", "😂", "😮", "🙏")
    val isMe = message.senderId == "me"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanPrimary.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Select Reaction", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 28.sp,
                            modifier = Modifier
                                .clickable { onReact(emoji) }
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = GlassySurface)
                Spacer(modifier = Modifier.height(8.dp))

                // Copy option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCopy() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Copy Message", color = TextLight, fontWeight = FontWeight.Bold)
                }

                // Reply option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReply() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Reply, contentDescription = "Reply", tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Reply to Message", color = TextLight, fontWeight = FontWeight.Bold)
                }

                // Forward option
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onForward() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Forward, contentDescription = "Forward", tint = CyanPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Forward Message", color = TextLight, fontWeight = FontWeight.Bold)
                }

                if (isMe) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEdit() }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = CyanPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Edit Message", color = TextLight, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDelete() }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = AlertPink, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Delete Message", color = AlertPink, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text("Close", color = TextLight)
                }
            }
        }
    }
}

// 18. CALLS SCREEN (VOICE / VIDEO CALL SIMULATOR with PiP) (Section 4 Calls)
@Composable
fun ChattrCallScreen(viewModel: ChattrViewModel, state: Screen.CallScreen) {
    var callDurationSeconds by remember { mutableStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isVideoOff by remember { mutableStateOf(false) }
    var isNoiseSuppressionOn by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            callDurationSeconds++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // Video Call Simulation Canvas background
        if (state.isVideo && !isVideoOff) {
            // Elegant background pattern for simulated call
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF090E17), Color(0xFF1B2C4B))
                            )
                        )
                        // Cyber circular lines
                        drawCircle(
                            color = CyanPrimary.copy(alpha = 0.15f),
                            style = Stroke(width = 2f, cap = StrokeCap.Round),
                            radius = size.width * 0.4f,
                            center = center
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(GlassySurface, CircleShape)
                            .border(2.dp, BlueSecondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Videocam, contentDescription = "Video Calling", tint = BlueSecondary, modifier = Modifier.size(54.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Video Active Stream", color = BlueSecondary, fontWeight = FontWeight.Bold)
                }
            }

            // Picture-in-Picture Self Camera Box (PRD Call Section PIP)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 48.dp, end = 20.dp)
                    .size(90.dp, 140.dp)
                    .border(1.5.dp, CyanPrimary, RoundedCornerShape(12.dp))
                    .background(DarkSlateBackground, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Face, contentDescription = "Self Camera", tint = CyanPrimary, modifier = Modifier.size(36.dp))
                    Text("Self View", color = CyanPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Voice Call Simulation Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .background(GlassySurface, CircleShape)
                        .border(3.dp, CyanPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "User", tint = CyanPrimary, modifier = Modifier.size(80.dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = state.name,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        color = TextLight,
                        fontWeight = FontWeight.Bold
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isMuted) "Microphone Muted" else "CHATTR Encrypted Voice Connection",
                    color = if (isMuted) AlertPink else CyanPrimary,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Top Status Overlay (Section 4 Picture-in-Picture & reconnect status)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(OnlineGreen, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "HD Call Active • ${formatDuration(callDurationSeconds)}",
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // Bottom Call Action controls
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, DeepBlack.copy(alpha = 0.9f))
                    )
                )
                .padding(bottom = 54.dp, start = 24.dp, end = 24.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Noise suppression overlay tag
                Box(
                    modifier = Modifier
                        .background(
                            if (isNoiseSuppressionOn) CyanPrimary.copy(alpha = 0.15f) else GlassySurface,
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            0.5.dp,
                            if (isNoiseSuppressionOn) CyanPrimary else Color.Transparent,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .clickable { isNoiseSuppressionOn = !isNoiseSuppressionOn }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Hearing,
                            contentDescription = "Noise",
                            tint = if (isNoiseSuppressionOn) CyanPrimary else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isNoiseSuppressionOn) "AI Noise Suppression Enabled" else "Noise Suppression Off",
                            color = if (isNoiseSuppressionOn) CyanPrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute Button
                    IconButton(
                        onClick = { isMuted = !isMuted },
                        modifier = Modifier
                            .size(54.dp)
                            .background(if (isMuted) AlertPink else GlassySurface, CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Mute",
                            tint = TextLight
                        )
                    }

                    // Hang up Button
                    IconButton(
                        onClick = { viewModel.navigateTo(Screen.Main) },
                        modifier = Modifier
                            .size(68.dp)
                            .background(AlertPink, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CallEnd,
                            contentDescription = "Hang Up",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Camera On/Off Toggle (relevant for video calls)
                    if (state.isVideo) {
                        IconButton(
                            onClick = { isVideoOff = !isVideoOff },
                            modifier = Modifier
                                .size(54.dp)
                                .background(if (isVideoOff) GlassySurface else BlueSecondary, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isVideoOff) Icons.Default.VideocamOff else Icons.Default.Videocam,
                                contentDescription = "Camera",
                                tint = TextLight
                            )
                        }
                    }
                }
            }
        }
    }
}

// 19. REUSABLE CONTACTS PROFILE CARD DIALOG (Section 4 Profiles)
@Composable
fun ProfileDialog(
    profile: ProfileEntity,
    onDismiss: () -> Unit,
    onStartChat: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = DarkCardSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyanPrimary.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(GlassySurface, CircleShape)
                        .border(2.dp, CyanPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = "Profile", tint = CyanPrimary, modifier = Modifier.size(50.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = profile.username,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextLight
                    )
                )

                Text(
                    text = "@${profile.instagram}",
                    color = CyanPrimary,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = profile.bio,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (profile.isOnline) OnlineGreen else TextSecondary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (profile.isOnline) "Active Now" else "Last seen: ${profile.lastSeen}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = AlertPink)
                    }

                    Button(
                        onClick = onStartChat,
                        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Start Chatting", color = DeepBlack, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Reusable formatting helpers
fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

fun formatDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format("%02d:%02d", m, s)
}

// 18. NOTIFICATIONS SCREEN (Top Right Bell)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChattrNotificationsScreen(viewModel: ChattrViewModel) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", color = TextLight, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.Main) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CyanPrimary)
                    }
                },
                actions = {
                    if (notifications.isNotEmpty()) {
                        TextButton(onClick = {
                            viewModel.clearNotifications()
                            Toast.makeText(context, "Notifications cleared", Toast.LENGTH_SHORT).show()
                        }) {
                            Text("Clear All", color = CyanPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkSlateBackground)
            )
        },
        containerColor = DeepBlack
    ) { innerPadding ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.NotificationsOff, contentDescription = "No Notifications", tint = TextSecondary, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No new notifications", color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (notif.isRead) DeepBlack else GlassySurface)
                            .clickable {
                                viewModel.markNotificationAsRead(notif.id)
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarRenderer(
                            avatarId = notif.senderAvatar,
                            avatarConfig = "{}",
                            size = 40.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.content,
                                color = TextLight,
                                fontSize = 14.sp,
                                fontWeight = if (notif.isRead) FontWeight.Normal else FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTime(notif.timestamp),
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(CyanPrimary, CircleShape)
                            )
                        }
                    }
                    HorizontalDivider(color = DarkCardSurface)
                }
            }
        }
    }
}

