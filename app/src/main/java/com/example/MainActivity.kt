package com.example

import android.app.Application
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.ZurheeAiService
import com.example.data.model.CardioAssessmentDoc
import com.example.data.repository.GoogleAuthHelper
import com.example.data.repository.ZurheeFirestoreRepository
import com.example.firebase.configureAppCheck
import com.example.ui.UiState
import com.example.ui.ZurheeDestination
import com.example.ui.ZurheeViewModel
import com.example.ui.components.MedicalGridBackground
import com.example.ui.components.ZurheeBrandLogo
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AssessmentScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RecommendationsScreen
import com.example.ui.screens.ResultsDashboardScreen
import com.example.ui.theme.BrightElectricBlue
import com.example.ui.theme.CardFrostedSolid
import com.example.ui.theme.ElectricCobalt
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassWhiteStrong
import com.example.ui.theme.IceCanvasTop
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftLavenderBlue
import com.example.ui.theme.TextOnBlue
import com.example.ui.theme.ZurheeMedTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST run before setContent, ViewModels, or any Firebase operation
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            ZurheeMedTheme {
                AppNavigation()
            }
        }
    }
}

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: ZurheeViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) as Application
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        ZurheeViewModel(
                            repository = ZurheeFirestoreRepository(db),
                            aiService = ZurheeAiService(),
                            currentUserId = uid,
                            userDisplayName = user.displayName ?: "Зүрхээ мэд хэрэглэгч",
                            userEmail = user.email
                        )
                    }
                }
            )
            MainZurheeShell(
                viewModel = viewModel,
                userDisplayName = user.displayName ?: "Зүрхээ мэд хэрэглэгч",
                userEmail = user.email
            )
        }
    }
}

@Composable
fun MainZurheeShell(
    viewModel: ZurheeViewModel,
    userDisplayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val selectedAssessmentId by viewModel.selectedAssessmentId.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val assessmentsState by viewModel.assessmentsState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.chatMessagesState.collectAsStateWithLifecycle()
    val aiChatState by viewModel.aiChatState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmittingAssessment.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val actionNotice by viewModel.actionNotice.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionError, actionNotice) {
        val msg = actionError ?: actionNotice
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearNotices()
        }
    }

    val assessments: List<CardioAssessmentDoc> =
        (assessmentsState as? UiState.Success)?.data.orEmpty()
    val latestAssessment = assessments.firstOrNull()
    val activeAssessment = assessments.firstOrNull { it.id == selectedAssessmentId } ?: latestAssessment
    val profile = (profileState as? UiState.Success)?.data
    val messages = (chatMessagesState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        val mobileDestinations = listOf(
            ZurheeDestination.HOME,
            ZurheeDestination.ASSESSMENT,
            ZurheeDestination.AI_CHAT,
            ZurheeDestination.PROFILE
        )

        val desktopDestinations = listOf(
            ZurheeDestination.HOME,
            ZurheeDestination.ASSESSMENT,
            ZurheeDestination.RESULTS,
            ZurheeDestination.AI_CHAT,
            ZurheeDestination.RECOMMENDATIONS,
            ZurheeDestination.PROFILE
        )

        Scaffold(
            containerColor = IceCanvasTop,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 14.dp,
                                    shape = RoundedCornerShape(999.dp),
                                    ambientColor = BrightElectricBlue.copy(alpha = 0.14f)
                                ),
                            shape = RoundedCornerShape(999.dp),
                            color = GlassWhiteStrong,
                            border = BorderStroke(1.dp, Color.White)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                mobileDestinations.forEach { dest ->
                                    val selected = currentDestination == dest ||
                                        (dest == ZurheeDestination.ASSESSMENT && currentDestination == ZurheeDestination.RESULTS) ||
                                        (dest == ZurheeDestination.AI_CHAT && currentDestination == ZurheeDestination.RECOMMENDATIONS)
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) SoftLavenderBlue else Color.Transparent
                                            )
                                            .clickable { viewModel.navigateTo(dest) }
                                            .testTag("nav_${dest.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = destinationIcon(dest, selected),
                                            contentDescription = dest.labelMn,
                                            tint = if (selected) BrightElectricBlue else SecondaryText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            MedicalGridBackground(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        Surface(
                            color = CardFrostedSolid.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, GlassBorder),
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(108.dp)
                        ) {
                            NavigationRail(
                                containerColor = Color.Transparent,
                                header = {
                                    Box(
                                        modifier = Modifier
                                            .statusBarsPadding()
                                            .padding(vertical = 12.dp)
                                    ) {
                                        ZurheeBrandLogo(compact = true)
                                    }
                                }
                            ) {
                                desktopDestinations.forEach { dest ->
                                    val selected = currentDestination == dest
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = destinationIcon(dest, selected),
                                                contentDescription = dest.labelMn
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.labelMn,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = TextOnBlue,
                                            selectedTextColor = BrightElectricBlue,
                                            unselectedIconColor = SecondaryText,
                                            unselectedTextColor = SecondaryText,
                                            indicatorColor = BrightElectricBlue
                                        ),
                                        modifier = Modifier.testTag("rail_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (currentDestination) {
                            ZurheeDestination.HOME -> LandingScreen(
                                latestAssessment = latestAssessment,
                                onStartAssessment = { viewModel.navigateTo(ZurheeDestination.ASSESSMENT) },
                                onOpenLatestResult = { id -> viewModel.selectAssessmentForDashboard(id) },
                                onOpenAiAssistant = { viewModel.navigateTo(ZurheeDestination.AI_CHAT) },
                                onOpenRecommendations = { viewModel.navigateTo(ZurheeDestination.RECOMMENDATIONS) },
                                onOpenProfile = { viewModel.navigateTo(ZurheeDestination.PROFILE) }
                            )

                            ZurheeDestination.ASSESSMENT -> AssessmentScreen(
                                isSubmitting = isSubmitting,
                                errorMessage = actionError,
                                onSubmitAssessment = { input -> viewModel.submitAssessment(input) },
                                onNavigateBack = { viewModel.navigateBack() }
                            )

                            ZurheeDestination.RESULTS -> ResultsDashboardScreen(
                                assessment = activeAssessment,
                                onStartNewAssessment = { viewModel.navigateTo(ZurheeDestination.ASSESSMENT) },
                                onExplainWithAi = { assessment -> viewModel.askAiFromResults(assessment) },
                                onOpenRecommendations = { viewModel.navigateTo(ZurheeDestination.RECOMMENDATIONS) },
                                onNavigateBack = { viewModel.navigateBack() }
                            )

                            ZurheeDestination.AI_CHAT -> AiAssistantScreen(
                                messages = messages,
                                aiChatState = aiChatState,
                                latestAssessment = activeAssessment,
                                consentShareAssessment = profile?.shareAssessmentWithAi ?: true,
                                onSendMessage = { q -> viewModel.sendChatMessage(q) },
                                onDismissError = { viewModel.dismissAiError() },
                                onClearHistory = { viewModel.clearChatHistory() },
                                onOpenRecommendations = { viewModel.navigateTo(ZurheeDestination.RECOMMENDATIONS) },
                                onNavigateBack = { viewModel.navigateBack() }
                            )

                            ZurheeDestination.RECOMMENDATIONS -> RecommendationsScreen(
                                latestAssessment = activeAssessment,
                                onNavigateBack = { viewModel.navigateBack() }
                            )

                            ZurheeDestination.PROFILE -> {
                                if (assessmentsState is UiState.Loading && profileState is UiState.Loading) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = BrightElectricBlue)
                                    }
                                } else {
                                    ProfileScreen(
                                        userDisplayName = userDisplayName,
                                        userEmail = userEmail,
                                        profile = profile,
                                        assessments = assessments,
                                        onSelectAssessment = { id -> viewModel.selectAssessmentForDashboard(id) },
                                        onDeleteAssessment = { id -> viewModel.deleteAssessment(id) },
                                        onToggleShareWithAi = { consent -> viewModel.updateShareAssessmentConsent(consent) },
                                        onDeleteAllData = {
                                            viewModel.deleteAllUserData {
                                                GoogleAuthHelper.signOut(
                                                    credentialManager = credentialManager,
                                                    scope = scope
                                                )
                                            }
                                        },
                                        onSignOut = {
                                            GoogleAuthHelper.signOut(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        },
                                        onNavigateBack = { viewModel.navigateBack() }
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

private fun destinationIcon(dest: ZurheeDestination, selected: Boolean) = when (dest) {
    ZurheeDestination.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    ZurheeDestination.ASSESSMENT -> if (selected) Icons.Rounded.Assessment else Icons.Outlined.Assessment
    ZurheeDestination.RESULTS -> if (selected) Icons.Rounded.Analytics else Icons.Outlined.Analytics
    ZurheeDestination.AI_CHAT -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
    ZurheeDestination.RECOMMENDATIONS -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
    ZurheeDestination.PROFILE -> if (selected) Icons.Rounded.Person else Icons.Outlined.Person
}
