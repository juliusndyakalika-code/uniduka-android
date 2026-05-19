package com.uniduka.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.uniduka.app.data.local.SessionManager
import com.uniduka.app.ui.screens.AppointmentsScreen
import com.uniduka.app.ui.screens.CustomersScreen
import com.uniduka.app.ui.screens.DashboardScreen
import com.uniduka.app.ui.screens.InventoryScreen
import com.uniduka.app.ui.screens.LoginScreen
import com.uniduka.app.ui.screens.LoyaltyScreen
import com.uniduka.app.ui.screens.MoreScreen
import com.uniduka.app.ui.screens.PosScreen
import com.uniduka.app.ui.screens.ProfileScreen
import com.uniduka.app.ui.screens.ReportsScreen
import com.uniduka.app.ui.screens.SettingsScreen
import com.uniduka.app.ui.screens.UsersScreen
import com.uniduka.app.ui.theme.Primary
import com.uniduka.app.ui.viewmodel.DashboardViewModel
import com.uniduka.app.ui.viewmodel.InventoryViewModel
import com.uniduka.app.ui.viewmodel.PosViewModel
import kotlinx.coroutines.launch

sealed class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object Dashboard : BottomNavItem("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Pos : BottomNavItem("pos", "POS", Icons.Filled.PointOfSale)
    object Inventory : BottomNavItem("inventory", "Inventory", Icons.Filled.Inventory)
    object Reports : BottomNavItem("reports", "Reports", Icons.Filled.BarChart)
    object More : BottomNavItem("more", "More", Icons.Filled.GridView)
    object Customers : BottomNavItem("customers", "Customers", Icons.Filled.Group)
    object Profile : BottomNavItem("profile", "Profile", Icons.Filled.Person)
}

// Bottom nav item sets — defined once so Scaffold and NavHost agree
private val ownerNavItems = listOf(
    BottomNavItem.Dashboard,
    BottomNavItem.Pos,
    BottomNavItem.Inventory,
    BottomNavItem.Reports,
    BottomNavItem.More
)

private val cashierNavItems = listOf(
    BottomNavItem.Dashboard,
    BottomNavItem.Pos,
    BottomNavItem.Customers,
    BottomNavItem.Profile
)

// Routes that should NOT show the bottom bar (deep screens navigated from More)
// Note: "customers" is used both as a cashier tab AND as a deep-screen from More (for owners).
// For cashiers, it IS a tab so the bottom bar should show. We handle this dynamically.
private val deepScreenRoutes = setOf("loyalty", "appointments", "settings", "users")

@Composable
fun NavGraph() {
    val context = LocalContext.current
    val rootNavController = rememberNavController()
    val scope = rememberCoroutineScope()

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val session = SessionManager.getInstance(context).loadSession()
        startDestination = if (session != null) "main" else "login"
    }

    if (startDestination == null) return

    NavHost(
        navController = rootNavController,
        startDestination = startDestination!!
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    rootNavController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            MainScreen(
                onLogout = {
                    scope.launch {
                        SessionManager.getInstance(context).clear()
                        rootNavController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun MainScreen(onLogout: () -> Unit) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val dashboardViewModel: DashboardViewModel = viewModel()
    val posViewModel: PosViewModel = viewModel()
    val inventoryViewModel: InventoryViewModel = viewModel()

    var userRole by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        userRole = SessionManager.getInstance(context).loadSession()?.userRole ?: ""
    }

    val isCashier = userRole == "CASHIER"
    val isOwner = userRole == "ACCOUNT_OWNER"

    val navItems = remember(isCashier) {
        if (isCashier) cashierNavItems else ownerNavItems
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom nav on deep screens (routes not in bottom nav items)
    val bottomNavRoutes = navItems.map { it.route }.toSet()
    val showBottomBar = currentRoute in bottomNavRoutes || currentRoute == null

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val currentDestination = navBackStackEntry?.destination
                NavigationBar {
                    navItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Primary,
                                selectedTextColor = Primary,
                                indicatorColor = Primary.copy(alpha = 0.12f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // ── Primary bottom-nav destinations ───────────────────────────────

            composable(BottomNavItem.Dashboard.route) {
                DashboardScreen(
                    isCashier = isCashier,
                    onNewSale = {
                        navController.navigate(BottomNavItem.Pos.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAddProduct = {
                        navController.navigate(BottomNavItem.Inventory.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    viewModel = dashboardViewModel
                )
            }

            composable(BottomNavItem.Pos.route) {
                PosScreen(viewModel = posViewModel)
            }

            composable(BottomNavItem.Inventory.route) {
                InventoryScreen(viewModel = inventoryViewModel)
            }

            // Reports tab (owner/staff only)
            composable(BottomNavItem.Reports.route) {
                ReportsScreen()
            }

            // More tab (owner/staff only)
            composable(BottomNavItem.More.route) {
                MoreScreen(
                    isOwner = isOwner,
                    onNavigate = { route ->
                        when (route) {
                            "kds" -> { /* placeholder — KDS not yet implemented */ }
                            else -> navController.navigate(route)
                        }
                    },
                    onLogout = onLogout
                )
            }

            // Customers — used both as cashier bottom tab and as owner deep screen from More.
            // The back button is shown only when the previous back stack entry exists.
            composable(BottomNavItem.Customers.route) {
                val prevRoute = navController.previousBackStackEntry?.destination?.route
                val hasBack = prevRoute != null && prevRoute != BottomNavItem.Dashboard.route
                CustomersScreen(
                    onBack = if (hasBack) ({ navController.popBackStack() }) else null
                )
            }

            // Profile in bottom nav (cashier)
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onLogout = onLogout,
                    dashboardViewModel = dashboardViewModel
                )
            }

            // ── Deep screens (navigated from More or Settings) ────────────────

            composable("loyalty") {
                LoyaltyScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable("appointments") {
                AppointmentsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable("settings") {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToUsers = { navController.navigate("users") }
                )
            }

            composable("users") {
                UsersScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
