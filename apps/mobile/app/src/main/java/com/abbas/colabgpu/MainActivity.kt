package com.abbas.colabgpu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abbas.colabgpu.ui.screens.*
import com.abbas.colabgpu.ui.theme.AbbasColabGpuTheme
import com.abbas.colabgpu.ui.theme.AccentGreen
import com.abbas.colabgpu.ui.theme.DarkBackground
import com.abbas.colabgpu.ui.theme.DarkSurface
import com.abbas.colabgpu.ui.viewmodel.MainViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            AbbasColabGpuTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AbbasAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "الرئيسية", Icons.Default.Home)
    object TtsStudio : Screen("tts", "توليد النص", Icons.Default.RecordVoiceOver)
    object Conversion : Screen("conversion", "تغيير الصوت", Icons.Default.GraphicEq)
    object Training : Screen("training", "تدريب نموذج", Icons.Default.Psychology)
    object Drive : Screen("drive", "النماذج", Icons.Default.FolderZip)
    object Settings : Screen("settings", "الإعدادات", Icons.Default.Settings)
}

@Composable
fun AbbasAppScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
    val snackbarHostState = remember { SnackbarHostState() }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val authCode = account?.serverAuthCode
            if (!authCode.isNullOrEmpty()) {
                viewModel.handleGoogleSignInCode(authCode)
            } else {
                viewModel.launchGoogleOAuthWeb(context)
            }
        } catch (e: Exception) {
            viewModel.launchGoogleOAuthWeb(context)
        }
    }

    val startGoogleSignIn = {
        try {
            val client = viewModel.getGoogleSignInClient(context)
            googleSignInLauncher.launch(client.signInIntent)
        } catch (e: Exception) {
            viewModel.launchGoogleOAuthWeb(context)
        }
    }

    val bottomNavItems = listOf(
        Screen.Dashboard,
        Screen.TtsStudio,
        Screen.Conversion,
        Screen.Training,
        Screen.Drive,
        Screen.Settings
    )

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { err ->
            snackbarHostState.showSnackbar(err)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface
            ) {
                bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Dashboard.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DarkBackground,
                            selectedTextColor = AccentGreen,
                            indicatorColor = AccentGreen
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = DarkBackground
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route
            ) {
                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        uiState = uiState,
                        onStartWizard = { viewModel.runAutoQuickStartWizard() },
                        onTestGpu = { viewModel.testGpu() },
                        onProvisionGpu = { viewModel.provisionGpu() },
                        onDeleteRuntime = { viewModel.deleteRuntime() },
                        onNavigateToTts = { navController.navigate(Screen.TtsStudio.route) },
                        onNavigateToConversion = { navController.navigate(Screen.Conversion.route) },
                        onNavigateToTraining = { navController.navigate(Screen.Training.route) },
                        onNavigateToDrive = { navController.navigate(Screen.Drive.route) },
                        onGoogleSignIn = startGoogleSignIn
                    )
                }

                composable(Screen.TtsStudio.route) {
                    TtsStudioScreen(
                        uiState = uiState,
                        onGenerateTts = { text, model, lang, speed, pitch ->
                            viewModel.generateTts(text, model, lang, speed, pitch)
                        }
                    )
                }

                composable(Screen.Conversion.route) {
                    VoiceConversionScreen(
                        uiState = uiState,
                        onConvertAudio = { base64, model, pitch ->
                            viewModel.convertAudio(base64, model, pitch)
                        }
                    )
                }

                composable(Screen.Training.route) {
                    ModelTrainerScreen(
                        uiState = uiState,
                        onTrainModel = { name, epochs, batchSize, base64 ->
                            viewModel.trainModel(name, epochs, batchSize, base64)
                        },
                        onStopTrainingPolling = { viewModel.stopTrainingPolling() }
                    )
                }

                composable(Screen.Drive.route) {
                    DriveModelsScreen(
                        uiState = uiState,
                        onRefresh = { viewModel.fetchVoiceModels() }
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        uiState = uiState,
                        onSaveServerUrl = { url -> viewModel.updateServerUrl(url) },
                        onRefreshAuth = { viewModel.fetchAuthStatus() },
                        onGoogleSignIn = startGoogleSignIn,
                        onGoogleOAuthWeb = { viewModel.launchGoogleOAuthWeb(context) },
                        onLogout = { viewModel.logout() }
                    )
                }
            }
        }
    }
}
