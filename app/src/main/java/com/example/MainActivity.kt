package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.StudioRepository
import com.example.ui.components.SkLogoBadge
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BookingScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.screens.StudioContactScreen
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.DeepGoldContainer
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SKPhotographyTheme
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.WarmSilver
import com.example.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_HOME = "home"
private const val ROUTE_SERVICES = "services"
private const val ROUTE_GALLERY = "gallery"
private const val ROUTE_BOOKING = "booking"
private const val ROUTE_STUDIO = "studio"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val studioDestinations = listOf(
    NavDestinationItem(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestinationItem(ROUTE_SERVICES, R.string.nav_services, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    NavDestinationItem(ROUTE_GALLERY, R.string.nav_gallery, Icons.Rounded.Collections, Icons.Outlined.Collections),
    NavDestinationItem(ROUTE_BOOKING, R.string.nav_booking, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavDestinationItem(ROUTE_STUDIO, R.string.nav_contact, Icons.Rounded.Storefront, Icons.Outlined.Storefront)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            SKPhotographyTheme {
                SKPhotographyRoot()
            }
        }
    }
}

@Composable
private fun SKPhotographyRoot() {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener drives transition automatically */ })
    } else {
        key(user.uid) {
            AuthenticatedStudioShell(
                currentUserId = user.uid,
                userName = user.displayName ?: "",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun AuthenticatedStudioShell(
    currentUserId: String,
    userName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StudioViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StudioViewModel(
                    repository = StudioRepository(db),
                    currentUserId = currentUserId,
                    defaultUserName = userName,
                    defaultUserEmail = userEmail
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val selectedGalleryFilter by viewModel.selectedGalleryFilter.collectAsStateWithLifecycle()
    val calculatorSheets by viewModel.albumCalculatorSheets.collectAsStateWithLifecycle()
    val bookingForm by viewModel.bookingForm.collectAsStateWithLifecycle()
    val enquiriesState by viewModel.enquiriesState.collectAsStateWithLifecycle()
    val cloudGalleryState by viewModel.cloudGalleryState.collectAsStateWithLifecycle()
    val studioLocationState by viewModel.studioLocationState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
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
            .background(ObsidianBlack)
    ) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.statusBars,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = VelvetSurface,
                        contentColor = LuminousGold,
                        actionColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = DeepCharcoal,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        studioDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag("nav_bar_${dest.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = LuminousGold,
                                    selectedTextColor = LuminousGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = WarmSilver,
                                    unselectedTextColor = WarmSilver
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = DeepCharcoal,
                        header = {
                            SkLogoBadge(
                                size = 44.dp,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        studioDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("nav_rail_${dest.route}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = LuminousGold,
                                    selectedTextColor = LuminousGold,
                                    indicatorColor = DeepGoldContainer,
                                    unselectedIconColor = WarmSilver,
                                    unselectedTextColor = WarmSilver
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(Color.Transparent)
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                onOpenServices = { navigateToTab(ROUTE_SERVICES) },
                                onOpenGalleryWithFilter = { filter ->
                                    viewModel.selectGalleryFilter(filter)
                                    navigateToTab(ROUTE_GALLERY)
                                },
                                onBookService = { serviceTitle, sheets ->
                                    viewModel.prepareBooking(serviceTitle, sheets)
                                    navigateToTab(ROUTE_BOOKING)
                                },
                                onOpenContact = { navigateToTab(ROUTE_STUDIO) }
                            )
                        }
                        composable(ROUTE_SERVICES) {
                            ServicesScreen(
                                calculatorSheets = calculatorSheets,
                                onUpdateCalculatorSheets = viewModel::updateAlbumCalculatorSheets,
                                onViewServiceGallery = { filter ->
                                    viewModel.selectGalleryFilter(filter)
                                    navigateToTab(ROUTE_GALLERY)
                                },
                                onBookService = { serviceTitle, sheets ->
                                    viewModel.prepareBooking(serviceTitle, sheets)
                                    navigateToTab(ROUTE_BOOKING)
                                }
                            )
                        }
                        composable(ROUTE_GALLERY) {
                            GalleryScreen(
                                selectedFilter = selectedGalleryFilter,
                                cloudGalleryState = cloudGalleryState,
                                onSelectFilter = viewModel::selectGalleryFilter,
                                onAddCloudPhoto = viewModel::addCloudGalleryPhoto,
                                onDeleteCloudPhoto = viewModel::deleteCloudGalleryPhoto,
                                onBookCategory = { category ->
                                    viewModel.prepareBooking(category, if (category.contains("Album")) 30 else 0)
                                    navigateToTab(ROUTE_BOOKING)
                                }
                            )
                        }
                        composable(ROUTE_BOOKING) {
                            BookingScreen(
                                formState = bookingForm,
                                enquiriesState = enquiriesState,
                                onUpdateForm = viewModel::updateBookingForm,
                                onSubmitEnquiry = viewModel::submitBookingEnquiry,
                                onCancelEnquiry = viewModel::cancelEnquiry
                            )
                        }
                        composable(ROUTE_STUDIO) {
                            StudioContactScreen(
                                signedInEmail = userEmail,
                                studioLocationState = studioLocationState,
                                onSaveStudioAddress = viewModel::saveStudioAddress,
                                onSignOutClick = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
