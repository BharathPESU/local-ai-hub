package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                NavHost(
                    navController = navController,
                    startDestination = "splash",
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Splash Screen
                    composable("splash") {
                        SplashScreen(
                            onTokenRequired = {
                                navController.navigate("token_setup") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            },
                            onHomeRequired = {
                                navController.navigate("home") {
                                    popUpTo("splash") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 2. Security HF Token Setup Screen
                    composable("token_setup") {
                        TokenSetupScreen(
                            onAuthenticated = {
                                navController.navigate("home") {
                                    popUpTo("token_setup") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. Main Operational Hub
                    composable("home") {
                        HomeTabContainer(
                            onNavigateToDownloads = { navController.navigate("downloads") },
                            onNavigateToSettings = { navController.navigate("settings") },
                            onNavigateToTextInference = { navController.navigate("infer/text") },
                            onNavigateToVisionInference = { navController.navigate("infer/vision") },
                            onNavigateToSpeechInference = { navController.navigate("infer/speech") }
                        )
                    }

                    // 4. Download Manager Board
                    composable("downloads") {
                        DownloadsManagerScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 5. Settings Screen
                    composable("settings") {
                        SettingsScreen(
                            onNavigateBack = { navController.popBackStack() },
                            onLoggedOut = {
                                navController.navigate("token_setup") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }

                    // 6. Text Inference console screen
                    composable("infer/text") {
                        TextInferenceScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 7. Vision VQA console screen
                    composable("infer/vision") {
                        VisionInferenceScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // 8. Speech-to-Text transcript screen
                    composable("infer/speech") {
                        SpeechInferenceScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
