package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.location.LocationTracker
import com.example.data.model.Trip
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.TripRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.MileageBottomBar
import com.example.ui.components.MileageNavTab
import com.example.ui.components.MileageTopBar
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.EditNoteDialog
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManualTripDialog
import com.example.ui.screens.MapScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.MileageTrackerTheme
import com.example.ui.theme.NightBg
import com.example.ui.theme.NightSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WalkMagentaGlow
import com.example.ui.theme.WalkPurpleAccent
import com.example.viewmodel.MileageViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MileageTrackerTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = Firebase.auth
    var currentUser by remember { mutableStateOf(auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            MileageTrackerApp(
                currentUserId = uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
fun MileageTrackerApp(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MileageViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MileageViewModel(
                    repository = TripRepository(db),
                    preferencesRepository = UserPreferencesRepository(app),
                    locationTracker = LocationTracker(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val tripsState by viewModel.tripsState.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val activeTracking by viewModel.activeTracking.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MileageNavTab.HOME.route

    val snackbarHostState = remember { SnackbarHostState() }
    var showSettings by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }
    var editingTrip by remember { mutableStateOf<Trip?>(null) }
    var selectedMapTripId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    fun navigateToTab(tab: MileageNavTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF100A24),
                        NightBg,
                        Color(0xFF070C1B)
                    )
                )
            )
    ) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                MileageTopBar(
                    onSettingsClick = { showSettings = true },
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    MileageBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = ::navigateToTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = NightSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MileageNavTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = WalkMagentaGlow,
                                    selectedTextColor = WalkMagentaGlow,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                    indicatorColor = WalkPurpleAccent.copy(alpha = 0.25f)
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = MileageNavTab.HOME.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(MileageNavTab.HOME.route) {
                            HomeScreen(
                                summary = summary,
                                activeTracking = activeTracking,
                                unit = preferences.distanceUnit,
                                isSaving = isSaving,
                                onStartTracking = viewModel::startTracking,
                                onStopAndSaveTracking = { viewModel.stopAndSaveTracking() },
                                onTogglePause = viewModel::togglePause,
                                onDiscardTracking = viewModel::discardActiveTracking,
                                onOpenManualTrip = { showManualDialog = true },
                                onPermissionDenied = viewModel::postMessage
                            )
                        }
                        composable(MileageNavTab.HISTORY.route) {
                            HistoryScreen(
                                tripsState = tripsState,
                                unit = preferences.distanceUnit,
                                onDeleteTrip = viewModel::deleteTrip,
                                onEditNote = { editingTrip = it },
                                onViewTripOnMap = { tripId ->
                                    selectedMapTripId = tripId
                                    navigateToTab(MileageNavTab.MAP)
                                },
                                onOpenManualTrip = { showManualDialog = true }
                            )
                        }
                        composable(MileageNavTab.MAP.route) {
                            MapScreen(
                                tripsState = tripsState,
                                activeTracking = activeTracking,
                                selectedTripId = selectedMapTripId,
                                unit = preferences.distanceUnit,
                                onSelectTripId = { selectedMapTripId = it },
                                onGoHome = { navigateToTab(MileageNavTab.HOME) }
                            )
                        }
                        composable(MileageNavTab.ABOUT.route) {
                            AboutScreen(
                                userEmail = userEmail,
                                summary = summary,
                                onSignOut = {
                                    signOut(credentialManager, scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            preferences = preferences,
            userEmail = userEmail,
            onSelectUnit = viewModel::setDistanceUnit,
            onToggleHighAccuracy = viewModel::setHighAccuracyGps,
            onSignOut = { signOut(credentialManager, scope) },
            onDismiss = { showSettings = false }
        )
    }

    if (showManualDialog) {
        ManualTripDialog(
            unit = preferences.distanceUnit,
            onSave = viewModel::saveManualTrip,
            onDismiss = { showManualDialog = false }
        )
    }

    editingTrip?.let { trip ->
        EditNoteDialog(
            trip = trip,
            onSaveNote = { newNote -> viewModel.updateTripNote(trip.id, newNote) },
            onDismiss = { editingTrip = null }
        )
    }
}
