package ir.roozkav.app.ui

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navOptions
import ir.roozkav.app.AppViewModel
import ir.roozkav.app.data.AppSettings
import ir.roozkav.app.ui.components.RoozkavBottomBar
import ir.roozkav.app.ui.components.RoozkavBottomSheet
import ir.roozkav.app.ui.components.RoozkavFab
import ir.roozkav.app.ui.components.RoozkavIcons
import ir.roozkav.app.ui.components.RoozkavNavItem
import ir.roozkav.app.ui.components.RoozkavSnackbar
import ir.roozkav.app.ui.components.SoftIcon
import ir.roozkav.app.ui.navigation.Routes
import ir.roozkav.app.ui.screens.AboutScreen
import ir.roozkav.app.ui.screens.AppearanceSettingsScreen
import ir.roozkav.app.ui.screens.BackupScreen
import ir.roozkav.app.ui.screens.CalendarScreen
import ir.roozkav.app.ui.screens.DashboardScreen
import ir.roozkav.app.ui.screens.FocusScreen
import ir.roozkav.app.ui.screens.GoalDetailScreen
import ir.roozkav.app.ui.screens.GoalsScreen
import ir.roozkav.app.ui.screens.HabitDetailScreen
import ir.roozkav.app.ui.screens.HabitsScreen
import ir.roozkav.app.ui.screens.NoteEditorScreen
import ir.roozkav.app.ui.screens.NotesScreen
import ir.roozkav.app.ui.screens.NotificationSettingsScreen
import ir.roozkav.app.ui.screens.ProfileScreen
import ir.roozkav.app.ui.screens.SearchScreen
import ir.roozkav.app.ui.screens.SettingsScreen
import ir.roozkav.app.ui.screens.StatsScreen
import ir.roozkav.app.ui.screens.TaskDetailScreen
import ir.roozkav.app.ui.screens.TasksScreen
import ir.roozkav.app.ui.screens.update.UpdateOverlay
import ir.roozkav.app.ui.screens.update.UpdatePhase
import ir.roozkav.app.ui.screens.update.UpdateViewModel
import ir.roozkav.app.ui.theme.LocalReduceMotion
import ir.roozkav.app.ui.theme.RoozkavBackground
import ir.roozkav.app.ui.theme.RoozkavTheme
import kotlinx.coroutines.delay

private val topLevelRoutes = setOf(
    Routes.HOME, Routes.TASKS, Routes.CALENDAR, Routes.HABITS, Routes.GOALS
)

private val navItems = listOf(
    RoozkavNavItem(Routes.HOME, "خانه", RoozkavIcons.Home),
    RoozkavNavItem(Routes.TASKS, "وظایف", RoozkavIcons.Tasks),
    RoozkavNavItem(Routes.CALENDAR, "تقویم", RoozkavIcons.Calendar),
    RoozkavNavItem(Routes.HABITS, "عادت‌ها", RoozkavIcons.Habits),
    RoozkavNavItem(Routes.GOALS, "اهداف", RoozkavIcons.Goals)
)

@Composable
fun RoozkavRoot(
    vm: AppViewModel,
    settings: AppSettings,
    deepLinkTaskId: Long? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val data by vm.data.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val updateViewModel: UpdateViewModel = viewModel()
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()

    if (updateState.phase == UpdatePhase.FORCED) {
        RoozkavBackground {
            UpdateOverlay(
                state = updateState,
                onRetry = { updateViewModel.check(manual = true) },
                onDismiss = {},
                onOpenBazaar = updateViewModel::openBazaar,
                onCloseMessage = updateViewModel::closeMessage
            )
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val showChrome = route in topLevelRoutes
    var showCreate by remember { mutableStateOf(false) }
    val palette = RoozkavTheme.colors
    val reduceMotion = LocalReduceMotion.current
    val view = LocalView.current
    val context = LocalContext.current

    androidx.compose.runtime.SideEffect {
        val window = (context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !palette.isDark
            controller.isAppearanceLightNavigationBars = !palette.isDark
        }
    }

    LaunchedEffect(message?.id) {
        val current = message ?: return@LaunchedEffect
        delay(3800)
        if (vm.message.value?.id == current.id) vm.dismissMessage()
    }

    LaunchedEffect(deepLinkTaskId, data.tasks.size) {
        val target = deepLinkTaskId ?: return@LaunchedEffect
        if (data.task(target) == null) return@LaunchedEffect
        navController.navigate(Routes.task(target)) { launchSingleTop = true }
        onDeepLinkConsumed()
    }

    fun navigateTop(route: String) {
        navController.navigate(
            route,
            navOptions {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        )
    }

    fun navigateDetail(route: String) {
        if (route in topLevelRoutes) {
            navigateTop(route)
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    RoozkavBackground {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                if (reduceMotion) EnterTransition.None
                else fadeIn(androidx.compose.animation.core.tween(220))
            },
            exitTransition = {
                if (reduceMotion) ExitTransition.None
                else fadeOut(androidx.compose.animation.core.tween(160))
            }
        ) {
            composable(Routes.HOME) {
                DashboardScreen(vm, data, settings, onNavigate = ::navigateDetail)
            }
            composable(Routes.TASKS) {
                TasksScreen(vm, data, onNavigate = ::navigateDetail)
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(vm, data, onNavigate = ::navigateDetail)
            }
            composable(Routes.HABITS) {
                HabitsScreen(vm, data, onNavigate = ::navigateDetail)
            }
            composable(Routes.GOALS) {
                GoalsScreen(vm, data, onNavigate = ::navigateDetail)
            }
            composable(Routes.NOTES) {
                NotesScreen(vm, data, onNavigate = ::navigateDetail)
            }
            composable(Routes.SEARCH) {
                SearchScreen(
                    data = data,
                    onNavigate = ::navigateDetail,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.FOCUS) {
                FocusScreen(vm, data, onBack = { navController.popBackStack() })
            }
            composable(Routes.STATS) {
                StatsScreen(data, onBack = { navController.popBackStack() })
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    vm, data, settings,
                    onNavigate = ::navigateDetail,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    vm, data, settings,
                    onNavigate = ::navigateDetail,
                    onBack = { navController.popBackStack() },
                    onCheckUpdate = { updateViewModel.check(manual = true) }
                )
            }
            composable(Routes.NOTIFICATIONS) {
                NotificationSettingsScreen(vm, settings, onBack = { navController.popBackStack() })
            }
            composable(Routes.APPEARANCE) {
                AppearanceSettingsScreen(vm, settings, onBack = { navController.popBackStack() })
            }
            composable(Routes.BACKUP) {
                BackupScreen(vm, data, settings, onBack = { navController.popBackStack() })
            }
            composable(Routes.ABOUT) {
                AboutScreen(
                    onBack = { navController.popBackStack() },
                    onCheckUpdate = { updateViewModel.check(manual = true) }
                )
            }
            composable(
                Routes.TASK_DETAIL,
                arguments = listOf(navArgument("taskId") { type = NavType.LongType })
            ) { entry ->
                TaskDetailScreen(
                    vm, data,
                    taskId = entry.arguments?.getLong("taskId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                Routes.HABIT_DETAIL,
                arguments = listOf(navArgument("habitId") { type = NavType.LongType })
            ) { entry ->
                HabitDetailScreen(
                    vm, data,
                    habitId = entry.arguments?.getLong("habitId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                Routes.GOAL_DETAIL,
                arguments = listOf(navArgument("goalId") { type = NavType.LongType })
            ) { entry ->
                GoalDetailScreen(
                    vm, data,
                    goalId = entry.arguments?.getLong("goalId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                Routes.NOTE_EDITOR,
                arguments = listOf(navArgument("noteId") { type = NavType.LongType })
            ) { entry ->
                NoteEditorScreen(
                    vm, data,
                    noteId = entry.arguments?.getLong("noteId") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showChrome) {
            RoozkavBottomBar(
                items = navItems,
                currentRoute = route,
                onNavigate = { target ->
                    if (target == route) {
                        navController.popBackStack(target, inclusive = false)
                    } else {
                        navigateTop(target)
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        AnimatedVisibility(
            visible = showChrome && message == null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 22.dp, bottom = 102.dp)
        ) {
            RoozkavFab(onClick = { showCreate = true })
        }

        AnimatedVisibility(
            visible = message != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (showChrome) 94.dp else 18.dp)
        ) {
            val current = message
            if (current != null) {
                RoozkavSnackbar(
                    message = current.text,
                    actionLabel = current.actionLabel,
                    onAction = {
                        val action = current.action
                        vm.dismissMessage()
                        action?.invoke()
                    },
                    onDismiss = { vm.dismissMessage() }
                )
            }
        }
    }

    if (showCreate) {
        RoozkavBottomSheet(onDismiss = { showCreate = false }) {
            Text(
                "چه چیزی بسازیم؟",
                style = MaterialTheme.typography.titleLarge,
                color = palette.ink,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                "یک قدم کوچک برای امروز.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.muted
            )
            Spacer(Modifier.height(16.dp))
            CreateOption(
                icon = RoozkavIcons.Tasks,
                title = "کار تازه",
                subtitle = "با زمان، اولویت و دسته",
                tint = palette.primary
            ) {
                showCreate = false
                navigateDetail(Routes.task(0))
            }
            CreateOption(
                icon = RoozkavIcons.Habits,
                title = "عادت تازه",
                subtitle = "کوچک و تکرارشدنی",
                tint = palette.mint
            ) {
                showCreate = false
                navigateDetail(Routes.habit(0))
            }
            CreateOption(
                icon = RoozkavIcons.Goals,
                title = "هدف تازه",
                subtitle = "مقصدی با گام‌های روشن",
                tint = palette.lavender
            ) {
                showCreate = false
                navigateDetail(Routes.goal(0))
            }
            CreateOption(
                icon = RoozkavIcons.Notes,
                title = "یادداشت تازه",
                subtitle = "یک صفحه برای ذهنت",
                tint = palette.amber
            ) {
                showCreate = false
                navigateDetail(Routes.note(0))
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    UpdateOverlay(
        state = updateState,
        onRetry = { updateViewModel.check(manual = true) },
        onDismiss = updateViewModel::dismissOptional,
        onOpenBazaar = updateViewModel::openBazaar,
        onCloseMessage = updateViewModel::closeMessage
    )
}

@Composable
private fun CreateOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = RoozkavTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SoftIcon(icon, tint, size = 44)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.ink, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.muted)
        }
        Icon(RoozkavIcons.ChevronLeft, null, tint = palette.muted, modifier = Modifier.size(17.dp))
    }
}