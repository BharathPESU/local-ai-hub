package com.example.ui.screens

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.ModelEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.HomeViewModel
import com.example.ui.viewmodel.InferenceViewModel
import com.example.ui.viewmodel.ViewModelFactory
import java.io.InputStream

// ==========================================
// 1. HOME TAB CONTAINER / PORTAL
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTabContainer(
    onNavigateToDownloads: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTextInference: () -> Unit,
    onNavigateToVisionInference: () -> Unit,
    onNavigateToSpeechInference: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    
    val allModels by homeViewModel.allModels.collectAsStateWithLifecycle()
    val textModels by homeViewModel.textModels.collectAsStateWithLifecycle()
    val visionModels by homeViewModel.visionModels.collectAsStateWithLifecycle()
    val speechModels by homeViewModel.speechModels.collectAsStateWithLifecycle()
    val activeProgressMap by homeViewModel.activeDownloadsProgress.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }
    val activeDownloadsCount = allModels.count { it.downloadStatus in listOf("queued", "downloading", "checksum_verifying") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Terminal,
                            contentDescription = "Logo",
                            tint = PrimaryAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Local AI Hub",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 19.sp
                        )
                    }
                },
                actions = {
                    // Downloads screen shortcut
                    Box(modifier = Modifier.clickable { onNavigateToDownloads() }.padding(8.dp)) {
                        BadgedBox(
                            badge = {
                                if (activeDownloadsCount > 0) {
                                    Badge(containerColor = PrimaryAccent, contentColor = Background) {
                                        Text(text = activeDownloadsCount.toString(), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Downloads board",
                                tint = TextPrimary
                            )
                        }
                    }

                    // Settings screen shortcut
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Sandbox Settings",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Surface,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ChatBubbleOutline, "Text Models") },
                    label = { Text("Text-to-Text", fontFamily = FontFamily.SansSerif, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryAccent,
                        selectedTextColor = PrimaryAccent,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BorderColor
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PhotoCamera, "Vision Models") },
                    label = { Text("Vision-to-Text", fontFamily = FontFamily.SansSerif, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryAccent,
                        selectedTextColor = PrimaryAccent,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BorderColor
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.MicNone, "Speech Models") },
                    label = { Text("Speech-to-Text", fontFamily = FontFamily.SansSerif, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryAccent,
                        selectedTextColor = PrimaryAccent,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BorderColor
                    )
                )
            }
        },
        containerColor = Background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            when (selectedTab) {
                0 -> CategoryTabContent(
                    categoryName = "TEXT-TO-TEXT INFRA",
                    models = textModels,
                    activeProgressMap = activeProgressMap,
                    onDownload = { homeViewModel.triggerDownload(it) },
                    onCancelDownload = { homeViewModel.cancelDownload(it) },
                    onDelete = { homeViewModel.deleteModel(it) },
                    onOpenSandbox = onNavigateToTextInference
                )
                1 -> CategoryTabContent(
                    categoryName = "VISION-TO-TEXT INFRA",
                    models = visionModels,
                    activeProgressMap = activeProgressMap,
                    onDownload = { homeViewModel.triggerDownload(it) },
                    onCancelDownload = { homeViewModel.cancelDownload(it) },
                    onDelete = { homeViewModel.deleteModel(it) },
                    onOpenSandbox = onNavigateToVisionInference
                )
                2 -> CategoryTabContent(
                    categoryName = "SPEECH-TO-TEXT INFRA",
                    models = speechModels,
                    activeProgressMap = activeProgressMap,
                    onDownload = { homeViewModel.triggerDownload(it) },
                    onCancelDownload = { homeViewModel.cancelDownload(it) },
                    onDelete = { homeViewModel.deleteModel(it) },
                    onOpenSandbox = onNavigateToSpeechInference
                )
            }
        }
    }
}

@Composable
fun CategoryTabContent(
    categoryName: String,
    models: List<ModelEntity>,
    activeProgressMap: Map<String, Float>,
    onDownload: (String) -> Unit,
    onCancelDownload: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenSandbox: () -> Unit
) {
    val downloadedModels = models.filter { it.isDownloaded }
    val readyModelName = downloadedModels.firstOrNull()?.displayName

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Active runner panel if at least one model is downloaded
        item {
            Text(
                text = categoryName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryAccent,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                    .background(Surface)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (downloadedModels.isEmpty()) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = "No local model",
                        tint = TextSecondary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sandbox Dormant",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Download a model below to unlock offline local on-device execution.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SecondaryAccent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OFFLINE ENGINE LOADED",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = SecondaryAccent
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = readyModelName ?: "Ready Model",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Format: GGUF/ONNX low-overhead weights loaded in RAM.",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent, contentColor = Background),
                        shape = RoundedCornerShape(8.dp),
                        onClick = onOpenSandbox,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Launch, contentDescription = "Open")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Inference Console", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        // Supported models heading
        item {
            Text(
                text = "SUPPORTED HUGGINGFACE MODELS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        items(models) { model ->
            val downloadProgress = activeProgressMap[model.id] ?: model.downloadProgress
            HuggingFaceModelCard(
                model = model,
                downProgress = downloadProgress,
                onDownload = { onDownload(model.id) },
                onCancelDownload = { onCancelDownload(model.id) },
                onDelete = { onDelete(model.id) }
            )
        }
    }
}

@Composable
fun HuggingFaceModelCard(
    model: ModelEntity,
    downProgress: Float,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDelete: () -> Unit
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
                            .background(PrimaryAccent.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = model.format.uppercase(),
                            fontSize = 8.sp,
                            color = PrimaryAccent,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Repo ID: ${model.hfRepoId}",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Size: ${(model.sizeBytes / (1024L * 1024L))}MB | Parameters: ${model.paramCount}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Action widgets based on download model status
            when (model.downloadStatus) {
                "completed" -> {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete weights",
                            tint = ErrorColor
                        )
                    }
                }
                "queued", "downloading", "checksum_verifying" -> {
                    IconButton(onClick = onCancelDownload) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel download",
                            tint = ErrorColor
                        )
                    }
                }
                else -> {
                    IconButton(onClick = onDownload) {
                        Icon(
                            imageVector = Icons.Default.FileDownload,
                            contentDescription = "Download model",
                            tint = PrimaryAccent
                        )
                    }
                }
            }
        }

        // Show downloading bar inside card if active
        if (model.downloadStatus in listOf("queued", "downloading", "checksum_verifying")) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (model.downloadStatus == "checksum_verifying") "VERIFYING SHA-256..." else "DOWNLOADING WEIGHTS...",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    color = PrimaryAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${(downProgress * 100).toInt()}%",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = downProgress.coerceIn(0f, 1f),
                color = PrimaryAccent,
                trackColor = BorderColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
        }
    }
}

// ==========================================
// 2. TEXT CHAT PLAYGROUND SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextInferenceScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val infViewModel: InferenceViewModel = viewModel(factory = factory)
    
    val selectedModel by infViewModel.selectedTextModel.collectAsStateWithLifecycle()
    val messages by infViewModel.textMessages.collectAsStateWithLifecycle()
    val textInput by infViewModel.textInput.collectAsStateWithLifecycle()
    val isGenerating by infViewModel.isTextGenerating.collectAsStateWithLifecycle()
    val streamingChunk by infViewModel.streamingTextOutput.collectAsStateWithLifecycle()

    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val textModels by homeViewModel.textModels.collectAsStateWithLifecycle()
    val downloadedTextModels = textModels.filter { it.isDownloaded }

    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current

    // Auto scroll chat to the bottom as new lines streams in
    LaunchedEffect(messages.size, streamingChunk) {
        if (messages.isNotEmpty() || streamingChunk.isNotEmpty()) {
            val lastIndex = if (streamingChunk.isNotEmpty()) messages.size else messages.size - 1
            if (lastIndex >= 0) {
                listState.animateScrollToItem(lastIndex)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Text Sandpit",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 17.sp
                        )
                        selectedModel?.let {
                            Text(
                                text = "Running: ${it.displayName}",
                                color = SecondaryAccent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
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
                actions = {
                    // Chat cleaning broom
                    IconButton(onClick = { infViewModel.clearChat() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Clear Chat History",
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
        ) {
            // Dropdown switcher of downloaded TEXT models
            if (downloadedTextModels.size > 1) {
                var expandedDropdown by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface)
                        .clickable { expandedDropdown = true }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SwitchAccount, "Switch and swap", tint = PrimaryAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selectedModel?.displayName ?: "Swap models...",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Icon(Icons.Default.ArrowDropDown, "Expand", tint = TextSecondary)

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.background(Surface)
                    ) {
                        downloadedTextModels.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model.displayName, fontFamily = FontFamily.Monospace, color = TextPrimary, fontSize = 13.sp) },
                                onClick = {
                                    infViewModel.selectModel("text", model)
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // Message Bubble list scrollbox
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (messages.isEmpty() && streamingChunk.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = "No messaging",
                            tint = BorderColor,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Offline Prompt Playground",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Send a prompt to begin streaming GGUF LlamaCpp/MediaPipe edge-evaluations.",
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            color = TextSecondary,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp)
                    ) {
                        items(messages) { message ->
                            ChatBubbleItem(
                                role = message.role,
                                content = message.content
                            )
                        }

                        // Stream content holder
                        if (streamingChunk.isNotEmpty()) {
                            item {
                                ChatBubbleItem(
                                    role = "assistant",
                                    content = streamingChunk,
                                    isStreamingNow = true
                                )
                            }
                        }
                    }
                }
            }

            // IME keyboard-aware Prompt control panel at bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Surface)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { infViewModel.textInput.value = it },
                    placeholder = { Text("Offline query prompt...", fontSize = 13.sp) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BorderColor,
                        unfocusedBorderColor = BorderColor,
                        focusedContainerColor = Background,
                        unfocusedContainerColor = Background,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        keyboardController?.hide()
                        infViewModel.sendTextMessage()
                    },
                    modifier = Modifier
                        .background(PrimaryAccent, CircleShape)
                        .size(44.dp),
                    enabled = textInput.isNotBlank() && !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            color = Background,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send prompt",
                            tint = Background,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(
    role: String,
    content: String,
    isStreamingNow: Boolean = false
) {
    val isUser = role == "user"
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bg = if (isUser) PrimaryAccent else Surface
    val borderStroke = if (isUser) null else BorderStroke(1.dp, BorderColor)
    val cornerRadius = if (isUser) {
        RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp)
    } else {
        RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(cornerRadius)
                .then(if (borderStroke != null) Modifier.border(borderStroke, cornerRadius) else Modifier)
                .background(bg)
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = if (isUser) "PROMPT" else "ENGINE RESPONSE [OFFLINE]",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    color = if (isUser) Background.copy(alpha = 0.8f) else SecondaryAccent,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                Text(
                    text = content,
                    color = if (isUser) Background else TextPrimary,
                    fontSize = 13.sp,
                    fontFamily = if (isUser) FontFamily.SansSerif else FontFamily.Monospace,
                    lineHeight = 18.sp
                )

                if (isStreamingNow) {
                    Spacer(modifier = Modifier.height(6.dp))
                    // Bouncing terminal streaming cursor indicator
                    Box(
                        modifier = Modifier
                            .size(6.dp, 12.dp)
                            .background(PrimaryAccent)
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. VISION QA PLAYGROUND SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisionInferenceScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val infViewModel: InferenceViewModel = viewModel(factory = factory)

    val selectedModel by infViewModel.selectedVisionModel.collectAsStateWithLifecycle()
    val rawImageBitmap by infViewModel.visionImageBitmap.collectAsStateWithLifecycle()
    val promptText by infViewModel.visionPromptText.collectAsStateWithLifecycle()
    val isGenerating by infViewModel.isVisionGenerating.collectAsStateWithLifecycle()
    val responseText by infViewModel.visionResponseText.collectAsStateWithLifecycle()

    val keyboardController = LocalSoftwareKeyboardController.current

    // Activities for picking custom image file bounds
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                infViewModel.setVisionImage(bitmap)
            } catch (e: Exception) {
                Toast.makeText(context, "Error reading image: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Vision Sandpit",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 17.sp
                        )
                        selectedModel?.let {
                            Text(
                                text = "Engine: ${it.displayName}",
                                color = SecondaryAccent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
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
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Image Visual Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                    .background(Surface)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (rawImageBitmap != null) {
                    Image(
                        bitmap = rawImageBitmap!!.asImageBitmap(),
                        contentDescription = "User selected photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Select a Photo",
                            tint = TextSecondary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Click to assign a local image tensor",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Easy demo testing button inside visual container
                        Box(
                            modifier = Modifier
                                .border(BorderStroke(1.dp, PrimaryAccent), RoundedCornerShape(4.dp))
                                .clickable {
                                    // Generate a custom dummy bitmap to let visual QA function cleanly on emulator
                                    val conf = Bitmap.Config.ARGB_8888
                                    val bmp = Bitmap.createBitmap(400, 400, conf)
                                    bmp.eraseColor(0xFFA78BFA.toInt()) // Deep Lavender Solid
                                    infViewModel.setVisionImage(bmp)
                                }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Load Emulator Sample Color Plate",
                                color = PrimaryAccent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Vision Prompt Input Text Box
            OutlinedTextField(
                value = promptText,
                onValueChange = { infViewModel.visionPromptText.value = it },
                label = { Text("What would you like to ask the vision engine?") },
                placeholder = { Text("Describe the objects or colors in this image...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryAccent,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = PrimaryAccent,
                    unfocusedLabelColor = TextSecondary
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Execution Button
            Button(
                onClick = {
                    keyboardController?.hide()
                    infViewModel.runVisionInference()
                },
                enabled = rawImageBitmap != null && promptText.isNotBlank() && !isGenerating,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryAccent, contentColor = Background),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(color = Background, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Run")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Execute Local ONNX VQA", fontWeight = FontWeight.Bold)
                }
            }

            // Monospace Output Box
            if (responseWithText(isGenerating, responseText)) {
                Spacer(modifier = Modifier.height(24.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(8.dp))
                        .background(Surface)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "CONSOLE TERMINAL OUTPUT",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryAccent,
                            fontSize = 9.sp
                        )

                        // Copy to Clipboard Action
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Clipboard Copy",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable {
                                    val api = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("vqa_out", responseText)
                                    api.setPrimaryClip(clip)
                                    Toast.makeText(context, "Terminal logs copied!", Toast.LENGTH_SHORT).show()
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isGenerating) "[Initializing ONNX session weights in background...]" else responseText,
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

private fun responseWithText(isGenerating: Boolean, logs: String): Boolean {
    return isGenerating || logs.isNotEmpty()
}

// ==========================================
// 4. SPEECH TRANSCRIPT PLAYGROUND SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeechInferenceScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ViewModelFactory(context.applicationContext as Application) }
    val infViewModel: InferenceViewModel = viewModel(factory = factory)

    val selectedModel by infViewModel.selectedSpeechModel.collectAsStateWithLifecycle()
    val isRecording by infViewModel.isRecordingSpeech.collectAsStateWithLifecycle()
    val micStrength by infViewModel.speechMicVolume.collectAsStateWithLifecycle()
    val recordSeconds by infViewModel.speechRecordingTimer.collectAsStateWithLifecycle()
    val isProcessing by infViewModel.isSpeechProcessing.collectAsStateWithLifecycle()
    val transcriptText by infViewModel.speechResultTranscript.collectAsStateWithLifecycle()

    // Request RECORD_AUDIO Permission bounds
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            infViewModel.toggleSpeechRecording()
        } else {
            Toast.makeText(context, "Microphone access is required to capture speech waveform", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Speech Sandpit",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 17.sp
                        )
                        selectedModel?.let {
                            Text(
                                text = "Engine: ${it.displayName}",
                                color = SecondaryAccent,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp
                            )
                        }
                    }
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
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Volume wave pulsation visualizer
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp)
            ) {
                // Infinite breath pulsing ring outline behind mic
                val scaleFactor by animateFloatAsState(
                    targetValue = if (isRecording) 1.25f + micStrength else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessLow),
                    label = "Pulse Outline scale"
                )

                Box(
                    modifier = Modifier
                        .size(114.dp)
                        .clip(CircleShape)
                        .background(
                            if (isRecording) ErrorColor.copy(alpha = 0.15f) else PrimaryAccent.copy(alpha = 0.11f)
                        )
                        .border(
                            BorderStroke(
                                2.dp,
                                if (isRecording) ErrorColor.copy(alpha = 0.5f) else PrimaryAccent.copy(alpha = 0.3f)
                            ),
                            CircleShape
                        )
                        .align(Alignment.Center)
                )

                // Large Interactive Mic FAB
                Button(
                    onClick = {
                        // Check or launch permissions request
                        permissionLauncher.launch(android.Manifest.permission.RECORD_AUDIO)
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) ErrorColor else PrimaryAccent,
                        contentColor = Background
                    ),
                    modifier = Modifier
                        .size(92.dp)
                        .align(Alignment.Center)
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Mic Trigger Button",
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Waveform bar visualizer
            if (isRecording) {
                Text(
                    text = "RECORDING RAW WAVEFORM... [${recordSeconds}s / 12s]",
                    fontFamily = FontFamily.Monospace,
                    color = ErrorColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(40.dp)
                ) {
                    // Generate highly active interactive vertical wave bars
                    val totalBars = 9
                    for (i in 0 until totalBars) {
                        // Dynamically scale wave height per bar
                        val multiplier = remember(i) { 0.4f + (Math.random().toFloat() * 0.6f) }
                        val densityBarHeight = (micStrength * 36f * multiplier).coerceIn(4f, 40f).dp

                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(densityBarHeight)
                                .clip(RoundedCornerShape(3.dp))
                                .background(ErrorColor)
                        )
                    }
                }
            } else if (isProcessing) {
                Text(
                    text = "DECODING AUDIO WITH WHISPER ONNX...",
                    fontFamily = FontFamily.Monospace,
                    color = PrimaryAccent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                CircularProgressIndicator(color = PrimaryAccent, strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
            } else {
                Text(
                    text = "Tap to record voice audio",
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    fontSize = 14.sp
                )
                Text(
                    text = "Your speech is recorded in raw 16kHz PCM offline",
                    fontFamily = FontFamily.Monospace,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Transcript visual terminal box (when complete)
            if (transcriptText.isNotEmpty() && !isRecording && !isProcessing) {
                Spacer(modifier = Modifier.height(40.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(8.dp))
                        .background(Surface)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "WHISPER TRANSCRIPT OUTPUT",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryAccent,
                            fontSize = 9.sp
                        )

                        IconButton(
                            modifier = Modifier.size(20.dp),
                            onClick = {
                                val api = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("speech_out", transcriptText)
                                api.setPrimaryClip(clip)
                                Toast.makeText(context, "Transcript copied to clipboard!", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Transcript",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "\"$transcriptText\"",
                        fontFamily = FontFamily.Monospace,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }
    }
}
