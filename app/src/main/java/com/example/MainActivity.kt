package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import com.example.notification.NotificationHelper
import com.example.ui.MainViewModel
import com.example.ui.screens.DailyPlanScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.theme.BuglemAIAkademiTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create notification channels for study reminders
        NotificationHelper.createNotificationChannels(this)

        setContent {
            val isDarkMode by mainViewModel.isDarkMode.collectAsState()

            BuglemAIAkademiTheme(darkTheme = isDarkMode) {
                MainAppContent(viewModel = mainViewModel)
            }
        }
    }
}

data class NavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    val navItems = listOf(
        NavItem("home", "Ana Sayfa", Icons.Default.Home),
        NavItem("daily_plan", "Günlük Plan", Icons.Default.CalendarToday),
        NavItem("subject_detail", "Dersler", Icons.Default.MenuBook),
        NavItem("progress", "İlerleme", Icons.Default.BarChart),
        NavItem("profile", "Profil", Icons.Default.Person)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentScreen != "login") {
                NavigationBar(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("main_navigation_bar")
                ) {
                    navItems.forEach { item ->
                        val isSelected = currentScreen == item.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateTo(item.route) },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            modifier = Modifier.testTag("nav_item_${item.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    "login" -> LoginScreen(
                        onLoginSuccess = { viewModel.navigateTo("home") }
                    )
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToSubject = { subj -> viewModel.selectSubject(subj) },
                        onNavigateToPlan = { viewModel.navigateTo("daily_plan") },
                        onNavigateToProgress = { viewModel.navigateTo("progress") }
                    )
                    "daily_plan" -> DailyPlanScreen(
                        viewModel = viewModel
                    )
                    "subject_detail" -> SubjectDetailScreen(
                        viewModel = viewModel
                    )
                    "progress" -> ProgressScreen(
                        viewModel = viewModel
                    )
                    "profile" -> ProfileScreen(
                        viewModel = viewModel
                    )
                    else -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToSubject = { subj -> viewModel.selectSubject(subj) },
                        onNavigateToPlan = { viewModel.navigateTo("daily_plan") },
                        onNavigateToProgress = { viewModel.navigateTo("progress") }
                    )
                }
            }
        }
    }
}
