package com.example.ui.screens

import android.app.Application
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.ModelEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.TokenViewModel
import com.example.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.delay

// ==========================================
// 1. SPLASH SCREEN / GATEKEEPER
// ==========================================
@Composable
fun SplashScreen(
    onTokenRequired: () -> Unit,
    onHomeRequired: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    
    var startAnimation by remember { mutableStateOf(false) }
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "Splash Alpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(1200) // Beautiful cinematic rest
        val hasToken = homeViewModel.currentToken.value.isNotEmpty()
        if (hasToken) {
            onHomeRequired()
        } else {
            onTokenRequired()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // Neon glowing badge logo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Surface)
                    .border(BorderStroke(1.dp, PrimaryAccent), RoundedCornerShape(20.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Terminal,
                    contentDescription = "Terminal Logo",
                    tint = PrimaryAccent,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "LOCAL AI HUB",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = TextPrimary,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "On-Device Open Source AI Sandbox",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = TextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = PrimaryAccent,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// ==========================================
// 2. TOKEN SETUP / ONBOARDING SCREEN
// ==========================================
@Composable
fun TokenSetupScreen(onAuthenticated: () -> Unit) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val tokenViewModel: TokenViewModel = viewModel(factory = factory)
    val tokenUiState by tokenViewModel.tokenState.collectAsStateWithLifecycle()

    var tokenInput by remember { mutableStateOf("") }
    var scaffoldErrorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(tokenUiState) {
        if (tokenUiState is TokenViewModel.TokenUiState.Error) {
            scaffoldErrorMessage = (tokenUiState as TokenViewModel.TokenUiState.Error).reason
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Secure Token",
                tint = PrimaryAccent,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "HuggingFace Pair Gate",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Provide an HF token (read or write permissions) to query HuggingFace REST endpoints and resolve model dimensions securely.",
                fontFamily = FontFamily.SansSerif,
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Text input container with dark border styling
            OutlinedTextField(
                value = tokenInput,
                onValueChange = { tokenInput = it },
                label = { Text("HuggingFace Access Token (hf_...)") },
                placeholder = { Text("hf_xxxxxx_xxxxxxxxxx") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = PrimaryAccent,
                    unfocusedLabelColor = TextSecondary,
                    cursorColor = PrimaryAccent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            scaffoldErrorMessage?.let { err ->
                Text(
                    text = err,
                    color = ErrorColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Submit Button
            Button(
                onClick = {
                    scaffoldErrorMessage = null
                    tokenViewModel.validateAndSaveToken(tokenInput) {
                        onAuthenticated()
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryAccent,
                    contentColor = Background
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = tokenUiState !is TokenViewModel.TokenUiState.Loading
            ) {
                if (tokenUiState is TokenViewModel.TokenUiState.Loading) {
                    CircularProgressIndicator(
                        color = Background,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Authenticate & Initialize",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Demo backdoor link
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable {
                        tokenInput = "hf_demo_sandbox_token"
                        tokenViewModel.validateAndSaveToken("hf_demo_sandbox_token") {
                            onAuthenticated()
                        }
                    }
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Bypass Demo",
                    tint = SecondaryAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Bypass with Demo sandbox credentials",
                    color = SecondaryAccent,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ==========================================
// 3. MAIN DOWNLOADS MANAGER SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsManagerScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val models by homeViewModel.allModels.collectAsStateWithLifecycle()
    val rawProgressMap by homeViewModel.activeDownloadsProgress.collectAsStateWithLifecycle()

    val downloadingModels = models.filter { it.downloadStatus in listOf("queued", "downloading", "checksum_verifying") }
    val readyModels = models.filter { it.isDownloaded }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Download Board",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Go Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live active downloads section
            item {
                Text(
                    text = "ACTIVE IN QUEUE (${downloadingModels.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryAccent,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            if (downloadingModels.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                            .background(Surface)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DownloadDone,
                            contentDescription = "No downloads",
                            tint = TextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No models currently in download queue",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(downloadingModels, key = { it.id }) { model ->
                    val liveProgress = rawProgressMap[model.id] ?: model.downloadProgress
                    DownloadProgressCard(
                        model = model,
                        progress = liveProgress,
                        onCancel = { homeViewModel.cancelDownload(model.id) }
                    )
                }
            }

            // Completed storage section
            item {
                Text(
                    text = "LOCAL ON-DEVICE MODULES (${readyModels.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryAccent,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            if (readyModels.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                            .background(Surface)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = "Empty Folder",
                            tint = TextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "0 bytes allocated on disk for models yet",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(readyModels, key = { it.id }) { model ->
                    OnDeviceModelCard(
                        model = model,
                        onDelete = { homeViewModel.deleteModel(model.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun DownloadProgressCard(
    model: ModelEntity,
    progress: Float,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
            .background(Surface)
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.displayName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Repo: ${model.hfRepoId}",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onCancel) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Cancel Download",
                    tint = ErrorColor
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Custom stylized progress indicators
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = when (model.downloadStatus) {
                    "queued" -> "QUEUED..."
                    "checksum_verifying" -> "VERIFYING SHA-256..."
                    else -> "DOWNLOADING [OkHttp Resolved]"
                },
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = PrimaryAccent
            )
            
            Text(
                text = "${(progress * 100).toInt()}%",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = progress.coerceIn(0f, 1f),
            color = PrimaryAccent,
            trackColor = BorderColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun OnDeviceModelCard(
    model: ModelEntity,
    onDelete: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
            .background(Surface)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = model.displayName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(SecondaryAccent.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = model.paramCount,
                        fontSize = 9.sp,
                        color = SecondaryAccent,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Size: ${(model.sizeBytes / (1024L * 1024L))} MB | Format: ${model.format.uppercase()}",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = TextSecondary
            )
        }

        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Weights",
                tint = ErrorColor
            )
        }
    }
}

// ==========================================
// 4. SETTINGS PANEL
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onLoggedOut: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    
    val currentToken by homeViewModel.currentToken.collectAsStateWithLifecycle()
    val totalSizeAllocated by homeViewModel.totalStorageBytes.collectAsStateWithLifecycle()

    var showClearConfirmation by remember { mutableStateOf(false) }

    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = {
                Text("Confirm Wipeout", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Text(
                    "You are about to erase all physical model weights binaries from the device storage. This cannot be undone.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorColor, contentColor = Background),
                    onClick = {
                        homeViewModel.clearAllWeights()
                        showClearConfirmation = false
                    }
                ) {
                    Text("Delete Weights", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel", color = TextPrimary)
                }
            },
            containerColor = Surface
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sandbox Settings",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Go Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            // HF Token card
            Text(
                text = "SECURITY BOUNDARY",
                fontSize = 11.sp,
                color = PrimaryAccent,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                    .background(Surface)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Active HF Token Key",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (currentToken.length > 10) currentToken.take(8) + "..." + currentToken.takeLast(4) else "Demo Active",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Storage board
            Text(
                text = "MEMORY ALLOCATION",
                fontSize = 11.sp,
                color = PrimaryAccent,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                    .background(Surface)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Allocated Storage Space",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )

                    Text(
                        text = "${(totalSizeAllocated / (1024L * 1024L))} MB",
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = SecondaryAccent,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Weights located under: /data/data/com.localAIhub/files/models/",
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Dangerous operations
            OutlinedButton(
                onClick = { showClearConfirmation = true },
                border = BorderStroke(1.dp, ErrorColor.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Clear Weights")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear All Model Weights", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    homeViewModel.logout {
                        onLoggedOut()
                    }
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceVariant, contentColor = TextPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Logout, contentDescription = "Log Out")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout & Clear Token", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Version Indicator
            Text(
                text = "Local AI Hub Sandbox Build v1.0.0\nSecure, Offline Edge-Inference Sandbox",
                textAlign = TextAlign.Center,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )
        }
    }
}
